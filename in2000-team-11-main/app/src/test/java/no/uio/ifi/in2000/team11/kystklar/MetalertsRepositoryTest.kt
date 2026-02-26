package no.uio.ifi.in2000.team11.kystklar

import kotlinx.coroutines.test.runTest
import no.uio.ifi.in2000.team11.kystklar.data.metalerts.Feature
import no.uio.ifi.in2000.team11.kystklar.data.metalerts.Geometry
import no.uio.ifi.in2000.team11.kystklar.data.metalerts.Metalerts
import no.uio.ifi.in2000.team11.kystklar.data.metalerts.MetalertsService
import no.uio.ifi.in2000.team11.kystklar.data.metalerts.MetalertsRepository
import no.uio.ifi.in2000.team11.kystklar.data.metalerts.Properties
import no.uio.ifi.in2000.team11.kystklar.data.metalerts.Resource
import no.uio.ifi.in2000.team11.kystklar.data.metalerts.When
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.kotlin.whenever

class MetalertsRepositoryTest {
    private lateinit var dataSource: MetalertsService
    private lateinit var repository: MetalertsRepository

    @Before
    fun setUp() {
        dataSource = mock(MetalertsService::class.java)
        repository = MetalertsRepository(dataSource)
    }

    @Test
    fun testGetMetAlertsThrowException() = runTest {
        //Arrange
        whenever(dataSource.fetchMetAlerts()).thenThrow(RuntimeException("Test exception"))

        //Act
        val result: Metalerts? = repository.getMetAlerts()

        //Assert
        assertNull(result)
    }

    @Test
    fun testGetMetAlertsReturnsNullFromDataSource() = runTest {
        //Arrange
        whenever(dataSource.fetchMetAlerts()).thenReturn(null)

        //Act
        val result = repository.getMetAlerts()

        //Assert
        assertNull(result)
    }

    @Test
    fun testGetMetAlertsReturnsValidData() = runTest {
        //Arrange
        val dummyData = Metalerts(
            features = listOf(
                Feature(
                    geometry = Geometry(
                        coordinates = listOf(listOf(listOf(10.0, 60.0))),
                        type = "Polygon"
                    ),
                    properties = Properties(
                        altitude_above_sea_level = 100,
                        area = "Testområde",
                        awarenessResponse = "Observe",
                        awarenessSeriousness = "Moderate",
                        awareness_level = "Yellow",
                        awareness_type = "Flood",
                        ceiling_above_sea_level = 200,
                        certainty = "Likely",
                        consequences = "Minor flooding",
                        contact = "met.no",
                        county = listOf("Oslo"),
                        description = "Testbeskrivelse",
                        event = "Flood",
                        eventAwarenessName = "Flood Warning",
                        eventEndingTime = "2025-05-20T12:00:00Z",
                        geographicDomain = "Oslofjord",
                        id = "test123",
                        instruction = "Be careful",
                        municipality = listOf("Oslo"),
                        resources = listOf(Resource("image",
                            "image/png",
                            "http://example.com/img.png")),
                        riskMatrixColor = "yellow",
                        severity = "Moderate",
                        status = "Actual",
                        title = "Flood warning for Oslo",
                        triggerLevel = "Medium",
                        type = "Alert",
                        web = "http://example.com"
                    ),
                    type = "Feature",
                    `when` = When(interval = listOf("2025-05-19T00:00:00Z", "2025-05-20T12:00:00Z"))
                )
            ),
            lang = "en",
            lastChange = "2025-05-13T10:00:00Z",
            type = "AlertCollection"
        )

        whenever(dataSource.fetchMetAlerts()).thenReturn(dummyData)

        //Act
        val result = repository.getMetAlerts()

        //Assert
        assertNotNull(result)
        assertEquals("en", result?.lang)
        assertEquals(1, result?.features?.size)
        assertEquals("Flood warning for Oslo", result?.features?.first()?.properties?.title)
    }
}
