package no.uio.ifi.in2000.team11.kystklar.ui.map

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.LiveData
import no.uio.ifi.in2000.team11.kystklar.R
import no.uio.ifi.in2000.team11.kystklar.data.gribdata.PrecipitationDataPoint
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Overlay
import java.text.DecimalFormat

@Composable
fun PrecipitationLayer(
    precipitationData: LiveData<List<PrecipitationDataPoint>>,
    zoom: Double,
    selectedLatitude: Double,
    selectedLongitude: Double,
    radius: Double = 10.0
) {
    val context = LocalContext.current
    val precipitationDataList = precipitationData.value ?: emptyList()

    createPrecipitationOverlay(
        context,
        precipitationDataList,
        zoom,
        selectedLatitude,
        selectedLongitude,
        radius
    )
}

fun createPrecipitationOverlay(
    context: Context,
    precipitationData: List<PrecipitationDataPoint>,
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

            val validData = precipitationData.filter {
                !it.precipitation.isNaN() && it.precipitation.toDouble() != 0.0
            }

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

                val precipitationFormatted = df.format(point.precipitation) + " mm"

                // Draw the rain icon
                val icon = ContextCompat.getDrawable(context, R.drawable.ic_cloud_rain)
                if (icon != null) {
                    icon.setBounds(
                        screenPoint.x - icon.intrinsicWidth / 2,
                        screenPoint.y - icon.intrinsicHeight,
                        screenPoint.x + icon.intrinsicWidth / 2,
                        screenPoint.y
                    )
                    icon.draw(canvas)
                }

                // Draw the text
                canvas.drawText(
                    precipitationFormatted,
                    screenPoint.x.toFloat(),
                    screenPoint.y.toFloat() + 40f,
                    textPaint
                )
            }
        }
    }
}

private fun filterOverlappingPoints(
    points: List<PrecipitationDataPoint>,
    zoom: Double
): List<PrecipitationDataPoint> {
    val distanceThreshold = calculateDistanceThreshold(zoom)
    val groups = mutableListOf<MutableList<PrecipitationDataPoint>>()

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

    return groups.map { group -> group.maxByOrNull { it.precipitation } ?: group.first() }
}

private fun isWithinDistanceToGroup(
    point: PrecipitationDataPoint,
    group: List<PrecipitationDataPoint>,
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