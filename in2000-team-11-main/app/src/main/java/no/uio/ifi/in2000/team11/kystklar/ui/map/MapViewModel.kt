package no.uio.ifi.in2000.team11.kystklar.ui.map

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team11.kystklar.data.ais.AisPosition
import no.uio.ifi.in2000.team11.kystklar.data.ais.AisRepository
import no.uio.ifi.in2000.team11.kystklar.data.gribapi.GribLocationArea
import no.uio.ifi.in2000.team11.kystklar.data.gribapi.GribRepository
import no.uio.ifi.in2000.team11.kystklar.data.gribapi.GribWeatherType
import no.uio.ifi.in2000.team11.kystklar.data.gribdata.CurrentDataPoint
import no.uio.ifi.in2000.team11.kystklar.data.gribdata.PrecipitationDataPoint
import no.uio.ifi.in2000.team11.kystklar.data.gribdata.WaveDataPoint
import no.uio.ifi.in2000.team11.kystklar.data.gribdata.WindDataPoint
import no.uio.ifi.in2000.team11.kystklar.data.location.LocationRepository
import org.osmdroid.util.GeoPoint

class MapViewModel(application: Application) : AndroidViewModel(application) {
    val gribRepository by lazy { GribRepository.getInstance(
        getApplication<Application>().applicationContext
    ) }
    val locationRepository by lazy { LocationRepository.getInstance() }
    val aisRepository by lazy { AisRepository.getInstance() }

    // Search location
    val selectedLocation = locationRepository.selectedLocation

    private val _selectedLatitude = MutableStateFlow(selectedLocation.value.latitude)
    val selectedLatitude: StateFlow<Double> = _selectedLatitude

    private val _selectedLongitude = MutableStateFlow(selectedLocation.value.longitude)
    val selectedLongitude: StateFlow<Double> = _selectedLongitude

    // GPS location
    val userLocation = locationRepository.userLocation

    private val _userLatitude = MutableStateFlow(userLocation.value.latitude)
    val userLatitude: StateFlow<Double> = _userLatitude.asStateFlow()

    private val _userLongitude = MutableStateFlow(userLocation.value.longitude)
    val userLongitude: StateFlow<Double> = _userLongitude

    // Map location
    val mapLocation = locationRepository.mapLocation

    private val _mapLatitude = MutableStateFlow(mapLocation.value.latitude)
    val mapLatitude: StateFlow<Double> = _mapLatitude

    private val _mapLongitude = MutableStateFlow(mapLocation.value.longitude)
    val mapLongitude: StateFlow<Double> = _mapLongitude

    // GRIB data
    private val _waveData = MutableStateFlow<LiveData<List<WaveDataPoint>>>(MutableLiveData())
    val waveData: StateFlow<LiveData<List<WaveDataPoint>>> = _waveData.asStateFlow()

    private val _currentData = MutableStateFlow<LiveData<List<CurrentDataPoint>>>(MutableLiveData())
    val currentData: StateFlow<LiveData<List<CurrentDataPoint>>> = _currentData.asStateFlow()

    private val _windData = MutableStateFlow<LiveData<List<WindDataPoint>>>(MutableLiveData())
    val windData: StateFlow<LiveData<List<WindDataPoint>>> = _windData.asStateFlow()

    private val _precipitationData =
        MutableStateFlow<LiveData<List<PrecipitationDataPoint>>>(MutableLiveData())
    val precipitationData: StateFlow<LiveData<List<PrecipitationDataPoint>>> =
        _precipitationData.asStateFlow()

    // Bool for loading icon
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // Chosen layer
    private val _selectedLayer = MutableStateFlow(GribWeatherType.WAVES) // Default to waves
    val selectedLayer: StateFlow<GribWeatherType> = _selectedLayer.asStateFlow()

    // Camera position
    private val _cameraPosition = MutableStateFlow(GeoPoint(59.89, 10.73))
    val cameraPosition: StateFlow<GeoPoint> = _cameraPosition.asStateFlow()

    // Current zoom level
    private val _zoomLevel = MutableStateFlow(12.0)
    val zoomLevel: StateFlow<Double> = _zoomLevel.asStateFlow()

    // Set if the map shall update location on camera movement or not
    private var _updateLocationOnCameraMove = MutableStateFlow(true)

    // Map position following user location
    private val _isFollowingUser = MutableStateFlow(false)
    val isFollowingUser: StateFlow<Boolean> = _isFollowingUser.asStateFlow()

    // Direction of the user
    val userBearing = locationRepository.userBearing

    // Stop refresh while jumping to new location
    private val _isJumping = MutableStateFlow(false)
    val isJumping: StateFlow<Boolean> = _isJumping.asStateFlow()

    private val _area = MutableStateFlow<GribLocationArea>(GribLocationArea.OSLOFJORD)
    val area: StateFlow<GribLocationArea> = _area.asStateFlow()

    //AIS Boat positions
    private val _boatPositions = MutableStateFlow<List<AisPosition>>(emptyList())
    val boatPositions: StateFlow<List<AisPosition>> = _boatPositions.asStateFlow()

