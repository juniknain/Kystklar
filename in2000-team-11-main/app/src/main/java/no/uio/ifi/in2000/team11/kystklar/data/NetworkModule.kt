package no.uio.ifi.in2000.team11.kystklar.data

import android.content.Context
import android.util.Log
import no.uio.ifi.in2000.team11.kystklar.data.cache.DiskCache
import okhttp3.Cache
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.File
import java.io.IOException
import java.util.concurrent.Semaphore

class NetworkModule private constructor(applicationContext: Context) {
    private val cache: Cache
    private val diskCache: DiskCache
    private val TAG = "API-fetching - Network"

    private val rateLimitingSemaphore = Semaphore(1)
    private var lastRequestTime: Long = 0
    private val minRequestInterval = 500

    init {
        val cacheSize = 10 * 1024 * 1024 // 10 MB
        val cacheDir = File(applicationContext.cacheDir, "http-cache")
        cache = Cache(cacheDir, cacheSize.toLong())
        diskCache = DiskCache(applicationContext)
    }

    private val loggingInterceptor = Interceptor { chain ->
        val request = chain.request()

        Log.d(TAG, "-> API REQUEST: ${request.method} ${request.url}")

        val startTime = System.currentTimeMillis()
        val response: Response

        try {
            response = chain.proceed(request)
            val endTime = System.currentTimeMillis()
            val duration = endTime - startTime

            val cacheStatus = if (response.networkResponse == null) "CACHED" else "NETWORK"
            Log.d(TAG, "<- API RESPONSE: ${response.code} ($cacheStatus) in ${duration}ms for ${request.url}")

            response
        } catch (e: IOException) {
            Log.e(TAG, "x API ERROR: ${e.message} for ${request.url}", e)
            throw e
        }
    }

    private val rateLimitingInterceptor = Interceptor { chain ->
        val request = chain.request()

        if (request.url.host.contains("api.met.no")) {
            rateLimitingSemaphore.acquire()
            try {
                val currentTime = System.currentTimeMillis()
                val timeElapsed = currentTime - lastRequestTime

                if (lastRequestTime > 0 && timeElapsed < minRequestInterval) {
                    val sleepTime = minRequestInterval - timeElapsed
                    Log.d(TAG, "Rate limiting: Wating ${sleepTime}ms befor next request")
                    Thread.sleep(sleepTime)
                }

                val response = chain.proceed(request)
                lastRequestTime = System.currentTimeMillis()
                response
            } finally {
                rateLimitingSemaphore.release()
            }
        } else {
            chain.proceed(request)
        }
    }

    private val okHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor { chain ->
                val originalRequest = chain.request()
                val requestWithUserAgent = originalRequest.newBuilder()
                    .header("User-Agent", "Kystklar-App/1.0")
                    .build()
                chain.proceed(requestWithUserAgent)
            }
            .addInterceptor(rateLimitingInterceptor)
            .addInterceptor(loggingInterceptor)
            .cache(cache)
            .build()
    }

    val retrofit by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.met.no/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val httpClient by lazy {
        okHttpClient
    }

    fun getDiskCache(): DiskCache = diskCache

    companion object {
        @Volatile
        private var INSTANCE: NetworkModule? = null

        fun getInstance(context: Context): NetworkModule {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: NetworkModule(context.applicationContext).also {
                    INSTANCE = it
                }
            }
        }
    }
}