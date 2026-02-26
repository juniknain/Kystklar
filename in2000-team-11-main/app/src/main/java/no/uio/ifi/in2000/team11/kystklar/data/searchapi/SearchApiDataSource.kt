package no.uio.ifi.in2000.team11.kystklar.data.searchapi

import android.util.Log
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.headers
import io.ktor.http.URLBuilder
import io.ktor.http.URLProtocol
import io.ktor.http.encodedPath
import kotlinx.coroutines.coroutineScope
import no.uio.ifi.in2000.team11.kystklar.data.APIClient

class SearchApiDataSource {
    private var prevLat = 0.0
    private var prevLon = 0.0
    private var currentUrl: SearchApiData? = null

    suspend fun searchPlaces(query: String, limit: Int = 20): SearchApiData =
        coroutineScope {
            try {
                val url = URLBuilder().apply {
                    protocol = URLProtocol.HTTPS
                    host = "api.kartverket.no"
                    encodedPath = "/stedsnavn/v1/sted"
                    parameters.append("sok", query)
                    parameters.append("fuzzy", "true")
                    parameters.append("utkoordsys", "4258")
                    parameters.append("treffPerSide", limit.toString())
                    parameters.append("side", "1")
                }.build()

                val response = APIClient.client
                    .get(url) {
                        headers {
                            append("Accept", "application/json")
                        }
                    }
                    .body<SearchApiData>()
                response
            } catch (e: Exception) {
                Log.e("SearchApiDataSource", "API call failed: ${e.message}", e)
                throw e
            }
        }

    suspend fun searchNearestPlace(lat: Double, lon: Double): SearchApiData =
        if (prevLat != lat && prevLon != lon) {
            coroutineScope {
                try {
                    val radius = 1000 // Sets the searching radius
                    val url = URLBuilder().apply {
                        protocol = URLProtocol.HTTPS
                        host = "api.kartverket.no"
                        encodedPath = "/stedsnavn/v1/punkt"
                        parameters.append("nord", lat.toString())
                        parameters.append("ost", lon.toString())
                        parameters.append("koordsys", "4258")
                        parameters.append("radius", radius.toString())
                    }.build()

                    val response = APIClient.client
                        .get(url) {
                            headers {
                                append("Accept", "application/json")
                            }
                        }
                        .body<SearchApiData>()

                    prevLat = lat
                    prevLon = lon
                    currentUrl = response

                    response
                } catch (e: Exception) {
                    Log.e("SearchApiDataSource", "API call failed: ${e.message}")
                    throw e
                }
            }
        } else {
            currentUrl ?: throw IllegalStateException("No cached data available")
        }
}