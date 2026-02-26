package no.uio.ifi.in2000.team11.kystklar.ui.map

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.LiveData
import no.uio.ifi.in2000.team11.kystklar.R
import no.uio.ifi.in2000.team11.kystklar.data.gribdata.WindDataPoint
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Overlay
import java.text.DecimalFormat
import androidx.core.graphics.withTranslation

@Composable
fun WindLayer(
    windData: LiveData<List<WindDataPoint>>,
    zoom: Double,
    selectedLatitude: Double,
    selectedLongitude: Double,
    radius: Double = 10.0
) {
    val context = LocalContext.current
    val windDataList = windData.value ?: emptyList()

    createWindOverlay(
        context,
        windDataList,
        zoom,
        selectedLatitude,
        selectedLongitude,
        radius
    )
}

fun createWindOverlay(
    context: Context,
    windData: List<WindDataPoint>,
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

            val df = DecimalFormat("#.##")
            df.decimalFormatSymbols = java.text.DecimalFormatSymbols().apply {
                decimalSeparator = '.'
            }

            val validData = windData.filter { !it.windSpeed.isNaN() }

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

                val windSpeedFormatted = df.format(point.windSpeed) + " m/s"

                val icon = ContextCompat.getDrawable(context, R.drawable.ic_arrow)
                if (icon != null) {
                    // Save the canvas state to restore after rotation
                    canvas.withTranslation(screenPoint.x.toFloat(), screenPoint.y.toFloat()) {
                        rotate((point.windDirection * (180 / Math.PI)).toFloat())

                        icon.setBounds(
                            -icon.intrinsicWidth / 2,
                            -icon.intrinsicHeight,  // Anchor at bottom
                            icon.intrinsicWidth / 2,
                            0
                        )
                        icon.draw(this)
                    }
                }

                canvas.drawText(
                    windSpeedFormatted,
                    screenPoint.x.toFloat(),
                    screenPoint.y.toFloat() + 40f,
                    textPaint
                )
            }
        }
    }
}

private fun filterOverlappingPoints(
    points: List<WindDataPoint>,
    zoom: Double
): List<WindDataPoint> {
    val distanceThreshold = calculateDistanceThreshold(zoom)
    val groups = mutableListOf<MutableList<WindDataPoint>>()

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

    return groups.map { group -> group.maxByOrNull { it.windSpeed } ?: group.first() }
}

private fun isWithinDistanceToGroup(
    point: WindDataPoint,
    group: List<WindDataPoint>,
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