package no.uio.ifi.in2000.team11.kystklar

import no.uio.ifi.in2000.team11.kystklar.data.gribapi.GribExtractor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito.mock
import org.mockito.kotlin.whenever
import org.robolectric.RobolectricTestRunner
import ucar.ma2.ArrayFloat
import ucar.nc2.NetcdfFile
import ucar.nc2.Variable

@RunWith(RobolectricTestRunner::class)
class GribExtractorTest {
    private lateinit var testGribExtractor: GribExtractor
    private lateinit var mockNcFile: NetcdfFile

    @Before
    fun setup() {
        testGribExtractor = GribExtractor(mock())
        mockNcFile = mock(NetcdfFile::class.java)
    }

    @Test
    fun testExtractGribData_withMockedNetcdfFile() {
        // Arrange: Create mock NetcdfFile and Variables
        val latVar = mock(Variable::class.java)
        val lonVar = mock(Variable::class.java)
        val waveVar = mock(Variable::class.java)

        // Arrange: Create sample float data arrays
        val latData = ArrayFloat.D1(3)
        latData.set(0, 60.0f)
        latData.set(1, 61.0f)
        latData.set(2, 62.0f)

        val lonData = ArrayFloat.D1(3)
        lonData.set(0, 10.0f)
        lonData.set(1, 11.0f)
        lonData.set(2, 12.0f)

        val waveData = ArrayFloat.D1(3)
        waveData.set(0, 1.0f)
        waveData.set(1, 2.0f)
        waveData.set(2, 3.0f)

        // Arrange: Mock findVariable() and read() behavior
        whenever(mockNcFile.findVariable("lat")).thenReturn(latVar)
        whenever(mockNcFile.findVariable("lon")).thenReturn(lonVar)
        whenever(
            mockNcFile.findVariable(
                "Significant_height_of_combined_wind_waves_and_swell_height_above_ground"
            )
        )
            .thenReturn(waveVar)

        whenever(latVar.read()).thenReturn(latData)
        whenever(lonVar.read()).thenReturn(lonData)
        whenever(waveVar.read()).thenReturn(waveData)


        //Act
        val result = testGribExtractor.extractGribData(mockNcFile)

        //Assert
        assertEquals(3, result["latitude"]?.size)
        assertEquals(60.0f, result["latitude"]?.get(0))
        assertEquals(
            3.0f,
            result["Significant_height_of_combined_wind_waves_and_swell_height_above_ground"]?.get(2)
        )
    }

    @Test
    fun testExtractGribData_withAllVariablesPresent() {
        //Arrange: Mock all variables needed for this test
        val latVar = mock(Variable::class.java)
        val lonVar = mock(Variable::class.java)
        val waveVar = mock(Variable::class.java)
        val currentU = mock(Variable::class.java)
        val currentV = mock(Variable::class.java)
        val windU = mock(Variable::class.java)
        val windV = mock(Variable::class.java)
        val precip = mock(Variable::class.java)

        //Arrange: Apply variables to NetCDF-ArrayFloats
        val latData = ArrayFloat.D1(1).apply { set(0, 60f) }
        val lonData = ArrayFloat.D1(1).apply { set(0, 10f) }
        val waveData = ArrayFloat.D1(1).apply { set(0, 2f) }
        val cuData = ArrayFloat.D1(1).apply { set(0, 0.5f) }
        val cvData = ArrayFloat.D1(1).apply { set(0, -0.5f) }
        val wuData = ArrayFloat.D1(1).apply { set(0, 5.5f) }
        val wvData = ArrayFloat.D1(1).apply { set(0, -3.5f) }
        val precData = ArrayFloat.D1(1).apply { set(0, 0.1f) }

        //Arrange: Mock the habits of the NetCDF-file

        whenever(mockNcFile.findVariable("lat")).thenReturn(latVar)
        whenever(mockNcFile.findVariable("lon")).thenReturn(lonVar)
        whenever(
            mockNcFile.findVariable(
                "Significant_height_of_combined_wind_waves_and_swell_height_above_ground"
            )
        )
            .thenReturn(waveVar)

        whenever(mockNcFile.findVariable("u-component_of_current_depth_below_sea")).thenReturn(
            currentU
        )
        whenever(mockNcFile.findVariable("v-component_of_current_depth_below_sea")).thenReturn(
            currentV
        )
        whenever(mockNcFile.findVariable("u-component_of_wind_height_above_ground")).thenReturn(
            windU
        )
        whenever(mockNcFile.findVariable("v-component_of_wind_height_above_ground")).thenReturn(
            windV
        )
        whenever(mockNcFile.findVariable("Total_precipitation_height_above_ground")).thenReturn(
            precip
        )

        whenever(latVar.read()).thenReturn(latData)
        whenever(lonVar.read()).thenReturn(lonData)
        whenever(waveVar.read()).thenReturn(waveData)
        whenever(currentU.read()).thenReturn(cuData)
        whenever(currentV.read()).thenReturn(cvData)
        whenever(windU.read()).thenReturn(wuData)
        whenever(windV.read()).thenReturn(wvData)
        whenever(precip.read()).thenReturn(precData)


        //Act
        val result = testGribExtractor.extractGribData(mockNcFile)

        //Assert
        assertEquals(0.1f, result["Total_precipitation_height_above_ground"]?.get(0))
        assertEquals(0.5f, result["u_component_of_current_depth_below_sea"]?.get(0))
        assertEquals(-3.5f, result["v_component_of_wind_height_above_ground"]?.get(0))
    }

