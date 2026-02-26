package no.uio.ifi.in2000.team11.kystklar.ui.map

import android.app.Application
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team11.kystklar.data.gribdata.CurrentDataPoint
import no.uio.ifi.in2000.team11.kystklar.data.gribdata.PrecipitationDataPoint
import no.uio.ifi.in2000.team11.kystklar.data.gribdata.WaveDataPoint
import no.uio.ifi.in2000.team11.kystklar.data.gribdata.WindDataPoint
import no.uio.ifi.in2000.team11.kystklar.data.gribapi.GribWeatherType
import no.uio.ifi.in2000.team11.kystklar.data.setting.SettingRepository
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Overlay
import kotlin.math.roundToInt
import androidx.core.graphics.toColorInt

@Composable
fun warningLayer(
    mapViewModel: MapViewModel,
    settingRepository: SettingRepository = SettingRepository.getInstance(
        LocalContext.current.applicationContext as Application
    )
): Overlay {
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        settingRepository.initializeSettingValues()
    }

    val currentArea by mapViewModel.area.collectAsState()
    val waveDataLive by mapViewModel.waveData.collectAsState()
    val currentDataLive by mapViewModel.currentData.collectAsState()
    val windDataLive by mapViewModel.windData.collectAsState()
    val precipitationDataLive by mapViewModel.precipitationData.collectAsState()

    val waveData by waveDataLive.observeAsState()
    val currentData by currentDataLive.observeAsState()
    val windData by windDataLive.observeAsState()
    val precipitationData by precipitationDataLive.observeAsState()

    val selectedLayer by mapViewModel.selectedLayer.collectAsState()

    val maxWaveThreshold by settingRepository.maxWave.collectAsState()
    val maxCurrentThreshold by settingRepository.maxCurrent.collectAsState()
    val maxWindThreshold by settingRepository.maxWind.collectAsState()
    val maxPrecipitationThreshold by settingRepository.maxPrecipitation.collectAsState()

    val dataAndThresholdsReady = when (selectedLayer) {
        GribWeatherType.WAVES -> waveData != null && maxWaveThreshold != null
        GribWeatherType.CURRENT -> currentData != null && maxCurrentThreshold != null
        GribWeatherType.WIND -> windData != null && maxWindThreshold != null
        GribWeatherType.PRECIPITATION -> precipitationData != null && maxPrecipitationThreshold != null
        else -> false
    }

    LaunchedEffect(currentArea) {
        mapViewModel.viewModelScope.launch {
            mapViewModel.gribRepository.fetchDataFor(GribWeatherType.WAVES, currentArea)
            mapViewModel.gribRepository.fetchDataFor(GribWeatherType.CURRENT, currentArea)
            mapViewModel.gribRepository.fetchDataFor(GribWeatherType.WIND, currentArea)
            mapViewModel.gribRepository.fetchDataFor(GribWeatherType.PRECIPITATION, currentArea)
        }
    }

    return object : Overlay() {
        private val polygonFillPaint = Paint().apply {
            style = Paint.Style.FILL
            color = "#80FF22BB".toColorInt() // Purple with alpha (80 = 50%)
            isAntiAlias = true
        }

        private val polygonStrokePaint = Paint().apply {
            style = Paint.Style.STROKE
            color = "#FF22BB".toColorInt() // Solid purple
            strokeWidth = 3f
            isAntiAlias = true
        }

        override fun draw(canvas: Canvas?, mapView: MapView?, shadow: Boolean) {
            if (shadow || canvas == null || mapView == null || !dataAndThresholdsReady) return

            val polygons = when (selectedLayer) {
                GribWeatherType.WAVES -> {
                    waveData?.let { generateWarningAreasForWaves(it, maxWaveThreshold) }
                        ?: emptyList()
                }

                GribWeatherType.CURRENT -> {
                    currentData?.let { generateWarningAreasForCurrent(it, maxCurrentThreshold) }
                        ?: emptyList()
                }

                GribWeatherType.WIND -> {
                    windData?.let { generateWarningAreasForWind(it, maxWindThreshold) }
                        ?: emptyList()
                }

                GribWeatherType.PRECIPITATION -> {
                    precipitationData?.let {
                        generateWarningAreasForPrecipitation(
                            it,
                            maxPrecipitationThreshold
                        )
                    } ?: emptyList()
                }

                else -> emptyList()
            }

            for (polygon in polygons) {
                drawPolygon(polygon, canvas, mapView)
            }
        }

        private fun drawPolygon(points: List<GeoPoint>, canvas: Canvas, mapView: MapView) {
            if (points.isEmpty()) return

            val path = Path()
            val firstPoint = mapView.projection.toPixels(points[0], null)
            path.moveTo(firstPoint.x.toFloat(), firstPoint.y.toFloat())

            for (i in 1 until points.size) {
                val point = mapView.projection.toPixels(points[i], null)
                path.lineTo(point.x.toFloat(), point.y.toFloat())
            }

            path.close()

            canvas.drawPath(path, polygonFillPaint)
            canvas.drawPath(path, polygonStrokePaint)
        }
    }
}
private fun <T> generateWarningAreas(
    dataPoints: List<T>,
    threshold: Float?,
    getDangerValue: (T) -> Float,
    getLat: (T) -> Float,
    getLon: (T) -> Float
): List<List<GeoPoint>> {
    if (threshold == null) return emptyList()

    val sortedData = dataPoints.sortedWith(
        compareBy({ -getLat(it) }, { getLon(it) })
    )

    val gridMap = sortedData.groupBy {
        (getLat(it) * 100).roundToInt() / 100.0
    }

    val dangerousPolygons = mutableListOf<List<GeoPoint>>()

    gridMap.values.forEach { row ->
        val sortedRow = row.sortedBy { getLon(it) }
        var currentStart: T? = null

        sortedRow.forEachIndexed { index, point ->
            if (getDangerValue(point) >= threshold) {
                if (currentStart == null) {
                    currentStart = point
                }

                if (index == sortedRow.size - 1 && currentStart != null) {
                    val polygonPoints = createPolygonForSegment(
                        getLat(currentStart).toDouble(), getLon(currentStart).toDouble(),
                        getLat(point).toDouble(), getLon(point).toDouble()
                    )
                    dangerousPolygons.add(polygonPoints)
                    currentStart = null
                }
            } else {
                if (currentStart != null) {
                    val previousPoint = sortedRow[index - 1]
                    val polygonPoints = createPolygonForSegment(
                        getLat(currentStart).toDouble(), getLon(currentStart).toDouble(),
                        getLat(previousPoint).toDouble(), getLon(previousPoint).toDouble()
                    )
                    dangerousPolygons.add(polygonPoints)
                    currentStart = null
                }
            }
        }
    }
    return dangerousPolygons
}

