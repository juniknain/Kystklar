package no.uio.ifi.in2000.team11.kystklar.data.gribapi

import no.uio.ifi.in2000.team11.kystklar.data.gribdata.CurrentDataPoint
import kotlin.math.atan2
import kotlin.math.hypot

class GribCurrentParser(private val gribExtractor: GribExtractor) {

    suspend fun getCurrent(area: String): List<CurrentDataPoint> {
        val extractedData = gribExtractor.getGribData(area, "current")
        return getCurrentPointsWithCoordinates(extractedData)
    }

    fun getCurrentPointsWithCoordinates(extractedData: Map<String, FloatArray>): List<CurrentDataPoint> {
        val result = mutableListOf<CurrentDataPoint>()

        val latitudes = extractedData["latitude"] ?: return result
        val longitudes = extractedData["longitude"] ?: return result
        val uCurrent = extractedData["u_component_of_current_depth_below_sea"] ?: return result
        val vCurrent = extractedData["v_component_of_current_depth_below_sea"] ?: return result

        var index = 0
        for (latIndex in latitudes.indices) {
            for (lonIndex in longitudes.indices) {
                if (index < uCurrent.size && index < vCurrent.size) {
                    val currentSpeed = hypot(uCurrent[index], vCurrent[index])
                    val currentDirection = atan2(vCurrent[index], uCurrent[index])
                    result.add(
                        CurrentDataPoint(
                            latitude = latitudes[latIndex],
                            longitude = longitudes[lonIndex],
                            currentSpeed = currentSpeed,
                            currentDirection = currentDirection
                        )
                    )
                    index++
                }
            }
        }
        return result
    }
}