package no.uio.ifi.in2000.team11.kystklar.data.setting

import android.app.Application
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first

class SettingRepository private constructor(application: Application) {
    private val settingDataStore = application.applicationContext.settingsDataStore

    private val _minWind = MutableStateFlow<Float?>(null)
    private val _maxWind = MutableStateFlow<Float?>(null)
    private val _minWave = MutableStateFlow<Float?>(null)
    private val _maxWave = MutableStateFlow<Float?>(null)
    private val _minPrecipitation = MutableStateFlow<Float?>(null)
    private val _maxPrecipitation = MutableStateFlow<Float?>(null)
    private val _minCurrent = MutableStateFlow<Float?>(null)
    private val _maxCurrent = MutableStateFlow<Float?>(null)

    val minWind: StateFlow<Float?> = _minWind.asStateFlow()
    val maxWind: StateFlow<Float?> = _maxWind.asStateFlow()
    val minWave: StateFlow<Float?> = _minWave.asStateFlow()
    val maxWave: StateFlow<Float?> = _maxWave.asStateFlow()
    val minPrecipitation: StateFlow<Float?> = _minPrecipitation.asStateFlow()
    val maxPrecipitation: StateFlow<Float?> = _maxPrecipitation.asStateFlow()
    val minCurrent: StateFlow<Float?> = _minCurrent.asStateFlow()
    val maxCurrent: StateFlow<Float?> = _maxCurrent.asStateFlow()

    suspend fun initializeSettingValues() {
        val settings = settingDataStore.data.first()
        _minWind.value = settings.windMin
        _maxWind.value = settings.windMax
        _minWave.value = settings.waveHeightMin
        _maxWave.value = settings.waveHeightMax
        _minPrecipitation.value = settings.precipitationMin
        _maxPrecipitation.value = settings.precipitationMax
        _minCurrent.value = settings.oceanCurrentMin
        _maxCurrent.value = settings.oceanCurrentMax
    }

    suspend fun saveValuesToDataStore(changedValue: String, newValue: Float) {
        settingDataStore.updateData { settings ->
            val builder = settings.toBuilder()
            when (changedValue) {
                "windMin" -> {
                    builder.setWindMin(newValue)
                    _minWind.value = newValue
                }

                "windMax" -> {
                    builder.setWindMax(newValue)
                    _maxWind.value = newValue
                }

                "precipitationMin" -> {
                    builder.setPrecipitationMin(newValue)
                    _minPrecipitation.value = newValue
                }

                "precipitationMax" -> {
                    builder.setPrecipitationMax(newValue)
                    _maxPrecipitation.value = newValue
                }

                "waveHeightMin" -> {
                    builder.setWaveHeightMin(newValue)
                    _minWave.value = newValue
                }

                "waveHeightMax" -> {
                    builder.setWaveHeightMax(newValue)
                    _maxWave.value = newValue
                }

                "oceanCurrentMin" -> {
                    builder.setOceanCurrentMin(newValue)
                    _minCurrent.value = newValue
                }

                "oceanCurrentMax" -> {
                    builder.setOceanCurrentMax(newValue)
                    _maxCurrent.value = newValue
                }
            }
            builder.build()
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: SettingRepository? = null

        fun getInstance(application: Application): SettingRepository {
            return INSTANCE ?: synchronized(this) {
                val instance = SettingRepository(application)
                INSTANCE = instance
                instance
            }
        }
    }
}
