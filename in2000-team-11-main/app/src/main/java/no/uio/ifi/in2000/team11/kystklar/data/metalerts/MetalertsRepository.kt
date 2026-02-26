package no.uio.ifi.in2000.team11.kystklar.data.metalerts

import android.content.Context
import android.util.Log
import no.uio.ifi.in2000.team11.kystklar.data.NetworkModule
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

class MetalertsRepository(
    private val context: Context,
    private val networkModule: NetworkModule = NetworkModule.getInstance(context)
) {
    private val service: MetalertsService =
        networkModule.retrofit.create(MetalertsService::class.java)
    private var cachedResponse: MetalertsResponse? = null
    private var expirationTime: Long = 0
    private val TAG = "API-fetching - Metalerts"
    private val CACHE_KEY = "metalerts_data"

    suspend fun getCurrentAlerts(): MetalertsResponse? {
        val currentTime = System.currentTimeMillis()

        if (cachedResponse != null && currentTime < expirationTime) {
            Log.d(
                TAG,
                "Using cached metalerts data (expires in ${(expirationTime - currentTime) / 1000} seconds)"
            )
            return cachedResponse
        }

        try {
            networkModule.getDiskCache().getFromCacheWithExpiration<MetalertsResponse>(CACHE_KEY)
                ?.let { cacheResult ->
                    val diskCached = cacheResult.first
                    val diskExpirationTime = cacheResult.second
                    Log.d(TAG, "Using disk-cached metalerts data")
                    cachedResponse = diskCached
                    expirationTime = diskExpirationTime
                    return diskCached
                }
        } catch (e: Exception) {
            Log.e(TAG, "Error reading from disk cache", e)
        }

        return try {
            Log.d(TAG, "Fetching metalerts data")
            val response = service.getCurrentAlerts()

            if (response.isSuccessful) {
                Log.d(TAG, "Metalerts data fetched successfully")

                val minCacheDurationMs = 30 * 60 * 1000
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
                                "Data will expire in $expiresIn minutes (minimum 30 minutes)"
                            )
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "Error parsing Expires header", e)
                        calculatedExpirationTime = currentTimeMs + minCacheDurationMs
                    }
                } ?: Log.d(TAG, "No Expires header found, using default 30 minute cache")

                expirationTime = calculatedExpirationTime
                cachedResponse = response.body()

                response.body()?.let { alerts ->
                    networkModule.getDiskCache().saveToCache(CACHE_KEY, alerts, expirationTime)
                }

                response.body()
            } else {
                Log.e(TAG, "Error fetching metalerts: ${response.code()}")
                Log.e(TAG, "Error message: ${response.errorBody()?.string()}")
                null
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception during metalerts API request", e)
            null
        }
    }
}