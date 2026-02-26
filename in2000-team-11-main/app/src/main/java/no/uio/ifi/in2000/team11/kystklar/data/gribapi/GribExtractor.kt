package no.uio.ifi.in2000.team11.kystklar.data.gribapi

import android.util.Log
import ucar.nc2.NetcdfFile
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.abs

class GribExtractor(private val gribService: GribService) {

    suspend fun getGribData(area: String, content: String): Map<String, FloatArray> {
        val netcdfFile: NetcdfFile = gribService.fetchGribData(area, content)
        return extractGribData(netcdfFile)
    }

    fun extractGribData(netcdfFile: NetcdfFile): Map<String, FloatArray> {
        val result = mutableMapOf<String, FloatArray>()

        try {
            val timeFromFile = netcdfFile.findVariable("time")
            val currentTime = System.currentTimeMillis()
            var timeIndex = 0

            if (timeFromFile != null) {
                try {
                    val timeArrayObject = timeFromFile.read().copyTo1DJavaArray()

                    val timeValues = when (timeArrayObject) {
                        is FloatArray -> timeArrayObject.map { it.toDouble() }
                        is DoubleArray -> timeArrayObject.toList()
                        else -> {
                            emptyList()
                        }
                    }

                    val timeUnits = timeFromFile.findAttribute("units")?.stringValue ?: ""
                    val referenceTimeStr = timeUnits.substringAfter("since ").trim()

                    val formatter = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", java.util.Locale.US)
                    formatter.timeZone = TimeZone.getTimeZone("UTC")

                    val referenceTimeMillis = try {
                        formatter.parse(referenceTimeStr)?.time ?: 0L
                    } catch (e: Exception) {
                        Log.e("GribDataExtract", "Failed to parse reference time: $e")
                        0L
                    }

                    val currentTimeUTC = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                        timeInMillis = currentTime
                    }.timeInMillis

                    val oneHourInMillis = 60 * 60 * 1000
                    val forecastTimeUTC = currentTimeUTC + oneHourInMillis
                    val hoursSinceReference = (forecastTimeUTC - referenceTimeMillis) / (1000.0 * 60 * 60)

                    val closestTimeIndex = if (timeValues.isNotEmpty()) {
                        timeValues.indices.minByOrNull { abs(timeValues[it] - hoursSinceReference) } ?: 0
                    } else 0

                    timeIndex = closestTimeIndex

                } catch (e: Exception) {
                    Log.e("GribDataExtract", "Error processing time variable: ${e.message}", e)
                }
            }

            val latVar = netcdfFile.findVariable("lat")
            val lonVar = netcdfFile.findVariable("lon")

            val wavesVar = netcdfFile.findVariable(
                "Significant_height_of_combined_wind_waves_and_swell_height_above_ground"
            )

            val currentVarU = netcdfFile.findVariable("u-component_of_current_depth_below_sea")
            val currentVarV = netcdfFile.findVariable("v-component_of_current_depth_below_sea")

            val windVarU = netcdfFile.findVariable("u-component_of_wind_height_above_ground")
            val windVarV = netcdfFile.findVariable("v-component_of_wind_height_above_ground")

            val precipitationVar = netcdfFile.findVariable("Total_precipitation_height_above_ground")

            if (latVar != null) {
                val latArray = latVar.read().copyTo1DJavaArray() as FloatArray
                result["latitude"] = latArray
            } else {
                Log.e("GribDataExtract", "Latitude variable not found")
            }

            if (lonVar != null) {
                val lonArray = lonVar.read().copyTo1DJavaArray() as FloatArray
                result["longitude"] = lonArray
            } else {
                Log.e("GribDataExtract", "Longitude variable not found")
            }

            if (wavesVar != null) {
                try {
                    try {
                        val waveData = wavesVar.read("$timeIndex,0,:,:").copyTo1DJavaArray() as FloatArray
                        result["Significant_height_of_combined_wind_waves_and_swell_height_above_ground"] = waveData
                    } catch (e: Exception) {
                        Log.e("GribDataExtract", "Error reading waves at time $timeIndex: ${e.message}")
                        val waveData = wavesVar.read().copyTo1DJavaArray() as FloatArray
                        result["Significant_height_of_combined_wind_waves_and_swell_height_above_ground"] = waveData
                    }
                } catch (e: Exception) {
                    Log.e("GribDataExtract", "Error extracting wave data: ${e.message}", e)
                }
            }

            if (windVarU != null) {
                try {
                    val windUArray = windVarU.read("$timeIndex,0,:,:").copyTo1DJavaArray() as FloatArray
                    result["u_component_of_wind_height_above_ground"] = windUArray
                } catch (e: Exception) {
                    Log.e("GribDataExtract", "Error extracting wind U data: ${e.message}", e)
                    val windUArray = windVarU.read().copyTo1DJavaArray() as FloatArray
                    result["u_component_of_wind_height_above_ground"] = windUArray
                }
            }

            if (windVarV != null) {
                try {
                    val windVArray = windVarV.read("$timeIndex,0,:,:").copyTo1DJavaArray() as FloatArray
                    result["v_component_of_wind_height_above_ground"] = windVArray
                } catch (e: Exception) {
                    Log.e("GribDataExtract", "Error extracting wind V data: ${e.message}", e)
                    val windVArray = windVarV.read().copyTo1DJavaArray() as FloatArray
                    result["v_component_of_wind_height_above_ground"] = windVArray
                }
            }

            if (currentVarU != null) {
                try {
                    val currentUArray = currentVarU.read("$timeIndex,0,:,:").copyTo1DJavaArray() as FloatArray
                    result["u_component_of_current_depth_below_sea"] = currentUArray
                } catch (e: Exception) {
                    Log.e("GribDataExtract", "Error extracting current U data: ${e.message}", e)
                    val currentUArray = currentVarU.read().copyTo1DJavaArray() as FloatArray
                    result["u_component_of_current_depth_below_sea"] = currentUArray
                }
            }

            if (currentVarV != null) {
                try {
                    val currentVArray = currentVarV.read("$timeIndex,0,:,:").copyTo1DJavaArray() as FloatArray
                    result["v_component_of_current_depth_below_sea"] = currentVArray
                } catch (e: Exception) {
                    Log.e("GribDataExtract", "Error extracting current V data: ${e.message}", e)
                    val currentVArray = currentVarV.read().copyTo1DJavaArray() as FloatArray
                    result["v_component_of_current_depth_below_sea"] = currentVArray
                }
            }

            if (precipitationVar != null) {
                try {
                    try {
                        val precipitationArray = precipitationVar.read("$timeIndex,0,:,:").copyTo1DJavaArray() as FloatArray
                        result["Total_precipitation_height_above_ground"] = precipitationArray
                    } catch (e: Exception) {
                        Log.e("GribDataExtract", "Error reading precipitation at time $timeIndex: ${e.message}")
                        val precipitationArray = precipitationVar.read().copyTo1DJavaArray() as FloatArray
                        result["Total_precipitation_height_above_ground"] = precipitationArray
                    }
                } catch (e: Exception) {
                    Log.e("GribDataExtract", "Error extracting precipitation data: ${e.message}", e)
                }
            }
        } catch (e: Exception) {
            Log.e("GribDataExtract", "Error extracting data: ${e.message}", e)
        }
        return result
    }
}

