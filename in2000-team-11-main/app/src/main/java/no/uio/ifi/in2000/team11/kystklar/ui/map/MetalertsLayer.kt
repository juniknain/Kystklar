package no.uio.ifi.in2000.team11.kystklar.ui.map

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import no.uio.ifi.in2000.team11.kystklar.data.metalerts.MetalertsResponse.Feature
import no.uio.ifi.in2000.team11.kystklar.ui.metalerts.MetalertsViewModel
import no.uio.ifi.in2000.team11.kystklar.ui.theme.Cream
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Overlay

fun createMetalertsOverlay(context: Context, metalertsViewModel: MetalertsViewModel): Overlay {
    return object : Overlay() {
         override fun draw(canvas: Canvas?, mapView: MapView?, shadow: Boolean) {
            if (shadow || canvas == null || mapView == null) return

            val features = metalertsViewModel.mapAlerts.value

            for (feature in features) {
                when (feature.geometry.type) {
                    "Polygon" -> {
                        drawPolygon(feature, canvas, mapView)
                    }

                    "MultiPolygon" -> {
                        drawMultiPolygon(feature, canvas, mapView)
                    }
                }
            }
        }

        private fun drawPolygon(feature: Feature, canvas: Canvas, mapView: MapView) {
            val points = mutableListOf<GeoPoint>()

            (feature.geometry.coordinates[0] as List<*>).forEach { coordinate ->
                val coordinates = coordinate as List<*>
                val lon = coordinates[0] as Double
                val lat = coordinates[1] as Double
                points.add(GeoPoint(lat, lon))
            }

            drawPolygonPath(points, feature, canvas, mapView)
        }

        private fun drawMultiPolygon(feature: Feature, canvas: Canvas, mapView: MapView) {
            (feature.geometry.coordinates as List<*>).forEach { polygon ->
                (polygon as List<*>).forEach { ring ->
                    val points = mutableListOf<GeoPoint>()

                    (ring as List<*>).forEach { coordinate ->
                        val coordinates = coordinate as List<*>
                        val lon = coordinates[0] as Double
                        val lat = coordinates[1] as Double
                        points.add(GeoPoint(lat, lon))
                    }

                    drawPolygonPath(points, feature, canvas, mapView)
                }
            }
        }

        private fun drawPolygonPath(
            points: List<GeoPoint>,
            feature: Feature,
            canvas: Canvas,
            mapView: MapView
        ) {
            if (points.isEmpty()) return

            val path = Path()
            val firstPoint = mapView.projection.toPixels(points[0], null)
            path.moveTo(firstPoint.x.toFloat(), firstPoint.y.toFloat())

            for (i in 1 until points.size) {
                val point = mapView.projection.toPixels(points[i], null)
                path.lineTo(point.x.toFloat(), point.y.toFloat())
            }

            path.close()

            val useColor = getColorForFeature(feature)

            val fillPaint = Paint().apply {
                style = Paint.Style.FILL
                color = useColor.copy(alpha = 0.2f).toArgb()
                isAntiAlias = true
            }

            val strokePaint = Paint().apply {
                style = Paint.Style.STROKE
                strokeWidth = 3f
                color = useColor.toArgb()
                isAntiAlias = true
            }

            canvas.drawPath(path, fillPaint)
            canvas.drawPath(path, strokePaint)
        }
    }
}

private fun getColorForFeature(feature: Feature): Color {
    val color = feature.properties.riskMatrixColor
    return when (color) {
        "Yellow" -> Color.Yellow
        "Red" -> Color.Red
        "Orange" -> Color(0xFFFFA500)
        else -> Cream
    }
}