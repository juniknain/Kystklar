package no.uio.ifi.in2000.team11.kystklar.data.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class ConnectionState {
    AVAILABLE, UNAVAILABLE
}

class ConnectivityObserver(private val context: Context) {

    private val _connectionState = MutableStateFlow(getCurrentState())
    val connectionState: StateFlow<ConnectionState> = _connectionState.asStateFlow()

    private val connectivityManager: ConnectivityManager by lazy {
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    }

    init {
        CoroutineScope(Dispatchers.IO).launch{
            val callback = object : ConnectivityManager.NetworkCallback() {

                override fun onAvailable(network: android.net.Network) {
                    _connectionState.value = ConnectionState.AVAILABLE
                }

                override fun onLost(network: android.net.Network) {
                    _connectionState.value = ConnectionState.UNAVAILABLE
                }
            }
            try {
                connectivityManager.registerDefaultNetworkCallback(callback)
                _connectionState.value = getCurrentStateInternal()

            } catch (e: Exception) {
                Log.e("ConnectivityObserver", "Error registering network callback: ${e.message}")
                _connectionState.value = ConnectionState.UNAVAILABLE
            }
        }
    }

    private fun getCurrentStateInternal(): ConnectionState {
        val network = connectivityManager.activeNetwork ?: return ConnectionState.UNAVAILABLE
        val capabilities = connectivityManager.getNetworkCapabilities(network)
        return if (capabilities != null &&
            (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                    capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
                    capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET))
        ) {
            ConnectionState.AVAILABLE
        } else {
            ConnectionState.UNAVAILABLE
        }
    }

    private fun getCurrentState(): ConnectionState {
        return try {
            getCurrentStateInternal()
        } catch (e: NullPointerException) {
            Log.e("ConnectivityObserver", "Error getting current state: ${e.message}")
            ConnectionState.UNAVAILABLE
        }
    }
}