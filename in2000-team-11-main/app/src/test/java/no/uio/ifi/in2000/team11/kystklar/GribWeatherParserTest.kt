package no.uio.ifi.in2000.team11.kystklar

import no.uio.ifi.in2000.team11.kystklar.data.APIClient
import no.uio.ifi.in2000.team11.kystklar.data.gribapi.GribService
import no.uio.ifi.in2000.team11.kystklar.data.gribapi.GribExtractor
import no.uio.ifi.in2000.team11.kystklar.data.gribapi.GribWeatherParser
import org.junit.Test
import org.junit.jupiter.api.Assertions.assertEquals

class GribWeatherParserTest {
    private val gribService = GribService(APIClient.client)

    private val gribExtractor = GribExtractor(gribService)

    private var parser = GribWeatherParser(gribExtractor = gribExtractor)

    @Test
    fun testGetWindPointsWithCoordinates() {
        //Arrange
        val data = mapOf(
            "latitude" to floatArrayOf(60.0f, 61.0f),
            "longitude" to floatArrayOf(10.0f, 11.0f),
            "u_component_of_wind_height_above_ground" to floatArrayOf(3.0f, 4.0f, 5.0f, 6.0f),
            "v_component_of_wind_height_above_ground" to floatArrayOf(0.0f, 0.0f, 0.0f, 0.0f)
        )

        //Act
        val result = parser.getWindPointsWithCoordinates(data)

        //Assert
        assertEquals(4, result.size)
        assertEquals(3.0f, result[0].windSpeed, 0.001f)
        assertEquals(0.0f, result[0].windDirection, 0.001f)
    }

    @Test
    fun testGetPrecipitationPointsWithCoordinates() {
        //Arrange
        val data = mapOf(
            "latitude" to floatArrayOf(60.0f),
            "longitude" to floatArrayOf(10.0f, 11.0f),
            "Total_precipitation_height_above_ground" to floatArrayOf(1.0f, 2.0f)
        )

        //Act
        val result = parser.getPrecipitationPointsWithCoordinates(data)

        //Assert
        assertEquals(2, result.size)
        assertEquals(1.0f, result[0].precipitation, 0.001f)
        assertEquals(60.0f, result[0].latitude, 0.001f)
        assertEquals(10.0f, result[0].longitude, 0.001f)
    }
}