package no.uio.ifi.in2000.team11.kystklar.ui.weather

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import no.uio.ifi.in2000.team11.kystklar.data.gribapi.GribWeatherType
import no.uio.ifi.in2000.team11.kystklar.data.network.ConnectionState
import no.uio.ifi.in2000.team11.kystklar.data.network.ConnectivityObserver
import no.uio.ifi.in2000.team11.kystklar.ui.components.BottomAppBar
import no.uio.ifi.in2000.team11.kystklar.ui.components.NoInternetPopup
import no.uio.ifi.in2000.team11.kystklar.ui.map.MapScreen
import no.uio.ifi.in2000.team11.kystklar.ui.map.MapViewModel
import no.uio.ifi.in2000.team11.kystklar.ui.metalerts.MetalertsInfoScreen
import no.uio.ifi.in2000.team11.kystklar.ui.metalerts.MetalertsViewModel
import no.uio.ifi.in2000.team11.kystklar.ui.theme.Cream
import no.uio.ifi.in2000.team11.kystklar.ui.topappbar.TopAppBar
import no.uio.ifi.in2000.team11.kystklar.ui.topappbar.TopAppBarViewModel

@Composable
fun WeatherScreen(
    metAlertsViewModel: MetalertsViewModel,
    mapViewModel: MapViewModel,
    topAppBarViewModel: TopAppBarViewModel,
    navController: NavController,
    connectivityObserver: ConnectivityObserver
) {
    val connectionState by connectivityObserver.connectionState.collectAsState()
    var showPopup by remember { mutableStateOf(false) }
    var isNoInternetDialogVisible by remember { mutableStateOf(false) }

    LaunchedEffect(connectionState) {
        isNoInternetDialogVisible = (connectionState == ConnectionState.UNAVAILABLE)
    }

    if (isNoInternetDialogVisible) {
        NoInternetPopup()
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
            viewModel = metAlertsViewModel,
            onDismissRequest = { showPopup = false }
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(Cream)
        ) {
            MapScreen(
                showLayerSelector = true,
                initialLayer = GribWeatherType.WAVES,
                mapViewModel = mapViewModel,
                metalertsViewModel = metAlertsViewModel,
                showBoats = false
            )
        }
    }
}