package no.uio.ifi.in2000.team11.kystklar.data.ais

import android.util.Log
import com.google.gson.Gson
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.logging.HttpLoggingInterceptor

class AisDataService {
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val client = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .build()

    private val gson = Gson()

    private val _aisData = MutableStateFlow<List<AisData>>(emptyList())

    private val _aisPositions = MutableStateFlow<List<AisPosition>>(emptyList())
    val aisPositions: StateFlow<List<AisPosition>> = _aisPositions.asStateFlow()

    private val _isLoading = MutableStateFlow(false)

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private var fetchingJob: Job? = null

    fun startContinuousFetching(authToken: String, fetchInterval: Long = 60000L) { // 1 minute
        fetchingJob?.cancel()
        fetchingJob = CoroutineScope(Dispatchers.IO).launch {
            while (isActive) {
                fetchLatestAisData(authToken)
                delay(fetchInterval)
            }
        }
    }

    fun stopContinuousFetching() {
        fetchingJob?.cancel()
        fetchingJob = null
    }

    suspend fun fetchLatestAisData(authToken: String) {
        _isLoading.value = true
        _error.value = null

        try {
            val url = "https://live.ais.barentswatch.no/v1/latest/combined"

            val request = Request.Builder()
                .url(url)
                .header("Authorization", "Bearer $authToken")
                .build()

            val response = withContext(Dispatchers.IO) {
                client.newCall(request).execute()
            }

            if (!response.isSuccessful) {
                val errorBody = response.body?.string() ?: "No error body"
                Log.e(TAG, "API request failed: ${response.code} - $errorBody")
                _error.value = "API error: ${response.code}"
                return
            }

            val responseBody = response.body?.string()

            val aisPositions = gson.fromJson(responseBody, Array<AisPosition>::class.java)
            _aisPositions.value =
                aisPositions.filter { it.latitude != null && it.longitude != null }
                    .map { position ->
                        AisPosition(
                            mmsi = position.mmsi,
                            name = position.name,
                            latitude = position.latitude,
                            longitude = position.longitude,
                            courseOverGround = position.courseOverGround,
                            speedOverGround = position.speedOverGround,
                            trueHeading = position.trueHeading,
                            rateOfTurn = position.rateOfTurn,
                            shipType = position.shipType,
                            msgtime = position.msgtime
                        )
                    }.toList()

            val validAisData = aisPositions
                .filter { it.latitude != null && it.longitude != null }
                .map { position ->
                    AisData(
                        type = "AIS",
                        messageType = null,
                        mmsi = position.mmsi,
                        msgtime = position.msgtime,
                        dimensionA = null,
                        dimensionB = null,
                        dimensionC = null,
                        dimensionD = null,
                        typeOfAidsToNavigation = null,
                        latitude = position.latitude,
                        longitude = position.longitude,
                        name = position.name,
                        typeOfElectronicFixingDevice = null
                    )
                }.toList()

            _aisData.value = validAisData

        } catch (e: Exception) {
            Log.e(TAG, "Error fetching AIS data: ${e.message}", e)
            _error.value = e.message ?: "Unknown error occurred"
            _aisData.value = emptyList()
        } finally {
            _isLoading.value = false
        }
    }

    companion object {
        private const val TAG = "AisDataService"
    }
}

data class AisPosition(
    val mmsi: Int?,
    val name: String?,
    val latitude: Double?,
    val longitude: Double?,
    val courseOverGround: Double?,
    val speedOverGround: Double?,
    val trueHeading: Int?,
    val rateOfTurn: Int?,
    val shipType: Int?,
    val msgtime: String?
)