package no.uio.ifi.in2000.team11.kystklar.data.location

import android.Manifest
import android.annotation.SuppressLint
import android.app.Application
import android.content.pm.PackageManager
import android.location.Location
import android.os.Looper
import android.util.Log
import androidx.activity.result.ActivityResultLauncher
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import no.uio.ifi.in2000.team11.kystklar.data.gribapi.GribLocationArea
import no.uio.ifi.in2000.team11.kystklar.ui.map.calculateBearing
import no.uio.ifi.in2000.team11.kystklar.ui.map.calculateDistance

class LocationRepository private constructor(private val application: Application) {
    private val fusedLocationClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(application)

    private val locationRequest =
        com.google.android.gms.location.LocationRequest.Builder(5000) // 5 seconds
            .setPriority(Priority.PRIORITY_HIGH_ACCURACY)
            .setMinUpdateDistanceMeters(5f) // 5 meters
            .build()

    private val locationCallback = object : com.google.android.gms.location.LocationCallback() {
        override fun onLocationResult(result: com.google.android.gms.location.LocationResult) {
            result.lastLocation?.let { location ->
                _userLocation.value = location
                if (!_initializedWithUserLocation.value) {
                    _selectedLocation.value = location
                    _initializedWithUserLocation.value = true
                }

                // Calculate bearing if we have previous coordinates
                previousLatitude?.let { prevLat ->
                    previousLongitude?.let { prevLon ->
                        val bearing = calculateBearing(
                            prevLat,
                            prevLon,
                            location.latitude,
                            location.longitude
                        )
                        // Only update bearing if movement is significant
                        if (calculateDistance(
                                prevLat,
                                prevLon,
                                location.latitude,
                                location.longitude
                            ) > 0.0001
                        ) {
                            _userBearing.value = bearing
                        }
                    }
                }

                // Save current position for next update
                previousLatitude = location.latitude
                previousLongitude = location.longitude
            }
        }
    }

    private val repositoryScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    // Check if user location is initialized
    private val _initializedWithUserLocation = MutableStateFlow(false)

    // Default location (Oslo, Sørenga)
    private val defaultLocation = Location("dummyProvider").apply {
        latitude = 59.901345
        longitude = 10.750864
    }

    // User location based on GPS
    private val _userLocation = MutableStateFlow(defaultLocation)
    val userLocation: StateFlow<Location> = _userLocation.asStateFlow()

    private var previousLatitude: Double? = 59.901345
    private var previousLongitude: Double? = 10.750864
    private val _userBearing = MutableStateFlow(0f)
    val userBearing = _userBearing.asStateFlow()

    // Map location for GRIB files
    private val _mapLocation = MutableStateFlow(defaultLocation)
    val mapLocation: StateFlow<Location> = _mapLocation.asStateFlow()

    // Location from search
    private val _selectedLocation = MutableStateFlow(defaultLocation)
    val selectedLocation: StateFlow<Location> = _selectedLocation.asStateFlow()

    // For changing map position on search
    private val _shouldJumpToLocation = MutableStateFlow(false)
    val shouldJumpToLocation: StateFlow<Boolean> = _shouldJumpToLocation.asStateFlow()

    private var permissionLauncher: ActivityResultLauncher<String>? = null
    private var permissionCallback: ((Boolean) -> Unit)? = null

    // Singleton usage
    companion object {
        @Volatile
        private var INSTANCE: LocationRepository? = null

        fun getInstance(application: Application = Application()): LocationRepository {
            return INSTANCE ?: synchronized(this) {
                val instance = LocationRepository(application)
                INSTANCE = instance
                instance
            }
        }
    }

    fun updateSearchLocation(latitude: Double, longitude: Double) {
        _shouldJumpToLocation.value = false

        val newLocation = Location("searchProvider")
        newLocation.latitude = latitude
        newLocation.longitude = longitude
        _selectedLocation.value = newLocation

        updateMapLocation(latitude, longitude)

        _shouldJumpToLocation.value = true
    }

    fun resetJumpTrigger() {
        _shouldJumpToLocation.value = false
    }

    fun updateMapLocation(latitude: Double, longitude: Double) {
        val newLocation = Location("mapProvider")
        newLocation.latitude = latitude
        newLocation.longitude = longitude
        _mapLocation.value = newLocation
    }

    fun fetchClosestGribArea(lat: Double, lon: Double): GribLocationArea {
        return GribLocationArea.entries.toTypedArray().minByOrNull { area ->
            val distances = mutableListOf<Double>()

            area.point.forEach {
                distances.add(calculateDistance(lat, lon, it.latitude, it.longitude))
            }

            distances.minOrNull() ?: Double.MAX_VALUE
        } ?: GribLocationArea.OSLOFJORD
    }

    fun registerPermissionLauncher(launcher: ActivityResultLauncher<String>? = null) {
        if (launcher != null) {
            permissionLauncher = launcher
        }
    }

    fun requestLocationPermission(callback: ((Boolean) -> Unit)? = null) {
        val context = application.applicationContext
        if (callback != null) {
            permissionCallback = callback
        }

        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED
        ) {
            permissionLauncher?.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        } else {
            permissionCallback?.invoke(true)
            getUserLocation()
        }
    }

    fun handlePermissionResult(isGranted: Boolean = false) {
        permissionCallback?.invoke(isGranted)
        if (isGranted) {
            getUserLocation()
        } else {
            Log.w("LocationViewModel", "Location permission denied")
        }
    }

    @SuppressLint("MissingPermission")
    fun getUserLocation() {
        repositoryScope.launch {
            try {
                val location = fusedLocationClient.getCurrentLocation(
                    Priority.PRIORITY_HIGH_ACCURACY,
                    null
                ).await()

                if (location != null) {
                    _userLocation.value = location

                    if (!_initializedWithUserLocation.value ||
                        _selectedLocation.value.provider == "dummyProvider"
                    ) {
                        _selectedLocation.value = location
                        _initializedWithUserLocation.value = true
                    }
                    startLocationUpdates()
                } else {
                    Log.w("LocationRepository", "No location available, using default.")
                }
            } catch (e: Exception) {
                Log.e("LocationRepository", "Failed to get location: ${e.message}")
            }
        }
    }

    fun startLocationUpdates() {
        if (ContextCompat.checkSelfPermission(
                application,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            fusedLocationClient.requestLocationUpdates(
                locationRequest,
                locationCallback,
                Looper.getMainLooper()
            )
        }
    }

    fun stopLocationUpdates() {
        fusedLocationClient.removeLocationUpdates(locationCallback)
    }
}