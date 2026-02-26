package no.uio.ifi.in2000.team11.kystklar.ui.map

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.LiveData
import no.uio.ifi.in2000.team11.kystklar.R
import no.uio.ifi.in2000.team11.kystklar.data.gribdata.CurrentDataPoint
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Overlay
import java.text.DecimalFormat
import androidx.core.graphics.withTranslation

@Composable
fun CurrentLayer(
    currentData: LiveData<List<CurrentDataPoint>>,
    zoom: Double,
    selectedLatitude: Double,
    selectedLongitude: Double,
    radius: Double = 10.0
) {
    val context = LocalContext.current
    val currentDataList = currentData.value ?: emptyList()

    createCurrentOverlay(
        context,
        currentDataList,
        zoom,
        selectedLatitude,
        selectedLongitude,
        radius
    )
}

fun createCurrentOverlay(
    context: Context,
    currentData: List<CurrentDataPoint>,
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

            val validData = currentData.filter { !it.currentSpeed.isNaN() }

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

                val currentSpeedFormatted = df.format(point.currentSpeed) + " m/s"

                val icon = ContextCompat.getDrawable(context, R.drawable.ic_arrow)
                if (icon != null) {
                    canvas.withTranslation(screenPoint.x.toFloat(), screenPoint.y.toFloat()) {

                        rotate((point.currentDirection * (180 / Math.PI)).toFloat())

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
                    currentSpeedFormatted,
                    screenPoint.x.toFloat(),
                    screenPoint.y.toFloat() + 40f,
                    textPaint
                )
            }
        }
    }
}

private fun filterOverlappingPoints(
    points: List<CurrentDataPoint>,
    zoom: Double
): List<CurrentDataPoint> {
    val distanceThreshold = calculateDistanceThreshold(zoom)
    val groups = mutableListOf<MutableList<CurrentDataPoint>>()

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

    return groups.map { group -> group.maxByOrNull { it.currentSpeed } ?: group.first() }
}

private fun isWithinDistanceToGroup(
    point: CurrentDataPoint,
    group: List<CurrentDataPoint>,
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