package no.uio.ifi.in2000.team11.kystklar.data.ais

import android.content.ContentValues.TAG
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team11.kystklar.data.auth.BarentsWatchAuthService

class AisRepository(
    private val authService: BarentsWatchAuthService = BarentsWatchAuthService(),
    private val dataService: AisDataService = AisDataService()
) {
    val aisPositions: StateFlow<List<AisPosition>> = dataService.aisPositions
    val error: StateFlow<String?> = dataService.error

    private val _refreshState = MutableStateFlow(false)

    private var continuousFetchingJob: Job? = null

    fun startContinuousFetching(viewModelScope: ViewModel, fetchInterval: Long = 60000L) {
        continuousFetchingJob?.cancel()
        continuousFetchingJob = viewModelScope.viewModelScope.launch {
            try {
                val token = authService.getAccessToken()
                if (token != null) {
                    dataService.startContinuousFetching(token, fetchInterval)
                } else {
                    Log.e(
                        TAG,
                        "Failed to get authentication token to start continuous AIS fetching"
                    )
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error getting token for continuous AIS fetching: ${e.message}", e)
            }
        }
    }

    fun stopAisDataFetching() {
        dataService.stopContinuousFetching()
        continuousFetchingJob?.cancel()
    }

    suspend fun refreshAisData() {
        _refreshState.value = true

        try {
            val token = authService.getAccessToken()
            if (token != null) {
                dataService.startContinuousFetching(token)
            } else {
                Log.e(TAG, "Failed to get authentication token")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error refreshing AIS data", e)
        } finally {
            _refreshState.value = false
        }
    }

    // Singleton usage
    companion object {
        @Volatile
        private var INSTANCE: AisRepository? = null

        fun getInstance(): AisRepository {
            return INSTANCE ?: synchronized(this) {
                val instance = AisRepository()
                INSTANCE = instance
                instance
            }
        }
    }
}