private fun generateWarningAreasForWaves(
    waveData: List<WaveDataPoint>,
    threshold: Float?
): List<List<GeoPoint>> {
    return generateWarningAreas(
        dataPoints = waveData,
        threshold = threshold,
        getDangerValue = { it.waveHeight },
        getLat = { it.latitude },
        getLon = { it.longitude }
    )
}

private fun generateWarningAreasForCurrent(
    currentData: List<CurrentDataPoint>,
    threshold: Float?
): List<List<GeoPoint>> {
    return generateWarningAreas(
        dataPoints = currentData,
        threshold = threshold,
        getDangerValue = { it.currentSpeed },
        getLat = { it.latitude },
        getLon = { it.longitude }
    )
}

private fun generateWarningAreasForWind(
    windData: List<WindDataPoint>,
    threshold: Float?
): List<List<GeoPoint>> {
    return generateWarningAreas(
        dataPoints = windData,
        threshold = threshold,
        getDangerValue = { it.windSpeed },
        getLat = { it.latitude },
        getLon = { it.longitude }
    )
}

private fun generateWarningAreasForPrecipitation(
    precipData: List<PrecipitationDataPoint>,
    threshold: Float?
): List<List<GeoPoint>> {
    return generateWarningAreas(
        dataPoints = precipData,
        threshold = threshold,
        getDangerValue = { it.precipitation },
        getLat = { it.latitude },
        getLon = { it.longitude }
    )
}

private fun createPolygonForSegment(
    startLat: Double, startLon: Double,
    endLat: Double, endLon: Double
): List<GeoPoint> {
    val bufferSizeX = 0.01
    val bufferSizeY = 0.025

    return listOf(
        GeoPoint(startLat + bufferSizeY, startLon - bufferSizeX),
        GeoPoint(endLat + bufferSizeY, endLon + bufferSizeX),
        GeoPoint(endLat - bufferSizeY, endLon + bufferSizeX),
        GeoPoint(startLat - bufferSizeY, startLon - bufferSizeX),
        GeoPoint(startLat + bufferSizeY, startLon - bufferSizeX)
    )
}