    @Test
    fun testExtractGribData_withMissingVariables() {
        //Arrange
        whenever(mockNcFile.findVariable("lat")).thenReturn(null)
        whenever(mockNcFile.findVariable("lon")).thenReturn(null)
        whenever(
            mockNcFile.findVariable(
                "Significant_height_of_combined_wind_waves_and_swell_height_above_ground"
            )
        )
            .thenReturn(null)

        //Act
        val result = testGribExtractor.extractGribData(mockNcFile)

        //Assert
        //Result should be an empty array
        assertEquals(0, result.size)
    }

    @Test
    fun testExtractGribData_whenReadThrowsException() {
        //Arrange
        val latVar = mock(Variable::class.java)

        whenever(mockNcFile.findVariable("lat")).thenReturn(latVar)
        whenever(latVar.read()).thenThrow(RuntimeException("Simulated read failure"))

        //Act
        val result = testGribExtractor.extractGribData(mockNcFile)

        //Assert
        //Should gracefully handle the exception and return empty map
        assertEquals(0, result.size)
    }

    @Test
    fun testExtractGribData_withEmptyArrays() {
        //Arrange
        val latVar = mock(Variable::class.java)
        val lonVar = mock(Variable::class.java)
        val waveVar = mock(Variable::class.java)

        val emptyLatData = ArrayFloat.D1(0)
        val emptyLonData = ArrayFloat.D1(0)
        val emptyWaveData = ArrayFloat.D1(0)

        whenever(mockNcFile.findVariable("lat")).thenReturn(latVar)
        whenever(mockNcFile.findVariable("lon")).thenReturn(lonVar)
        whenever(
            mockNcFile.findVariable(
                "Significant_height_of_combined_wind_waves_and_swell_height_above_ground"
            )
        )
            .thenReturn(waveVar)

        whenever(latVar.read()).thenReturn(emptyLatData)
        whenever(lonVar.read()).thenReturn(emptyLonData)
        whenever(waveVar.read()).thenReturn(emptyWaveData)

        //Act
        val result = testGribExtractor.extractGribData(mockNcFile)

        //Assert
        assertEquals(0, result["latitude"]?.size)
        assertEquals(0, result["longitude"]?.size)
        assertEquals(
            0,
            result["Significant_height_of_combined_wind_waves_and_swell_height_above_ground"]?.size
        )
    }

    @Test
    fun testExtractGribData_withNaNandInfinity() {
        //Arrange
        val waveDataWithNaN = ArrayFloat.D1(3)
            .apply { set(0, Float.NaN); set(1, 2.0f); set(2, Float.POSITIVE_INFINITY) }
        val waveVar = mock(Variable::class.java)

        whenever(
            mockNcFile.findVariable(
                "Significant_height_of_combined_wind_waves_and_swell_height_above_ground"
            )
        )
            .thenReturn(waveVar)

        whenever(waveVar.read()).thenReturn(waveDataWithNaN)

        //Act
        val result = testGribExtractor.extractGribData(mockNcFile)

        //Assert
        val waveData =
            result["Significant_height_of_combined_wind_waves_and_swell_height_above_ground"]

        assertNotNull(waveData)
        assertTrue(waveData?.any { java.lang.Float.isNaN(it) } == true)  // Check if NaN is present
        assertTrue(waveData?.any { it == Float.POSITIVE_INFINITY } == true)  // Check if Infinity is present
    }


}
