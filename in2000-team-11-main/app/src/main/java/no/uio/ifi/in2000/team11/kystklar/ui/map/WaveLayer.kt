package no.uio.ifi.in2000.team11.kystklar.ui.map

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.LiveData
import no.uio.ifi.in2000.team11.kystklar.R
import no.uio.ifi.in2000.team11.kystklar.data.gribdata.WaveDataPoint
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Overlay
import java.math.RoundingMode
import java.text.DecimalFormat

@Composable
fun WaveLayer(
    waveData: LiveData<List<WaveDataPoint>>,
    zoom: Double,
    selectedLatitude: Double,
    selectedLongitude: Double,
    radius: Double = 10.0
) {
    val context = LocalContext.current
    val waveDataList = waveData.value ?: emptyList()

    createWaveOverlay(
        context,
        waveDataList,
        zoom,
        selectedLatitude,
        selectedLongitude,
        radius
    )
}

fun createWaveOverlay(
    context: Context,
    waveData: List<WaveDataPoint>,
    zoom: Double,
    selectedLatitude: Double,
    selectedLongitude: Double,
    radius: Double = 10.0
): Overlay {
    return object : Overlay() {
        private val textPaint = Paint().apply {
            color = ContextCompat.getColor(context, android.R.color.black)
            textSize = 30f
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }

        override fun draw(canvas: Canvas?, mapView: MapView?, shadow: Boolean) {
            if (shadow || canvas == null || mapView == null) return

            val df = DecimalFormat("#")
            df.roundingMode = RoundingMode.UP

            val validData = waveData.filter { !it.waveHeight.isNaN() }

            val pointsInRadius = validData.filter { dataPoint ->
                calculateDistance(
                    selectedLatitude, selectedLongitude,
                    dataPoint.latitude.toDouble(), dataPoint.longitude.toDouble()
                ) <= radius
            }

            val visiblePoints = filterOverlappingPoints(pointsInRadius, zoom)

            for (point in visiblePoints) {
                val geoPoint = GeoPoint(point.latitude.toDouble(), point.longitude.toDouble())
                val screenPoint = mapView.projection.toPixels(geoPoint, null)

                val waveHeightFormatted = df.format(100 * point.waveHeight) + " cm"

                val icon = ContextCompat.getDrawable(context, R.drawable.ic_waves)
                if (icon != null) {
                    icon.setBounds(
                        screenPoint.x - icon.intrinsicWidth / 2,
                        screenPoint.y - icon.intrinsicHeight,
                        screenPoint.x + icon.intrinsicWidth / 2,
                        screenPoint.y
                    )
                    icon.draw(canvas)
                }

                canvas.drawText(
                    waveHeightFormatted,
                    screenPoint.x.toFloat(),
                    screenPoint.y.toFloat() + 20f,
                    textPaint
                )
            }
        }
    }
}

private fun filterOverlappingPoints(
    points: List<WaveDataPoint>,
    zoom: Double
): List<WaveDataPoint> {
    val distanceThreshold = calculateDistanceThreshold(zoom)
    val groups = mutableListOf<MutableList<WaveDataPoint>>()

    for (point in points) {
        var addedToGroup = false

        for (group in groups) {
            if (isWithinDistanceToGroup(point, group, distanceThreshold)) {
                group.add(point)
                addedToGroup = true
                break
            }
        }

        if (!addedToGroup) {
            groups.add(mutableListOf(point))
        }
    }

    return groups.map { group -> group.maxByOrNull { it.waveHeight } ?: group.first() }
}

private fun isWithinDistanceToGroup(
    point: WaveDataPoint,
    group: List<WaveDataPoint>,
    threshold: Double
): Boolean {
    return group.any { existingPoint ->
        calculateDistance(
            point.latitude.toDouble(),
            point.longitude.toDouble(),
            existingPoint.latitude.toDouble(),
            existingPoint.longitude.toDouble()
        ) < threshold
    }
}