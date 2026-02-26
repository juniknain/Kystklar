package no.uio.ifi.in2000.team11.kystklar.data.cache

import android.content.Context
import android.util.Log
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.File
import java.io.IOException

class DiskCache(private val context: Context) {
    val cacheDir = File(context.cacheDir, "api_cache")
    private val gson = Gson()
    private val TAG = "API-fetching - DiskCache"

    init {
        if (!cacheDir.exists()) {
            cacheDir.mkdirs()
        }
    }

    fun <T> saveToCache(key: String, data: T, expirationTime: Long) {
        try {
            val cacheFile =  File(cacheDir, key)
            val cacheEntry = CacheEntry(data, expirationTime)
            cacheFile.writeText(gson.toJson(cacheEntry))
            Log.d(TAG, "Saved to disk cache: $key (expires at $expirationTime")
        } catch (e: IOException) {
            Log.e(TAG, "Error saving to disk cache", e)
        }
    }

    internal inline fun <reified T> getFromCacheWithExpiration(key: String): Pair<T?, Long>? {
        val cacheFile = File(cacheDir, key)
        if (!cacheFile.exists()) {
            return null
        }

        try {
            val json = cacheFile.readText()
            val typeToken = object : TypeToken<CacheEntry<T>>() {}.type
            val cacheEntry = gson.fromJson<CacheEntry<T>>(json, typeToken)

            val currentTime = System.currentTimeMillis()
            if (currentTime > cacheEntry.expirationTime) {
                Log.d(TAG, "Cache expired for $key")
                cacheFile.delete()
                return null
            }

            val remainingMinutes = (cacheEntry.expirationTime - currentTime) / (60 * 1000)
            Log.d(TAG, "Using disk cache for $key (expires in $remainingMinutes minutes)")

            return Pair(cacheEntry.data, cacheEntry.expirationTime)
        } catch (e: Exception) {
            Log.e(TAG, "Error reading from disk cache", e)
            cacheFile.delete()
            return null
        }
    }

    fun clearCache() {
        cacheDir.listFiles()?.forEach { it.delete() }
        Log.d(TAG, "Cache cleared")
    }

    data class CacheEntry<T>(
        val data: T,
        val expirationTime: Long
    )

    fun saveFileToCache(key: String, file: File, expirationTime: Long) {
        try {
            val cacheFile = File(cacheDir, getCacheFileName(key))
            file.copyTo(cacheFile, overwrite = true)

            val metadataFile = File(cacheDir, getMetadataFileName(key))
            metadataFile.writeText(expirationTime.toString())

            Log.d(TAG, "Saved file to disk cache: $key (expires at $expirationTime)")
        } catch (e: IOException) {
            Log.e(TAG, "Error saving file to disk cache", e)
        }
    }

    fun getFileWithExpiration(key: String): Pair<File, Long>? {
        val cacheFile = File(cacheDir, getCacheFileName(key))
        val metadataFile = File(cacheDir, getMetadataFileName(key))

        if (!cacheFile.exists() || !metadataFile.exists()) {
            return null
        }

        try {
            val expirationTime = metadataFile.readText().toLong()
            val currentTime = System.currentTimeMillis()

            if (currentTime > expirationTime) {
                Log.d(TAG, "Cache file expired for $key")
                cacheFile.delete()
                metadataFile.delete()
                return null
            }

            val remainingMinutes = (expirationTime - currentTime) / (60 * 1000)
            Log.d(TAG, "Using disk cached file for $key (expires in $remainingMinutes minutes)")

            return Pair(cacheFile, expirationTime)
        } catch (e: Exception) {
            Log.e(TAG, "Error reading file metadata from disk cache", e)
            cacheFile.delete()
            metadataFile.delete()
            return null
        }
    }

    private fun getCacheFileName(key: String): String = "${key}_data"
    private fun getMetadataFileName(key: String): String = "${key}_meta"
}