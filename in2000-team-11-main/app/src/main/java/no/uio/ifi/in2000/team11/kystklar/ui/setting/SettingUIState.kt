package no.uio.ifi.in2000.team11.kystklar.ui.setting

import androidx.compose.runtime.mutableFloatStateOf
import no.uio.ifi.in2000.team11.kystklar.data.setting.SettingValues

data class SettingUIState(
    val sValues: SettingValues = SettingValues(
        windMin = mutableFloatStateOf(0F),
        windMax = mutableFloatStateOf(20F),
        precipitationMin = mutableFloatStateOf(0F),
        precipitationMax = mutableFloatStateOf(20F),
        waveHeightMin = mutableFloatStateOf(0F),
        waveHeightMax = mutableFloatStateOf(5F),
        oceanCurrentMin = mutableFloatStateOf(0F),
        oceanCurrentMax = mutableFloatStateOf(20F)
    )
)
