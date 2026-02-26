package no.uio.ifi.in2000.team11.kystklar.ui.forecast

import android.app.Application
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import no.uio.ifi.in2000.team11.kystklar.data.network.ConnectionState
import no.uio.ifi.in2000.team11.kystklar.data.network.ConnectivityObserver
import no.uio.ifi.in2000.team11.kystklar.data.locationforecast.LocationForecastRepository
import no.uio.ifi.in2000.team11.kystklar.ui.components.BottomAppBar
import no.uio.ifi.in2000.team11.kystklar.ui.components.NoInternetPopup
import no.uio.ifi.in2000.team11.kystklar.ui.metalerts.MetalertsInfoScreen
import no.uio.ifi.in2000.team11.kystklar.ui.metalerts.MetalertsViewModel
import no.uio.ifi.in2000.team11.kystklar.ui.theme.Cream
import no.uio.ifi.in2000.team11.kystklar.ui.theme.DarkGreen
import no.uio.ifi.in2000.team11.kystklar.ui.theme.ErrorRed
import no.uio.ifi.in2000.team11.kystklar.ui.theme.LightBlue
import no.uio.ifi.in2000.team11.kystklar.ui.topappbar.TopAppBar
import no.uio.ifi.in2000.team11.kystklar.ui.topappbar.TopAppBarViewModel

@Composable
fun ForecastScreen(
    metAlertsViewModel: MetalertsViewModel,
    forecastViewModel: ForecastViewModel = ForecastViewModel(
        LocationForecastRepository(LocalContext.current),
        LocalContext.current.applicationContext as Application
    ),
    topAppBarViewModel: TopAppBarViewModel,
    navController: NavController,
    connectivityObserver: ConnectivityObserver
) {
    val uiState by forecastViewModel.uiState.collectAsState()
    var showPopup by remember { mutableStateOf(false) }
    val connectionState by connectivityObserver.connectionState.collectAsState()
    var isNoInternetDialogVisible by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()

    LaunchedEffect(connectionState) {
        isNoInternetDialogVisible = (connectionState == ConnectionState.UNAVAILABLE)
    }

    if (isNoInternetDialogVisible) {
        NoInternetPopup()
    }

    LaunchedEffect(Unit) {
        forecastViewModel.refreshSettings()
        forecastViewModel.refreshData()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                metalertsViewModel = metAlertsViewModel,
                topAppBarViewModel = topAppBarViewModel,
                onShowPopupChange = { showPopup = it },
            )
        },
        bottomBar = {
            BottomAppBar(navController)
        },
    ) { innerPadding ->
        MetalertsInfoScreen(
            isVisible = showPopup,
            onDismissRequest = { showPopup = false },
            viewModel = metAlertsViewModel
        )

        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(Cream)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .horizontalScroll(scrollState)
            ) {
                if (uiState.isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.White.copy(alpha = 0.3f)),
                        contentAlignment = Alignment.Center
                    ) {
                        androidx.compose.material3.CircularProgressIndicator()
                    }
                }

                ForecastOverview(
                    temperature = uiState.airTemperature,
                    waterTemperature = uiState.waterTemperature,
                    conditionsMet = uiState.conditionsMet
                )

                // Separator
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .padding(vertical = 14.dp)
                        .width(300.dp)
                        .height(3.dp)
                        .background(color = LightBlue)
                ) { }

                ForecastInformation(
                    windSpeed = uiState.closestWind?.windSpeed?.toDouble(),
                    windGust = uiState.windGust,
                    waveHeight = uiState.closestWave?.waveHeight?.toDouble(),
                    precipitation = uiState.precipitation,
                    currentSpeed = uiState.closestCurrent?.currentSpeed?.toDouble()
                )

                val (conditionText, conditionColor) = when {
                    uiState.conditionsMet >= 4 -> Pair("Gode forhold!", DarkGreen)
                    uiState.conditionsMet >= 2 -> Pair(
                        "Vis varsomhet!",
                        Color(0xFFFFA500)
                    )

                    else -> Pair("Dårlige forhold!", ErrorRed)
                }
                Text(
                    text = conditionText,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 50.dp),
                    style = TextStyle(
                        fontSize = 48.sp,
                        fontWeight = FontWeight(300),
                        fontStyle = FontStyle.Italic,
                        color = conditionColor,
                    )
                )
            }
        }
    }
}