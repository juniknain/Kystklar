package no.uio.ifi.in2000.team11.kystklar.data.gribapi

import android.util.Log
import no.uio.ifi.in2000.team11.kystklar.data.gribdata.PrecipitationDataPoint
import no.uio.ifi.in2000.team11.kystklar.data.gribdata.WindDataPoint
import kotlin.math.atan2
import kotlin.math.hypot

class GribWeatherParser(private val gribExtractor: GribExtractor) {

    suspend fun getWind(area: String): List<WindDataPoint> {
        val extractedData = gribExtractor.getGribData(area, "weather")
        return getWindPointsWithCoordinates(extractedData)
    }

    suspend fun getPrecipitation(area: String): List<PrecipitationDataPoint> {
        try {
            val extractedData = gribExtractor.getGribData(area, "weather")
            return getPrecipitationPointsWithCoordinates(extractedData)
        } catch (e: Exception) {
            Log.e("GribWeatherParser", "Error in getPrecipitation: ${e.message}")
            return emptyList()
        }
    }

    fun getWindPointsWithCoordinates(extractedData: Map<String, FloatArray>): List<WindDataPoint> {
        val result = mutableListOf<WindDataPoint>()

        val latitudes = extractedData["latitude"] ?: return result
        val longitudes = extractedData["longitude"] ?: return result
        val windU = extractedData["u_component_of_wind_height_above_ground"] ?: return result
        val windV = extractedData["v_component_of_wind_height_above_ground"] ?: return result

        var index = 0
        for (latIndex in latitudes.indices) {
            for (lonIndex in longitudes.indices) {
                if (index < windU.size && index < windV.size) {
                    val windSpeed = hypot(windU[index], windV[index])
                    val windDirection = atan2(windV[index], windU[index])
                    result.add(
                        WindDataPoint(
                            latitude = latitudes[latIndex],
                            longitude = longitudes[lonIndex],
                            windSpeed = windSpeed,
                            windDirection = windDirection
                        )
                    )
                    index++
                }
            }
        }

        return result
    }

    fun getPrecipitationPointsWithCoordinates(extractedData: Map<String, FloatArray>): List<PrecipitationDataPoint> {
        val result = mutableListOf<PrecipitationDataPoint>()

        val latitudes = extractedData["latitude"] ?: return result
        val longitudes = extractedData["longitude"] ?: return result
        val precipitation =
            extractedData["Total_precipitation_height_above_ground"] ?: return result

        var index = 0
        for (latIndex in latitudes.indices) {
            for (lonIndex in longitudes.indices) {
                if (index < precipitation.size) {
                    result.add(
                        PrecipitationDataPoint(
                            latitude = latitudes[latIndex],
                            longitude = longitudes[lonIndex],
                            precipitation = precipitation[index]
                        )
                    )
                    index++
                }
            }
        }
        return result
    }
}