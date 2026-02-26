package no.uio.ifi.in2000.team11.kystklar.ui.setting

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import no.uio.ifi.in2000.team11.kystklar.data.network.ConnectionState
import no.uio.ifi.in2000.team11.kystklar.data.network.ConnectivityObserver
import no.uio.ifi.in2000.team11.kystklar.ui.components.BottomAppBar
import no.uio.ifi.in2000.team11.kystklar.ui.components.NoInternetPopup
import no.uio.ifi.in2000.team11.kystklar.ui.components.SettingAppBar
import no.uio.ifi.in2000.team11.kystklar.ui.components.SettingSliders
import no.uio.ifi.in2000.team11.kystklar.ui.theme.Cream

@Composable
fun SettingScreen(
    viewModel: SettingViewModel = viewModel(),
    navController: NavController,
    connectivityObserver: ConnectivityObserver
) {
    val connectionState by connectivityObserver.connectionState.collectAsState()
    val state = rememberScrollState()
    var isNoInternetDialogVisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        state.animateScrollTo(100)
    }

    LaunchedEffect(connectionState) {
        isNoInternetDialogVisible = (connectionState == ConnectionState.UNAVAILABLE)
    }

    if (isNoInternetDialogVisible) {
        NoInternetPopup()
    }

    Scaffold(
        topBar = {
            SettingAppBar(navController)
        },
        bottomBar = {
            BottomAppBar(navController)
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxWidth()
                .fillMaxSize()
                .background(Cream)
                .verticalScroll(state)
        ) {
            SettingSliders(viewModel)
        }
    }
}
