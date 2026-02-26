package no.uio.ifi.in2000.team11.kystklar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import no.uio.ifi.in2000.team11.kystklar.data.location.LocationRepository
import no.uio.ifi.in2000.team11.kystklar.data.network.ConnectivityObserver
import no.uio.ifi.in2000.team11.kystklar.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {

    private lateinit var locationRepository: LocationRepository
    private lateinit var connectivityObserver: ConnectivityObserver

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        locationRepository = LocationRepository.getInstance(application)
        locationRepository.registerPermissionLauncher(
            registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
                locationRepository.handlePermissionResult(isGranted)
            }
        )
        locationRepository.requestLocationPermission()
        connectivityObserver = ConnectivityObserver(application)
        setContent {
            MyApplicationTheme {
                Navigation(connectivityObserver = connectivityObserver)
            }
        }
    }
}



