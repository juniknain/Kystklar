package no.uio.ifi.in2000.team11.kystklar.ui.boat

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.lifecycle.viewmodel.compose.viewModel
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
fun BoatScreen(
    metAlertsViewModel: MetalertsViewModel,
    boatViewModel: BoatViewModel = viewModel(),
    topAppBarViewModel: TopAppBarViewModel,
    mapViewModel: MapViewModel,
    navController: NavController,
    connectivityObserver: ConnectivityObserver
) {
    var showPopup by remember { mutableStateOf(false) }
    val connectionState by connectivityObserver.connectionState.collectAsState()

    var isNoInternetDialogVisible by remember { mutableStateOf(false) }
    LaunchedEffect(connectionState) {
        isNoInternetDialogVisible = (connectionState == ConnectionState.UNAVAILABLE)
    }

    if (isNoInternetDialogVisible) {
        NoInternetPopup()
    }
    LaunchedEffect(Unit) {
        boatViewModel.refreshAisData()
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
            Box(modifier = Modifier.fillMaxSize()) {
                MapScreen(
                    showLayerSelector = false,
                    initialLayer = GribWeatherType.NULL,
                    mapViewModel = mapViewModel,
                    metalertsViewModel = metAlertsViewModel,
                    showBoats = true
                )
            }
        }
    }
}