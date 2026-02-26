package no.uio.ifi.in2000.team11.kystklar.ui.metalerts

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team11.kystklar.data.location.LocationRepository
import no.uio.ifi.in2000.team11.kystklar.data.metalerts.MetalertsResponse
import no.uio.ifi.in2000.team11.kystklar.data.metalerts.MetalertsRepository
import no.uio.ifi.in2000.team11.kystklar.ui.map.isPointInPolygon

class MetalertsViewModel(application: Application) : AndroidViewModel(application) {
    // Use repository without direct service creation
    private val repository = MetalertsRepository(application.applicationContext)
    private val locationRepository = LocationRepository.getInstance(application)

    // Location
    private val _selectedLatitude = MutableStateFlow<Double>(59.901345)
    private val _selectedLongitude = MutableStateFlow<Double>(10.750864)

    // Ui state
    private val _uiState = MutableStateFlow(MetalertsUiState())
    val metalertsUIState = _uiState.asStateFlow()

    // Tracking of multiple alerts
    private val _allAlerts = MutableStateFlow<List<MetalertsUiState>>(emptyList())
    val allAlerts = _allAlerts.asStateFlow()

    // Map alerts
    private val _mapAlerts = MutableStateFlow<List<MetalertsResponse.Feature>>(emptyList())
    val mapAlerts: StateFlow<List<MetalertsResponse.Feature>> = _mapAlerts.asStateFlow()

    // Track current alert index
    private val _currentAlertIndex = MutableStateFlow(0)
    val currentAlertIndex = _currentAlertIndex.asStateFlow()

    init {
        viewModelScope.launch {
            val location = locationRepository.userLocation.value
            _selectedLatitude.value = location.latitude
            _selectedLongitude.value = location.longitude

            try {
                fetchAlerts()
                createMapPolygon()
            } catch (e: Exception) {
                Log.e("MetalertsViewModel", "Error fetching alerts: ${e.message}")
            }
        }
    }

    // Navigation functions
    fun nextAlert() {
        if (_allAlerts.value.isNotEmpty()) {
            val newIndex = (_currentAlertIndex.value + 1) % _allAlerts.value.size
            _currentAlertIndex.value = newIndex
            _uiState.value = _allAlerts.value[newIndex]
        }
    }

    fun previousAlert() {
        if (_allAlerts.value.isNotEmpty()) {
            val newIndex =
                (_currentAlertIndex.value - 1 + _allAlerts.value.size) % _allAlerts.value.size
            _currentAlertIndex.value = newIndex
            _uiState.value = _allAlerts.value[newIndex]
        }
    }

    // To update alerts from view
    fun updateLocation() {
        viewModelScope.launch {
            val location = locationRepository.selectedLocation.value
            _selectedLatitude.value = location.latitude
            _selectedLongitude.value = location.longitude
            fetchAlerts()
        }
    }

    fun fetchAlerts() {
        viewModelScope.launch {
            val lat = _selectedLatitude.value
            val lon = _selectedLongitude.value
            val userPoint = Pair(lon, lat)
            val metalerts = repository.getCurrentAlerts()
            val matchingAlerts = mutableListOf<MetalertsUiState>()

            metalerts?.features?.forEach { feature ->
                try {
                    if (feature.geometry.type == "Polygon") {
                        val coordinates = feature.geometry.coordinates

                        // Get the first ring of the polygon (outer boundary)
                        @Suppress("UNCHECKED_CAST")
                        val polygon = coordinates[0] as List<List<Double>>

                        if (isPointInPolygon(userPoint, polygon)) {
                            matchingAlerts.add(createUiState(feature))
                        }
                    } else if (feature.geometry.type == "MultiPolygon") {
                        val coordinates = feature.geometry.coordinates

                        // Cast to appropriate structure
                        @Suppress("UNCHECKED_CAST")
                        val multiPolygon = coordinates as List<List<List<List<Double>>>>

                        for (polygon in multiPolygon) {
                            val outerRing = polygon[0]

                            if (isPointInPolygon(userPoint, outerRing)) {
                                matchingAlerts.add(createUiState(feature))
                                break
                            }
                        }
                    }
                } catch (e: Exception) {
                    Log.e("MetalertsViewModel", "Error processing feature: ${e.message}")
                }
            }

            _allAlerts.value = matchingAlerts
            _currentAlertIndex.value = 0

            if (matchingAlerts.isEmpty()) {
                _uiState.value = MetalertsUiState()
            } else {
                _uiState.value = matchingAlerts[0]
            }
        }
    }

    fun createMapPolygon() {
        viewModelScope.launch {
            val metalert = repository.getCurrentAlerts()
            val alertsToShow = mutableListOf<MetalertsResponse.Feature>()

            try {
                metalert?.features?.forEach { feature ->
                    alertsToShow.add(feature)
                }
            } catch (e: Exception) {
                Log.e("MetalertsViewModel", "Error creating map polygon: ${e.message}")
            }
            _mapAlerts.value = alertsToShow
        }
    }

    private fun createUiState(feature: MetalertsResponse.Feature): MetalertsUiState {
        try {
            val props = feature.properties

            return MetalertsUiState(
                id = props.id,
                title = props.title,
                description = props.description,
                severity = props.severity,
                area = props.area,
                eventAwarenessName = props.eventAwarenessName,
                instruction = props.instruction,
                riskMatrixColor = props.riskMatrixColor,
                event = props.event
            )
        } catch (e: Exception) {
            Log.e("MetalertsViewModel", "Error accessing properties: ${e.message}")
            return MetalertsUiState()
        }
    }
}