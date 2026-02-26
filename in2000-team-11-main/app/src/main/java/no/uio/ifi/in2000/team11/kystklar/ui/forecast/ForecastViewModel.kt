package no.uio.ifi.in2000.team11.kystklar.ui.forecast

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.asFlow
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team11.kystklar.data.gribapi.GribRepository
import no.uio.ifi.in2000.team11.kystklar.data.gribapi.GribWeatherType
import no.uio.ifi.in2000.team11.kystklar.data.location.LocationRepository
import no.uio.ifi.in2000.team11.kystklar.data.oceanforecast.OceanForecastRepository
import no.uio.ifi.in2000.team11.kystklar.data.setting.SettingRepository
import no.uio.ifi.in2000.team11.kystklar.data.locationforecast.LocationForecastRepository
import no.uio.ifi.in2000.team11.kystklar.data.locationforecast.LocationForecastResponse
import no.uio.ifi.in2000.team11.kystklar.data.oceanforecast.OceanForecastResponse
import no.uio.ifi.in2000.team11.kystklar.ui.map.calculateDistance

class ForecastViewModel(
    private val weatherRepository: LocationForecastRepository,
    application: Application
) : AndroidViewModel(application) {

    // Repositories
    private val locationRepository = LocationRepository.getInstance(application)
    private val oceanForecastRepository = OceanForecastRepository(
        getApplication<Application>().applicationContext
    )
    private val settingRepository = SettingRepository.getInstance(application)
    private val gribRepository = GribRepository(
        getApplication<Application>().applicationContext
    )

    private val _uiState = MutableStateFlow(ForecastUiState())
    val uiState: StateFlow<ForecastUiState> = _uiState.asStateFlow()

    private val _nextHourWeather = MutableStateFlow<NextHourWeather?>(null)
    private val _precipitation = MutableStateFlow<Double?>(null)
    private val _windGust = MutableStateFlow<Double?>(null)
    private val _waterTemperature = MutableStateFlow<Double?>(null)

    private val _isWindOk = MutableStateFlow(false)
    private val _isWaveOk = MutableStateFlow(false)
    private val _isCurrentOk = MutableStateFlow(false)
    private val _isPrecipitationOk = MutableStateFlow(false)

    private data class WeatherUpdate(
        val weather: NextHourWeather?,
        val precipitation: Double?,
        val windGust: Double?,
        val waterTemp: Double?
    )

    init {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            // Init settings
            settingRepository.initializeSettingValues()

            val gribArea = locationRepository.fetchClosestGribArea(
                locationRepository.selectedLocation.value.latitude,
                locationRepository.selectedLocation.value.longitude
            )
            _uiState.value = _uiState.value.copy(area = gribArea)

            // Init GRIB data
            launch { gribRepository.fetchDataFor(GribWeatherType.WIND, gribArea) }
            launch { gribRepository.fetchDataFor(GribWeatherType.WAVES, gribArea) }
            launch { gribRepository.fetchDataFor(GribWeatherType.CURRENT, gribArea) }

            // Init weather and ocean forecast data
            locationRepository.selectedLocation.collect { location ->
                val lat = location.latitude
                val lon = location.longitude

                launch { updateWeatherData(lat, lon) }
                launch { updateWaterTemperature(lat, lon) }

                updateClosestPoints(lat, lon)
            }
        }

        // Get weather data and water temp
        viewModelScope.launch {
            combine<NextHourWeather?, Double?, Double?, Double?, WeatherUpdate>(
                _nextHourWeather,
                _precipitation,
                _windGust,
                _waterTemperature
            ) { weather, precipitation, windGust, waterTemp ->
                _uiState.value = _uiState.value.copy(
                    airTemperature = weather?.airTemperature,
                    precipitation = precipitation,
                    windGust = windGust,
                    waterTemperature = waterTemp,
                    isLoading = false
                )
                updatePrecipitationCondition()
                WeatherUpdate(weather, precipitation, windGust, waterTemp)
            }.collect()
        }

        // Get GRIB data
        viewModelScope.launch {
            combine(
                gribRepository.windData.asFlow(),
                gribRepository.waveData.asFlow(),
                gribRepository.currentData.asFlow()
            ) { wind, wave, current ->
                updateClosestPoints(
                    locationRepository.selectedLocation.value.latitude,
                    locationRepository.selectedLocation.value.longitude
                )
            }.collect()
        }

        // Collect setting values
        viewModelScope.launch {
            settingRepository.minWind.collect { updateWindCondition() }
            settingRepository.maxWind.collect { updateWindCondition() }
            settingRepository.minWave.collect { updateWaveCondition() }
            settingRepository.maxWave.collect { updateWaveCondition() }
            settingRepository.minCurrent.collect { updateCurrentCondition() }
            settingRepository.maxCurrent.collect { updateCurrentCondition() }
            settingRepository.minPrecipitation.collect { updatePrecipitationCondition() }
            settingRepository.maxPrecipitation.collect { updatePrecipitationCondition() }
        }
    }

    fun updateWeatherData(lat: Double, lon: Double) {
        viewModelScope.launch {
            try {
                _uiState.value = _uiState.value.copy(isLoading = true)
                val forecastData = weatherRepository.getForecast(lat, lon)
                forecastData?.let {
                    processWeatherData(it)
                }
            } catch (e: Exception) {
                Log.e("ForecastViewModel", "Error updating weather data: ${e.message}")
            } finally {
                _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }

    private fun processWeatherData(forecast: LocationForecastResponse) {
        val nextHour = extractNextHourWeather(forecast)
        _nextHourWeather.value = nextHour

        val precipitation = extractPrecipitation(forecast)
        _precipitation.value = precipitation

        val windGust = extractWindGust(forecast)
        _windGust.value = windGust
    }

    private fun extractNextHourWeather(forecast: LocationForecastResponse): NextHourWeather? {
        return forecast.properties.timeseries.firstOrNull()?.data?.instant?.details?.let {
            NextHourWeather(
                airTemperature = it.air_temperature
            )
        }
    }

    private fun extractPrecipitation(forecast: LocationForecastResponse): Double? {
        return forecast.properties.timeseries.firstOrNull()?.data?.next_1_hours?.details?.precipitation_amount
    }

    private fun extractWindGust(forecast: LocationForecastResponse): Double? {
        return forecast.properties.timeseries.firstOrNull()?.data?.instant?.details?.wind_speed_of_gust
    }

    private fun extractWaterTemperature(oceanData: OceanForecastResponse): Double? {
        return oceanData.properties.timeseries.firstOrNull()?.data?.instant?.details?.sea_water_temperature
    }

    private fun updateWaterTemperature(lat: Double, lon: Double) {
        viewModelScope.launch {
            try {
                val oceanData = oceanForecastRepository.getForecast(lat, lon)
                oceanData?.let {
                    val waterTemp = extractWaterTemperature(it)
                    _waterTemperature.value = waterTemp
                }
            } catch (e: Exception) {
                Log.e("ForecastViewModel", "Error fetching water temperature: ${e.message}")
            }
        }
    }

    // Get the closest GRIB data to show on screen
    private fun updateClosestPoints(lat: Double, lon: Double) {
        viewModelScope.launch {
            try {
                _uiState.value = _uiState.value.copy(isLoading = true)

                val closestWave = gribRepository.waveData.value?.filter {
                    !it.latitude.isNaN() && !it.longitude.isNaN() && !it.waveHeight.isNaN()
                }?.minByOrNull {
                    calculateDistance(
                        it.latitude.toDouble(), it.longitude.toDouble(), lat, lon
                    )
                }

                val closestWind = gribRepository.windData.value?.filter {
                    !it.latitude.isNaN() && !it.longitude.isNaN() && !it.windSpeed.isNaN()
                }?.minByOrNull {
                    calculateDistance(
                        it.latitude.toDouble(), it.longitude.toDouble(), lat, lon
                    )
                }

                val closestCurrent = gribRepository.currentData.value?.filter {
                    !it.latitude.isNaN() && !it.longitude.isNaN() && !it.currentSpeed.isNaN()
                }?.minByOrNull {
                    calculateDistance(
                        it.latitude.toDouble(), it.longitude.toDouble(), lat, lon
                    )
                }

                _uiState.value = _uiState.value.copy(
                    closestWave = closestWave,
                    closestWind = closestWind,
                    closestCurrent = closestCurrent,
                    isLoading = false
                )

                updateWindCondition()
                updateWaveCondition()
                updateCurrentCondition()
                updateConditionsMet()
            } catch (e: Exception) {
                Log.e("ForecastViewModel", "Error updating closest points: ${e.message}", e)
                _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }

    private fun updateWindCondition() {
        val windSpeed = _uiState.value.closestWind?.windSpeed
        val minWind = settingRepository.minWind.value
        val maxWind = settingRepository.maxWind.value

        _isWindOk.value =
            windSpeed != null && minWind != null && maxWind != null &&
                    windSpeed >= minWind && windSpeed <= maxWind

        updateConditionsMet()
    }

    private fun updateWaveCondition() {
        val waveHeight = _uiState.value.closestWave?.waveHeight
        val minWave = settingRepository.minWave.value
        val maxWave = settingRepository.maxWave.value

        _isWaveOk.value =
            waveHeight != null && minWave != null && maxWave != null &&
                    waveHeight >= minWave && waveHeight <= maxWave

        updateConditionsMet()
    }

    private fun updateCurrentCondition() {
        val currentSpeed = _uiState.value.closestCurrent?.currentSpeed
        val minCurrent = settingRepository.minCurrent.value
        val maxCurrent = settingRepository.maxCurrent.value

        _isCurrentOk.value =
            currentSpeed != null && minCurrent != null && maxCurrent != null &&
                    currentSpeed >= minCurrent && currentSpeed <= maxCurrent
        updateConditionsMet()
    }

    private fun updatePrecipitationCondition() {
        val precipitation = _uiState.value.precipitation
        val minPrecipitation = settingRepository.minPrecipitation.value
        val maxPrecipitation = settingRepository.maxPrecipitation.value

        _isPrecipitationOk.value =
            precipitation != null && minPrecipitation != null && maxPrecipitation != null &&
                    precipitation >= minPrecipitation && precipitation <= maxPrecipitation
        updateConditionsMet()
    }

    suspend fun refreshSettings() {
        settingRepository.initializeSettingValues()
    }

    fun refreshData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            updateClosestPoints(
                locationRepository.selectedLocation.value.latitude,
                locationRepository.selectedLocation.value.longitude
            )
            updateWeatherData(
                locationRepository.selectedLocation.value.latitude,
                locationRepository.selectedLocation.value.longitude
            )
        }
    }

    private fun updateConditionsMet() {
        val count = listOf(
            _isWindOk.value, _isWaveOk.value, _isCurrentOk.value, _isPrecipitationOk.value
        ).count { it }

        _uiState.value = _uiState.value.copy(conditionsMet = count)
    }
}

data class NextHourWeather(
    val airTemperature: Double? = null,
)