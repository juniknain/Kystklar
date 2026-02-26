package no.uio.ifi.in2000.team11.kystklar.ui.setting

import android.app.Application
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableFloatStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team11.kystklar.data.setting.SettingRepository
import no.uio.ifi.in2000.team11.kystklar.data.setting.SettingValues

class SettingViewModel(application: Application) : AndroidViewModel(application) {
    private val settingRepository = SettingRepository.getInstance(application)
    private val _settingUIState = MutableStateFlow<SettingUIState>(SettingUIState())

    val settingUIState = _settingUIState

    init {
        viewModelScope.launch {
            settingRepository.initializeSettingValues()
            launch {
                settingRepository.minWind.collect { value ->
                    value?.let { windMin.floatValue = it }
                    updateSettingUIState()
                }
            }

            launch {
                settingRepository.maxWind.collect { value ->
                    value?.let { windMax.floatValue = it }
                    updateSettingUIState()
                }
            }

            launch {
                settingRepository.minWave.collect { value ->
                    value?.let { waveHeightMin.floatValue = it }
                    updateSettingUIState()
                }
            }

            launch {
                settingRepository.maxWave.collect { value ->
                    value?.let { waveHeightMax.floatValue = it }
                    updateSettingUIState()
                }
            }

            launch {
                settingRepository.minCurrent.collect { value ->
                    value?.let { oceanCurrentMin.floatValue = it }
                    updateSettingUIState()
                }
            }

            launch {
                settingRepository.maxCurrent.collect { value ->
                    value?.let { oceanCurrentMax.floatValue = it }
                    updateSettingUIState()
                }
            }

            launch {
                settingRepository.minPrecipitation.collect { value ->
                    value?.let { precipitationMin.floatValue = it }
                    updateSettingUIState()
                }
            }

            launch {
                settingRepository.maxPrecipitation.collect { value ->
                    value?.let { precipitationMax.floatValue = it }
                    updateSettingUIState()
                }
            }
        }
    }

    //Final maxes for reference- not changing
    val finalWindMax = (20f)
    val finalPrecipitationMax = (20f)
    val finalWaveHeightMax = (5f)
    val finalOceanCurrentMax = (20f)

    //Variables for the sliders
    var windMin = mutableFloatStateOf(0f)
    var windMax = mutableFloatStateOf(20f)
    var precipitationMin = mutableFloatStateOf(0f)
    var precipitationMax = mutableFloatStateOf(20f)
    var waveHeightMin = mutableFloatStateOf(0f)
    var waveHeightMax = mutableFloatStateOf(5f)
    var oceanCurrentMin = mutableFloatStateOf(0f)
    var oceanCurrentMax = mutableFloatStateOf(20f)

    // Ensure min is not greater than max and vice versa
    private fun validateMinMax(minValue: MutableState<Float>, maxValue: MutableState<Float>) {
        if (minValue.value > maxValue.value) {
            minValue.value = maxValue.value
        }

        if (maxValue.value < minValue.value) {
            maxValue.value = minValue.value
        }
    }

    fun updateSettingUIState() {
        // Ensure min is not greater than max and vice versa
        validateMinMax(windMin, windMax)
        validateMinMax(precipitationMin, precipitationMax)
        validateMinMax(waveHeightMin, waveHeightMax)
        validateMinMax(oceanCurrentMin, oceanCurrentMax)

        _settingUIState.value = SettingUIState(
            sValues = SettingValues(
                windMin = windMin,
                windMax = windMax,
                precipitationMin = precipitationMin,
                precipitationMax = precipitationMax,
                waveHeightMin = waveHeightMin,
                waveHeightMax = waveHeightMax,
                oceanCurrentMin = oceanCurrentMin,
                oceanCurrentMax = oceanCurrentMax
            )
        )
    }

    fun updateSettingData(changedValue: String, newValue: Float) {
        when (changedValue) {
            "windMin" -> windMin.floatValue = newValue
            "windMax" -> windMax.floatValue = newValue
            "precipitationMin" -> precipitationMin.floatValue = newValue
            "precipitationMax" -> precipitationMax.floatValue = newValue
            "waveHeightMin" -> waveHeightMin.floatValue = newValue
            "waveHeightMax" -> waveHeightMax.floatValue = newValue
            "oceanCurrentMin" -> oceanCurrentMin.floatValue = newValue
            "oceanCurrentMax" -> oceanCurrentMax.floatValue = newValue
        }
        viewModelScope.launch {
            settingRepository.saveValuesToDataStore(changedValue, newValue)
        }
        updateSettingUIState()
    }
}
