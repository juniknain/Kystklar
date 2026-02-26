package no.uio.ifi.in2000.team11.kystklar.data.locationforecast

import android.content.Context
import android.util.Log
import no.uio.ifi.in2000.team11.kystklar.data.NetworkModule
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.ConcurrentHashMap

class LocationForecastRepository(
    private val context: Context,
    private val networkModule: NetworkModule = NetworkModule.getInstance(context)
) {
    private val service: LocationForecastService = networkModule.retrofit.create(
        LocationForecastService::class.java
    )
    private val locationCache = ConcurrentHashMap<String, CacheData>()
    private val TAG = "API-fetching - Location"
    private val CACHE_KEY = "location_forecast"

    private data class CacheData(
        val response: LocationForecastResponse?,
        val expirationTime: Long
    )

    suspend fun getForecast(lat: Double, lon: Double): LocationForecastResponse? {
        val truncatedLat = String.format(Locale.US, "%.4f", lat).toDouble()
        val truncatedLon = String.format(Locale.US, "%.4f", lon).toDouble()
        val cacheKey = "${CACHE_KEY}_${truncatedLat}_${truncatedLon}"
        val currentTime = System.currentTimeMillis()

        locationCache[cacheKey]?.let { cachedData ->
            if (currentTime < cachedData.expirationTime) {
                val remainingTime = (cachedData.expirationTime - currentTime) / 1000
                Log.d(
                    TAG,
                    "Using in-memory cache for $truncatedLat,$truncatedLon (expires in $remainingTime seconds)"
                )
                return cachedData.response
            } else {
                locationCache.remove(cacheKey)
            }
        }

        try {
            networkModule.getDiskCache()
                .getFromCacheWithExpiration<LocationForecastResponse>(cacheKey)
                ?.let { cacheResult ->
                    val diskCached = cacheResult.first
                    val diskExpirationTime = cacheResult.second
                    if (currentTime < diskExpirationTime) {
                        Log.d(
                            TAG,
                            "Using disk-cached forecast data for $truncatedLat,$truncatedLon"
                        )
                        locationCache[cacheKey] = CacheData(diskCached, diskExpirationTime)
                        return diskCached
                    }
                }
        } catch (e: Exception) {
            Log.e(TAG, "Error reading from disk cache", e)
        }

        return try {
            val response = service.getForecast(truncatedLat, truncatedLon)

            if (response.isSuccessful) {
                Log.d(TAG, "API request successful for $truncatedLat,$truncatedLon")

                val minCacheDurationMs = 15 * 60 * 1000
                val currentTimeMs = System.currentTimeMillis()
                var calculatedExpirationTime = currentTimeMs + minCacheDurationMs

                response.headers()["Expires"]?.let { expiresHeader ->
                    try {
                        val format = SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss 'GMT'", Locale.US)
                        format.timeZone = TimeZone.getTimeZone("GMT")
                        val expiresDate = format.parse(expiresHeader)
                        expiresDate?.let {
                            calculatedExpirationTime =
                                maxOf(it.time, currentTimeMs + minCacheDurationMs)
                            val expiresIn = (calculatedExpirationTime - currentTimeMs) / 1000 / 60
                            Log.d(
                                TAG,
                                "Data will expire in $expiresIn minutes (minimum 15 minutes)"
                            )
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "Error parsing Expires header", e)
                        calculatedExpirationTime = currentTimeMs + minCacheDurationMs
                    }
                } ?: Log.d(TAG, "No Expires header found, using default 15 minute cache")

                val forecastData = response.body()
                forecastData?.let { forecast ->
                    locationCache[cacheKey] = CacheData(forecast, calculatedExpirationTime)
                    networkModule.getDiskCache().saveToCache(
                        cacheKey,
                        forecast,
                        calculatedExpirationTime
                    )
                }

                forecastData
            } else {
                Log.e(TAG, "API request failed with code: ${response.code()}")
                Log.e(TAG, "Error message: ${response.errorBody()?.string()}")
                null
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception during API request", e)
            null
        }
    }

    fun clearCache() {
        locationCache.clear()
    }
}