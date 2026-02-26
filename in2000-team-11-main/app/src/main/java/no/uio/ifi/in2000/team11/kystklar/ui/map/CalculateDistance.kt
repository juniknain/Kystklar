package no.uio.ifi.in2000.team11.kystklar.ui.map

import android.annotation.SuppressLint
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

// This function calculates a distance threshold based on the zoom level.
// This might need to be adjusted
// First number is the zoom level, the second number is the distance in km
fun calculateDistanceThreshold(zoom: Double): Double {
    return when {
        zoom < 2 -> 5.5
        zoom < 4 -> 5.0
        zoom < 6 -> 4.5
        zoom < 8 -> 4.0
        zoom < 10 -> 3.0
        zoom < 12 -> 2.0
        zoom < 14 -> 1.0
        zoom < 16 -> 0.5
        zoom < 18 -> 0.3
        zoom < 20 -> 0.1
        else -> 0.01
    }
}

// Used AI for this one
// Haversine formula for geographic distances
fun calculateDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    val earthR = 6371.0 // Earth radius in kilometers

    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)

    val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2) * sin(dLon / 2)

    val c = 2 * atan2(sqrt(a), sqrt(1 - a))

    return earthR * c // Distance in kilometers
}

// Used AI for this too
// Function for formatting doubles to coordinate print
@SuppressLint("DefaultLocale")
fun formatCoordinates(latitude: Double, longitude: Double): String {
    // Format latitude
    val latDirection = if (latitude >= 0) "N" else "S"
    val absLat = abs(latitude)
    val latDegrees = absLat.toInt()
    val latMinutes = ((absLat - latDegrees) * 60).toInt()
    val latSeconds = ((absLat - latDegrees - latMinutes / 60.0) * 3600).toFloat()

    // Format longitude
    val lngDirection = if (longitude >= 0) "E" else "W"
    val absLng = abs(longitude)
    val lngDegrees = absLng.toInt()
    val lngMinutes = ((absLng - lngDegrees) * 60).toInt()
    val lngSeconds = ((absLng - lngDegrees - lngMinutes / 60.0) * 3600).toFloat()

    return String.format(
        "%d°%02d'%04.1f\"%s %d°%02d'%04.1f\"%s",
        latDegrees, latMinutes, latSeconds, latDirection,
        lngDegrees, lngMinutes, lngSeconds, lngDirection
    )
}

// AI again
// Calculates the direction of the user
fun calculateBearing(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Float {
    val lat1Rad = Math.toRadians(lat1)
    val lat2Rad = Math.toRadians(lat2)
    val lonDiffRad = Math.toRadians(lon2 - lon1)

    val y = sin(lonDiffRad) * cos(lat2Rad)
    val x = cos(lat1Rad) * sin(lat2Rad) -
            sin(lat1Rad) * cos(lat2Rad) * cos(lonDiffRad)

    var bearing = Math.toDegrees(atan2(y, x)).toFloat()
    if (bearing < 0) {
        bearing += 360f
    }

    return bearing
}

// AI
// To determine if a user is inside a polygon
fun isPointInPolygon(point: Pair<Double, Double>, polygon: List<List<Double>>): Boolean {
    var inside = false
    var j = polygon.size - 1

    for (i in polygon.indices) {
        val xi = polygon[i][0]
        val yi = polygon[i][1]
        val xj = polygon[j][0]
        val yj = polygon[j][1]

        val intersect = ((yi > point.second) != (yj > point.second)) &&
                (point.first < (xj - xi) * (point.second - yi) / (yj - yi) + xi)

        if (intersect) inside = !inside
        j = i
    }

    return inside
}