    private val _isLoadingBoats = MutableStateFlow(false)
    val isLoadingBoats: StateFlow<Boolean> = _isLoadingBoats.asStateFlow()

    init {
        viewModelScope.launch {
            aisRepository.aisPositions.collect { newPositions ->
                _boatPositions.value = newPositions
            }
        }
        startAisContinuousFetching()

        viewModelScope.launch {
            selectedLocation.collect { location ->
                _selectedLatitude.value = location.latitude
                _selectedLongitude.value = location.longitude
            }
        }

        viewModelScope.launch {
            userLocation.collect { location ->
                _userLatitude.value = location.latitude
                _userLongitude.value = location.longitude
            }
        }

        viewModelScope.launch {
            mapLocation.collect { location ->
                _mapLatitude.value = location.latitude
                _mapLongitude.value = location.longitude
            }
        }

        viewModelScope.launch {
            locationRepository.shouldJumpToLocation.collect { shouldJump ->
                if (shouldJump) {
                    val mapLat = locationRepository.mapLocation.value.latitude
                    val mapLong = locationRepository.mapLocation.value.longitude
                    jumpToSearchLocation(mapLat, mapLong)
                    locationRepository.resetJumpTrigger()
                }
            }
        }

        viewModelScope.launch {
            _area.value = locationRepository.fetchClosestGribArea(
                _mapLatitude.value,
                _mapLongitude.value
            )

            initializeData()

            // Add to MapViewModel init block
            viewModelScope.launch {
                locationRepository.shouldJumpToLocation.collect { shouldJump ->
                    if (shouldJump) {
                        val location = locationRepository.selectedLocation.value
                        jumpToSearchLocation(location.latitude, location.longitude)
                        locationRepository.resetJumpTrigger()
                    }
                }
            }
        }
    }

    private fun startAisContinuousFetching() {
        aisRepository.startContinuousFetching(this)
    }

    override fun onCleared() {
        super.onCleared()
        aisRepository.stopAisDataFetching()
    }

    // Update search bar from camera position
    fun updateCameraPosition(position: GeoPoint) {
        _cameraPosition.value = position
        if (_updateLocationOnCameraMove.value) {
            locationRepository.updateMapLocation(position.latitude, position.longitude)
        }
    }

    fun jumpToSearchLocation(latitude: Double, longitude: Double) {
        _isJumping.value = true
        _mapLatitude.value = latitude
        _mapLongitude.value = longitude
        _isFollowingUser.value = false
        _cameraPosition.value = GeoPoint(latitude, longitude)

        viewModelScope.launch {
            delay(2000)
            _isJumping.value = false
            setCameraUpdate(true)
            delay(500)
            refreshMapData()
        }
    }

    fun updateZoomLevel(zoom: Double) {
        _zoomLevel.value = zoom
    }

    fun selectLayer(layer: GribWeatherType) {
        if (_selectedLayer.value != layer) {
            _selectedLayer.value = layer
            if (layer != GribWeatherType.NULL) {
                refreshMapData()
            }
        }
    }

    fun setCameraUpdate(update: Boolean) {
        _updateLocationOnCameraMove.value = update
    }

    fun toggleUserFollowing() {
        _isFollowingUser.value = !_isFollowingUser.value
        if (_isFollowingUser.value) {
            locationRepository.startLocationUpdates()
        } else {
            setCameraUpdate(true)
            locationRepository.stopLocationUpdates()
        }
    }

    fun refreshMapData() {
        viewModelScope.launch {
            _isLoading.value = true
            if (_isJumping.value) {
                return@launch
            }
            try {
                _area.value = locationRepository.fetchClosestGribArea(
                    _mapLatitude.value,
                    _mapLongitude.value
                )
                gribRepository.fetchDataFor(_selectedLayer.value, _area.value)

                when (_selectedLayer.value) {
                    GribWeatherType.WAVES -> _waveData.value = gribRepository.waveData
                    GribWeatherType.CURRENT -> _currentData.value = gribRepository.currentData
                    GribWeatherType.WIND -> _windData.value = gribRepository.windData
                    GribWeatherType.PRECIPITATION -> _precipitationData.value =
                        gribRepository.precipitationData

                    GribWeatherType.NULL -> {}
                }
            } catch (e: Exception) {
                Log.e("MapViewModel", "Error refreshing map: ${e.message}")
            } finally {
                _isLoading.value = false
            }
        }
    }

    private fun initializeData() {
        viewModelScope.launch {
            _area.value = locationRepository.fetchClosestGribArea(
                _mapLatitude.value,
                _mapLongitude.value
            )

            launch { gribRepository.fetchDataFor(GribWeatherType.PRECIPITATION, _area.value) }
            launch { gribRepository.fetchDataFor(GribWeatherType.WIND, _area.value) }
            launch { gribRepository.fetchDataFor(GribWeatherType.WAVES, _area.value) }
            launch { gribRepository.fetchDataFor(GribWeatherType.CURRENT, _area.value) }

            _waveData.value = gribRepository.waveData
            _currentData.value = gribRepository.currentData
            _windData.value = gribRepository.windData
            _precipitationData.value = gribRepository.precipitationData
        }
    }
}