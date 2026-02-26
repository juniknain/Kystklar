package no.uio.ifi.in2000.team11.kystklar.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import no.uio.ifi.in2000.team11.kystklar.ui.setting.SettingViewModel
import no.uio.ifi.in2000.team11.kystklar.ui.theme.Cream
import no.uio.ifi.in2000.team11.kystklar.ui.theme.DarkBlue

@Composable
fun SettingSliders(viewModel: SettingViewModel) {

    val settingUIState by viewModel.settingUIState.collectAsState()

    Column(
        Modifier
            .background(Cream)
    )
    {
        Text(
            text = "Sett dine preferanser for været",
            modifier = Modifier
                .padding(16.dp)
                .width(300.dp)
                .height(24.dp),
            style = TextStyle(
                fontSize = 20.sp,
                fontWeight = FontWeight(600),
                color = DarkBlue,
            )
        )
        Row(Modifier.padding(2.dp)) {

            Column {
                SettingIcon(name = "ic_wind", title = "Vind", modifier = Modifier)
                SliderRow(
                    unit = "(m /s)",
                    label = "",
                    min = settingUIState.sValues.windMin,
                    range = viewModel.finalWindMax,
                    max = settingUIState.sValues.windMax,
                    onMinChange = { value ->
                        viewModel.windMin.floatValue = value
                        viewModel.updateSettingData("windMin", value)
                    },
                    onMaxChange = { value ->
                        viewModel.windMax.floatValue = value
                        viewModel.updateSettingData("windMax", value)
                    }
                )
                SettingIcon(name = "ic_cloud_rain", title = "Nedbør", modifier = Modifier)
                SliderRow(
                    unit = "(mm)",
                    label = "",
                    min = settingUIState.sValues.precipitationMin,
                    range = viewModel.finalPrecipitationMax,
                    max = settingUIState.sValues.precipitationMax,
                    onMinChange = { value ->
                        viewModel.precipitationMin.floatValue = value
                        viewModel.updateSettingData("precipitationMin", value)
                    },
                    onMaxChange = { value ->
                        viewModel.precipitationMax.floatValue = value
                        viewModel.updateSettingData("precipitationMax", value)
                    }
                )
                SettingIcon(name = "ic_waves", title = "Bølgehøyde", modifier = Modifier)
                SliderRow(
                    unit = "(m)",
                    label = "",
                    min = settingUIState.sValues.waveHeightMin,
                    range = viewModel.finalWaveHeightMax,
                    max = settingUIState.sValues.waveHeightMax,
                    onMinChange = { value ->
                        viewModel.waveHeightMin.floatValue = value
                        viewModel.updateSettingData("waveHeightMin", value)
                    },
                    onMaxChange = { value ->
                        viewModel.waveHeightMax.floatValue = value
                        viewModel.updateSettingData("waveHeightMax", value)
                    }
                )
                SettingIcon(name = "ic_chevrons_right", title = "Havstrøm", modifier = Modifier)
                SliderRow(
                    unit = "(m/s)",
                    label = "",
                    min = settingUIState.sValues.oceanCurrentMin,
                    range = viewModel.finalOceanCurrentMax,
                    max = settingUIState.sValues.oceanCurrentMax,
                    onMinChange = { value ->
                        viewModel.oceanCurrentMin.floatValue = value
                        viewModel.updateSettingData("oceanCurrentMin", value)
                    },
                    onMaxChange = { value ->
                        viewModel.oceanCurrentMax.floatValue = value
                        viewModel.updateSettingData("oceanCurrentMax", value)
                    }
                )
            }
        }
    }
}