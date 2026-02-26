package no.uio.ifi.in2000.team11.kystklar.data.gribapi

import android.content.Context
import android.util.Log
import io.ktor.http.HttpHeaders
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import no.uio.ifi.in2000.team11.kystklar.data.NetworkModule
import ucar.nc2.NetcdfFile
import ucar.nc2.NetcdfFiles
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.ConcurrentHashMap

class GribService(private val context: Context) {
    private val TAG = "API-fetching - GRIB"
    private val CACHE_KEY = "grib_data"
    private val networkModule = NetworkModule.getInstance(context)
    private val gribCache = ConcurrentHashMap<String, CacheData>()

    private data class CacheData(
        val file: File,
        val expirationTime: Long
    )

    suspend fun fetchGribData(area: String, content: String): NetcdfFile {
        val cacheKey = "${CACHE_KEY}_${area}_${content}"
        val currentTime = System.currentTimeMillis()

        gribCache[cacheKey]?.let { cachedData ->
            if (currentTime < cachedData.expirationTime) {
                val remainingTime = (cachedData.expirationTime - currentTime) / 1000
                Log.d(
                    TAG,
                    "Using in-memory GRIB cache for $area,$content (expires in $remainingTime seconds)"
                )

                try {
                    return NetcdfFiles.open(cachedData.file.absolutePath)
                } catch (e: Exception) {
                    Log.e(TAG, "Error opening cached GRIB file: ${e.message}")
                    gribCache.remove(cacheKey)
                }
            } else {
                gribCache.remove(cacheKey)
                cachedData.file.delete()
            }
        }

        try {
            networkModule.getDiskCache().getFileWithExpiration(cacheKey)?.let { cacheResult ->
                val diskCachedFile = cacheResult.first
                val diskExpirationTime = cacheResult.second

                if (currentTime < diskExpirationTime) {
                    Log.d(TAG, "Using disk-cached GRIB data for $area,$content")
                    gribCache[cacheKey] = CacheData(diskCachedFile, diskExpirationTime)
                    return NetcdfFiles.open(diskCachedFile.absolutePath)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error reading GRIB from disk cache", e)
        }

        return withContext(Dispatchers.IO) {
            val url =
                "https://in2000.api.met.no/weatherapi/gribfiles/1.1/?area=$area&content=$content"
            val tempFile = File.createTempFile("grib_data", ".grb", context.cacheDir)

            try {
                val response = networkModule.httpClient.newCall(
                    okhttp3.Request.Builder()
                        .url(url)
                        .header(HttpHeaders.UserAgent, "Kystklar-App/1.0")
                        .header(HttpHeaders.Accept, "*/*")
                        .build()
                ).execute()

                val data: InputStream = response.body?.byteStream()
                    ?: throw IOException("No response body")

                tempFile.outputStream().use { outputStream ->
                    data.copyTo(outputStream)
                }

                if (tempFile.length() < 1000) {
                    val errorContent = tempFile.readText()
                    Log.e(TAG, "Received small file, content: $errorContent")
                    throw IOException("Received invalid GRIB data (too small)")
                }

                val minCacheDurationMs = 60 * 60 * 1000 // 1 hour
                var calculatedExpirationTime = currentTime + minCacheDurationMs

                response.headers["Expires"]?.let { expiresHeader ->
                    try {
                        val format = SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss 'GMT'", Locale.US)
                        format.timeZone = TimeZone.getTimeZone("GMT")
                        val expiresDate = format.parse(expiresHeader)
                        expiresDate?.let {
                            calculatedExpirationTime =
                                maxOf(it.time, currentTime + minCacheDurationMs)
                            val expiresIn = (calculatedExpirationTime - currentTime) / 1000 / 60
                            Log.d(
                                TAG,
                                "GRIB data will expire in $expiresIn minutes (minimum 60 minutes)"
                            )
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "Error parsing Expires header", e)
                    }
                } ?: Log.d(TAG, "No Expires header found, using default 60 minute cache for GRIB")

                // Save to cache
                networkModule.getDiskCache()
                    .saveFileToCache(cacheKey, tempFile, calculatedExpirationTime)
                gribCache[cacheKey] = CacheData(tempFile, calculatedExpirationTime)

                NetcdfFiles.open(tempFile.absolutePath)
            } catch (e: Exception) {
                Log.e(TAG, "Error fetching GRIB data: ${e.message}")
                tempFile.delete()
                throw e
            }
        }
    }
}