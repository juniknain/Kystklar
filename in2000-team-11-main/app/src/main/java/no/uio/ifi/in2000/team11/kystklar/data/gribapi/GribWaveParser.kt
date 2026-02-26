package no.uio.ifi.in2000.team11.kystklar.data.gribapi

import no.uio.ifi.in2000.team11.kystklar.data.gribdata.WaveDataPoint

class GribWaveParser(private val gribExtractor: GribExtractor) {

    suspend fun getWaves(area: String): List<WaveDataPoint> {
        val extractedData = gribExtractor.getGribData(area, "waves")
        return getWavePointsWithCoordinates(extractedData)
    }

    fun getWavePointsWithCoordinates(extractedData: Map<String, FloatArray>): List<WaveDataPoint> {
        val result = mutableListOf<WaveDataPoint>()

        val latitudes = extractedData["latitude"] ?: return result
        val longitudes = extractedData["longitude"] ?: return result
        val waveHeights =
            extractedData["Significant_height_of_combined_wind_waves_and_swell_height_above_ground"]
                ?: return result

        var index = 0
        for (latIndex in latitudes.indices) {
            for (lonIndex in longitudes.indices) {
                if (index < waveHeights.size) {
                    result.add(
                        WaveDataPoint(
                            latitude = latitudes[latIndex],
                            longitude = longitudes[lonIndex],
                            waveHeight = waveHeights[index]
                        )
                    )
                    index++
                }
            }
        }
        return result
    }
}