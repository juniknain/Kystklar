package no.uio.ifi.in2000.team11.kystklar.data.setting

import androidx.compose.runtime.MutableFloatState

data class SettingValues(
    val windMin: MutableFloatState,
    val windMax: MutableFloatState,
    val precipitationMin: MutableFloatState,
    val precipitationMax: MutableFloatState,
    val waveHeightMin: MutableFloatState,
    val waveHeightMax: MutableFloatState,
    val oceanCurrentMin: MutableFloatState,
    val oceanCurrentMax: MutableFloatState
)