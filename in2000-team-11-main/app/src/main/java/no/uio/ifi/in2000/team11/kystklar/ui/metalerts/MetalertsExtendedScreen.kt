package no.uio.ifi.in2000.team11.kystklar.ui.metalerts

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import coil.decode.SvgDecoder
import coil.request.ImageRequest
import no.uio.ifi.in2000.team11.kystklar.R
import no.uio.ifi.in2000.team11.kystklar.ui.theme.DarkBlue
import no.uio.ifi.in2000.team11.kystklar.ui.theme.DarkGreen
import no.uio.ifi.in2000.team11.kystklar.ui.theme.LightBlue
import no.uio.ifi.in2000.team11.kystklar.ui.theme.LightGreen

@Composable
fun MetalertsExtendedScreen(
    viewModel: MetalertsViewModel,
    onBackClick: () -> Unit
) {
    val metalertsUIState by viewModel.metalertsUIState.collectAsState()
    val allAlerts by viewModel.allAlerts.collectAsState()
    val currentIndex by viewModel.currentAlertIndex.collectAsState()

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .border(
                width = 1.dp,
                color = DarkBlue,
                shape = RoundedCornerShape(20.dp)
            ),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .border(
                    width = 1.dp,
                    color = Color.Transparent,
                )
                .background(
                    color = LightBlue,
                )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp, 16.dp)
                    .align(Alignment.TopCenter)
            ) {
                Button(
                    modifier = Modifier
                        .align(Alignment.CenterStart),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent,
                        contentColor = Color.Black
                    ),
                    onClick = onBackClick,
                ) {
                    Icon(
                        Icons.Outlined.Close,
                        contentDescription = "Back",
                        modifier = Modifier.size(32.dp)
                    )
                }

                if (allAlerts.size > 1) {
                    Row(
                        modifier = Modifier.align(Alignment.CenterEnd),
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = { viewModel.previousAlert() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.Transparent,
                                contentColor = DarkBlue
                            )
                        ) {
                            Icon(
                                Icons.AutoMirrored.Outlined.ArrowBack,
                                contentDescription = "Previous alert",
                                modifier = Modifier.size(32.dp)
                            )
                        }
                        Text(
                            text = "${currentIndex + 1}/${allAlerts.size}",
                            color = DarkBlue,
                            style = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        )

                        Button(
                            onClick = { viewModel.nextAlert() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.Transparent,
                                contentColor = DarkBlue
                            )
                        ) {
                            Icon(
                                Icons.AutoMirrored.Outlined.ArrowForward,
                                contentDescription = "Next alert",
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                }
            }
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp, 32.dp, 12.dp, 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .background(Color.Transparent)
                )

                Text(
                    text = metalertsUIState.area,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkBlue
                )

                DynamicSvgIconWithCoil(metalertsUIState.event, metalertsUIState.riskMatrixColor)

                Text(
                    text = metalertsUIState.title,
                    textAlign = TextAlign.Center,
                    fontSize = 18.sp,
                    color = DarkBlue
                )

                Spacer(modifier = Modifier.height(8.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(450.dp)
                        .background(Color.Transparent)
                        .border(
                            width = 1.dp,
                            color = DarkGreen,
                            shape = RoundedCornerShape(20.dp)
                        )
                        .background(
                            color = LightGreen,
                            shape = RoundedCornerShape(20.dp)
                        )
                ) {
                    val scrollState = rememberScrollState()
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                            .verticalScroll(scrollState),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        DetailItem("Beskrivelse", metalertsUIState.description)
                        DetailItem("Faregrad", metalertsUIState.severity)
                        DetailItem("Type hendelse", metalertsUIState.eventAwarenessName)
                        DetailItem("Instruksjoner", metalertsUIState.instruction)
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailItem(label: String, value: String) {
    if (value.isNotEmpty()) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = label,
                fontWeight = FontWeight.Bold,
                color = DarkGreen
            )

            Text(
                text = value,
                color = DarkBlue
            )

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
fun DynamicSvgIconWithCoil(event: String, riskMatrixColor: String) {
    val context = LocalContext.current

    val eventNameMap = mapOf(
        "thunder" to "lightning",
        "blowingsnow" to "snow",
        "gale" to "wind",
        "difficult driving conditions" to "drivingconditions",
        "icing" to "generic",
        "uvradiaton" to "generic",
        "storm" to "wind",
        "pollen" to "generic",
        "airpollution" to "generic"
    )

    val standardizedEvent = eventNameMap[event.lowercase()] ?: event.lowercase()

    val resourceName = "icon_warning_${standardizedEvent}_${riskMatrixColor.lowercase()}"

    val resourceId = when (resourceName) {
        "icon_warning_lightning_red" -> R.raw.icon_warning_lightning_red
        "icon_warning_lightning_orange" -> R.raw.icon_warning_lightning_orange
        "icon_warning_lightning_yellow" -> R.raw.icon_warning_lightning_yellow
        "icon_warning_snow_red" -> R.raw.icon_warning_snow_red
        "icon_warning_snow_orange" -> R.raw.icon_warning_snow_orange
        "icon_warning_snow_yellow" -> R.raw.icon_warning_snow_yellow
        "icon_warning_wind_red" -> R.raw.icon_warning_wind_red
        "icon_warning_wind_orange" -> R.raw.icon_warning_wind_orange
        "icon_warning_wind_yellow" -> R.raw.icon_warning_wind_yellow
        "icon_warning_drivingconditions_red" -> R.raw.icon_warning_drivingconditions_red
        "icon_warning_drivingconditions_orange" -> R.raw.icon_warning_drivingconditions_orange
        "icon_warning_drivingconditions_yellow" -> R.raw.icon_warning_drivingconditions_yellow
        "icon_warning_generic_red" -> R.raw.icon_warning_generic_red
        "icon_warning_generic_orange" -> R.raw.icon_warning_generic_orange
        "icon_warning_generic_yellow" -> R.raw.icon_warning_generic_yellow
        "icon_warning_avalanches_orange" -> R.raw.icon_warning_avalanches_orange
        "icon_warning_avalanches_red" -> R.raw.icon_warning_avalanches_red
        "icon_warning_avalanches_yellow" -> R.raw.icon_warning_avalanches_yellow
        "icon_warning_extreme" -> R.raw.icon_warning_extreme
        "icon_warning_flood_orange" -> R.raw.icon_warning_flood_orange
        "icon_warning_flood_red" -> R.raw.icon_warning_flood_red
        "icon_warning_flood_yellow" -> R.raw.icon_warning_flood_yellow
        "icon_warning_forestfire_orange" -> R.raw.icon_warning_forestfire_orange
        "icon_warning_forestfire_red" -> R.raw.icon_warning_forestfire_red
        "icon_warning_forestfire_yellow" -> R.raw.icon_warning_forestfire_yellow
        "icon_warning_ice_orange" -> R.raw.icon_warning_ice_orange
        "icon_warning_ice_red" -> R.raw.icon_warning_ice_red
        "icon_warning_ice_yellow" -> R.raw.icon_warning_ice_yellow
        "icon_warning_landslide_orange" -> R.raw.icon_warning_landslide_orange
        "icon_warning_landslide_red" -> R.raw.icon_warning_landslide_red
        "icon_warning_landslide_yellow" -> R.raw.icon_warning_landslide_yellow
        "icon_warning_polarlow_orange" -> R.raw.icon_warning_polarlow_orange
        "icon_warning_polarlow_red" -> R.raw.icon_warning_polarlow_red
        "icon_warning_polarlow_yellow" -> R.raw.icon_warning_polarlow_yellow
        "icon_warning_rain_orange" -> R.raw.icon_warning_rain_orange
        "icon_warning_rain_red" -> R.raw.icon_warning_rain_red
        "icon_warning_rain_yellow" -> R.raw.icon_warning_rain_yellow
        "icon_warning_rainflood_orange" -> R.raw.icon_warning_rainflood_orange
        "icon_warning_rainflood_red" -> R.raw.icon_warning_rainflood_red
        "icon_warning_rainflood_yellow" -> R.raw.icon_warning_rainflood_yellow
        "icon_warning_stormsurge_orange" -> R.raw.icon_warning_stormsurge_orange
        "icon_warning_stormsurge_red" -> R.raw.icon_warning_stormsurge_red
        "icon_warning_stormsurge_yellow" -> R.raw.icon_warning_stormsurge_yellow
        else -> 0 // No resource found
    }

    if (resourceId != 0) {
        val painter = rememberAsyncImagePainter(
            model = ImageRequest.Builder(context)
                .data(resourceId)
                .decoderFactory(SvgDecoder.Factory())
                .build()
        )

        Icon(
            painter = painter,
            contentDescription = null,
            modifier = Modifier
                .padding(start = 10.dp, end = 15.dp, bottom = 3.dp)
                .width(90.dp)
                .height(90.dp),
            tint = Color.Unspecified
        )
    } else {
        Text(text = "Svg icon not found", color = Color.Red)
    }
}

