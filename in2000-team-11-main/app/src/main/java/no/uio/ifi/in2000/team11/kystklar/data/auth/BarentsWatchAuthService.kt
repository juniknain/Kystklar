package no.uio.ifi.in2000.team11.kystklar.data.auth

import android.util.Log
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import no.uio.ifi.in2000.team11.kystklar.BuildConfig
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.logging.HttpLoggingInterceptor

class BarentsWatchAuthService {
    private val client = OkHttpClient.Builder()
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        })
        .build()

    private val gson = Gson()

    suspend fun getAccessToken(): String? {
        return try {
            val formBody = FormBody.Builder()
                .add("client_id", BuildConfig.BARENTSWATCH_CLIENT_ID)
                .add("client_secret", BuildConfig.BARENTSWATCH_CLIENT_SECRET)
                .add("grant_type", "client_credentials")
                .add("scope", "ais")
                .build()

            val request = Request.Builder()
                .url("https://id.barentswatch.no/connect/token")
                .post(formBody)
                .header("Content-Type", "application/x-www-form-urlencoded")
                .build()

            val response = withContext(Dispatchers.IO) {
                client.newCall(request).execute()
            }

            if (!response.isSuccessful) {
                Log.e(TAG, "Authentication failed: ${response.code} - ${response.body?.string()}")
                return null
            }

            val responseBody = response.body?.string()
            val tokenResponse = gson.fromJson(responseBody, TokenResponse::class.java)

            tokenResponse.accessToken
        } catch (e: Exception) {
            Log.e(TAG, "Error getting access token: ${e.message}", e)
            null
        }
    }

    companion object {
        private const val TAG = "BarentsWatchAuthService"
    }

    data class TokenResponse(
        @SerializedName("access_token") val accessToken: String,
        @SerializedName("expires_in") val expiresIn: Int,
        @SerializedName("token_type") val tokenType: String,
        @SerializedName("scope") val scope: String
    )
}