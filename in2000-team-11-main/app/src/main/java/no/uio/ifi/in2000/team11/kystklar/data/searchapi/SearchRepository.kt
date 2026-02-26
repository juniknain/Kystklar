package no.uio.ifi.in2000.team11.kystklar.data.searchapi

import android.util.Log

class SearchRepository {
    private val dataSource = SearchApiDataSource()
    private val locationMap = mutableMapOf<String, List<Any>?>()

    suspend fun searchPlaces(query: String): List<String> {
        return try {
            if (query.length < 2) return emptyList()

            val response = dataSource.searchPlaces(query)
            locationMap.clear()

            val formattedResults = response.navn.mapNotNull { sok ->
                try {
                    val placeName = sok.stedsnavn?.firstOrNull()?.skrivemåte
                    if (placeName == null) {
                        return@mapNotNull null
                    }

                    val placeType = sok.navneobjekttype
                    val fylkeName = sok.fylker.firstOrNull()?.fylkesnavn ?: ""
                    val coordinates = sok.geojson?.geometry?.coordinates

                    val formattedPlace = "$placeName, $placeType, $fylkeName"

                    locationMap[formattedPlace] = coordinates

                    formattedPlace
                } catch (e: Exception) {
                    Log.e("SearchRepository", "Error formatting place: ${e.message}")
                    null
                }
            }.filterNot { it.isBlank() }

            formattedResults
        } catch (e: Exception) {
            Log.e("SearchRepository", "Search API error: ${e.message}")
            e.printStackTrace()
            emptyList()
        }
    }

    fun getLocation(place: String): Pair<Double, Double>? {
        val coordinates = locationMap[place] ?: return null

        try {
            if (coordinates.size >= 2 && coordinates[0] is Double && coordinates[1] is Double) {
                return Pair(coordinates[0] as Double, coordinates[1] as Double)
            }

            // Some places gets more than one coordinate
            if (coordinates.isNotEmpty() && coordinates[0] is List<*>) {
                val firstPoint = coordinates[0] as List<*>
                if (firstPoint.size >= 2 && firstPoint[0] is Double && firstPoint[1] is Double) {
                    return Pair(firstPoint[0] as Double, firstPoint[1] as Double)
                }
            }

            return null
        } catch (e: Exception) {
            Log.e("SearchRepository", "Error parsing coordinates: ${e.message}")
            return null
        }
    }

    suspend fun findNearestPlace(latitude: Double, longitude: Double): String {
        return try {
            val response = dataSource.searchNearestPlace(latitude, longitude)
            val placeName = response.navn.firstOrNull()?.stedsnavn?.firstOrNull()?.skrivemåte

            if (placeName.isNullOrBlank()) {
                "..."
            } else {
                placeName
            }
        } catch (e: Exception) {
            Log.e("SearchRepository", "Error finding nearest place: ${e.message}")
            "..."
        }
    }
}
