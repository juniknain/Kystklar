package no.uio.ifi.in2000.team11.kystklar.ui.metalerts

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import no.uio.ifi.in2000.team11.kystklar.ui.theme.Cream
import no.uio.ifi.in2000.team11.kystklar.ui.theme.DarkBlue
import no.uio.ifi.in2000.team11.kystklar.ui.theme.LightBlue

@Composable
fun MetalertsInfoScreen(
    viewModel: MetalertsViewModel,
    isVisible: Boolean,
    onDismissRequest: () -> Unit
) {
    var showDetailScreen by remember { mutableStateOf(false) }
    val metalertsUIState by viewModel.metalertsUIState.collectAsState()

    if (isVisible) {
        Popup(
            alignment = Alignment.TopCenter,
            onDismissRequest = { onDismissRequest() }
        ) {
            if (showDetailScreen) {
                MetalertsExtendedScreen(
                    viewModel = viewModel,
                    onBackClick = { showDetailScreen = false }
                )
            } else {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .width(350.dp)
                        .height(550.dp)
                        .padding(16.dp)
                        .border(
                            width = 1.dp,
                            color = DarkBlue,
                            shape = RoundedCornerShape(20.dp)
                        )
                        .background(
                            color = LightBlue,
                            shape = RoundedCornerShape(20.dp)
                        )
                        .padding(16.dp)
                ) {
                    Button(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(0.dp, 12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Transparent,
                            contentColor = Color.Black
                        ),
                        onClick = { onDismissRequest() },
                    ) {
                        Icon(
                            Icons.Outlined.Close,
                            contentDescription = "Close",
                            modifier = Modifier.size(32.dp)
                        )
                    }

                    val scrollState = rememberScrollState()
                    Box(
                        modifier = Modifier
                            .padding(top = 48.dp)
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            .fillMaxSize()
                            .verticalScroll(scrollState)
                    ) {
                        MetalertsInfoCard(
                            title = metalertsUIState.title,
                            description = metalertsUIState.description,
                            severity = metalertsUIState.severity,
                            area = metalertsUIState.area,
                            riskMatrixColor = metalertsUIState.riskMatrixColor,
                            event = metalertsUIState.event,
                            onMoreDetailsClick = {
                                showDetailScreen = true
                            },
                            viewModel = viewModel
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MetalertsInfoCard(
    viewModel: MetalertsViewModel,
    title: String,
    description: String,
    severity: String,
    area: String,
    riskMatrixColor: String = "",
    event: String = "",
    onMoreDetailsClick: () -> Unit = {},
) {
    val titleToDisplay = if (title.contains(",")) title.substringAfterLast(",") else title
    val allAlerts by viewModel.allAlerts.collectAsState()
    val currentIndex by viewModel.currentAlertIndex.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally

    ) {
        if (title != "") {
            DynamicSvgIconWithCoil(
                event,
                riskMatrixColor,
            )
            Text(
                text = area,
                color = DarkBlue,
                modifier = Modifier
                    .padding(5.dp),
                style = TextStyle(
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            )

            Text(
                text = description,
                color = DarkBlue,
                modifier = Modifier
                    .padding(5.dp)
            )
            Text(
                text = severity,
                color = DarkBlue,
                modifier = Modifier
                    .padding(5.dp),
                style = TextStyle(
                    fontWeight = FontWeight.Bold
                )
            )
            Text(
                textAlign = TextAlign.Center,
                text = titleToDisplay,
                color = DarkBlue,
                modifier = Modifier
                    .padding(5.dp)
            )

            if (allAlerts.size > 1) {
                Text(
                    text = "Varsel ${currentIndex + 1}/${allAlerts.size}",
                    color = DarkBlue,
                    modifier = Modifier.padding(vertical = 5.dp),
                    style = TextStyle(fontSize = 14.sp)
                )
            }

            Button(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DarkBlue
                ),
                onClick = {
                    onMoreDetailsClick()
                },
            ) {
                Text(
                    text = "Les mer",
                    color = Cream
                )
            }
        } else {
            Text(
                text = "Ingen farevarsler for ditt område",
            )
        }
    }
}