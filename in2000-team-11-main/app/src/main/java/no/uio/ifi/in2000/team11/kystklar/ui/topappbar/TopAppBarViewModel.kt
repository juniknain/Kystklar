package no.uio.ifi.in2000.team11.kystklar.ui.topappbar

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team11.kystklar.data.location.LocationRepository
import no.uio.ifi.in2000.team11.kystklar.data.searchapi.SearchRepository

class TopAppBarViewModel(application: Application) : AndroidViewModel(application) {
    private val locationRepository = LocationRepository.Companion.getInstance(application)
    private val searchRepository = SearchRepository()

    // Location
    val userLocation = locationRepository.userLocation
    val selectedLocation = locationRepository.selectedLocation

    private val _selectedLatitude = MutableStateFlow<Double>(59.901345)
    val selectedLatitude: StateFlow<Double> = _selectedLatitude

    private val _selectedLongitude = MutableStateFlow<Double>(10.750864)
    val selectedLongitude: StateFlow<Double> = _selectedLongitude

    // Text to display
    private val _currentLocation = MutableStateFlow("Laster...")
    val currentLocation: StateFlow<String> = _currentLocation

    // Boolean for search and dropdown
    private val _showSearchBar = MutableStateFlow(false)
    val showSearchBar: StateFlow<Boolean> = _showSearchBar

    private val _showSuggestions = MutableStateFlow(false)
    val showSuggestions: StateFlow<Boolean> = _showSuggestions

    // Search text, what the user writes
    private val _searchText = MutableStateFlow("")
    val searchText: StateFlow<String> = _searchText

    private val _isSearching = MutableStateFlow(false)

    // List of suggestions
    private val _suggestions = MutableStateFlow<List<String>>(emptyList())
    val suggestions: StateFlow<List<String>> = _suggestions

    // If search don't find anything
    private val _searchError = MutableStateFlow<String?>(null)

    init {
        viewModelScope.launch {
            selectedLocation.collect { location ->
                _selectedLatitude.value = location.latitude
                _selectedLongitude.value = location.longitude

                updateLocationName(location.latitude, location.longitude)
            }
        }

        viewModelScope.launch {
            userLocation.collect { location ->
                if (selectedLocation.value.provider == "dummyProvider") {
                    _selectedLatitude.value = location.latitude
                    _selectedLongitude.value = location.longitude

                    updateLocationName(location.latitude, location.longitude)
                }
            }
        }
    }

    private suspend fun updateLocationName(latitude: Double, longitude: Double) {
        try {
            val placeName = searchRepository.findNearestPlace(latitude, longitude)
            _currentLocation.value = placeName
        } catch (e: Exception) {
            Log.e("TopAppBarViewModel", "Error updating location name: ${e.message}")
            _currentLocation.value = "Ukjent lokasjon"
        }
    }

    fun updatePosition() {
        _selectedLatitude.value = selectedLocation.value.latitude
        _selectedLongitude.value = selectedLocation.value.longitude
    }

    // Checks if the input is long enough to search
    fun updateSearchText(newText: String) {
        _searchText.value = newText
        _searchError.value = null

        if (newText.length >= 2) {
            searchPlaces(newText)
        } else {
            _suggestions.value = emptyList()
            _showSuggestions.value = false
        }
    }

    // Finds and adds to suggestion list
    private fun searchPlaces(query: String) {
        viewModelScope.launch {
            _isSearching.value = true
            try {
                val results = searchRepository.searchPlaces(query)
                _suggestions.value = results
                _showSuggestions.value = results.isNotEmpty()
                if (results.isEmpty()) {
                    _searchError.value = "No places matching: '$query'"
                }
            } catch (e: Exception) {
                _searchError.value = "Search failed: ${e.message}"
            } finally {
                _isSearching.value = false
            }
        }
    }

    fun toggleSearchBar() {
        _showSearchBar.value = !_showSearchBar.value
    }

    // Finds the coordinates to a place name
    fun selectLocation(placeName: String) {
        viewModelScope.launch {
            val coordinates = searchRepository.getLocation(placeName)
            coordinates?.let { (longitude, latitude) ->
                _currentLocation.value = placeName
                locationRepository.updateSearchLocation(latitude, longitude)
                updatePosition()
            }
            _searchText.value = ""
            _showSearchBar.value = false
            _showSuggestions.value = false
        }
    }
}