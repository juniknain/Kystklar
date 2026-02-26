package no.uio.ifi.in2000.team11.kystklar

import android.content.Context
import android.content.ContextWrapper
import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import no.uio.ifi.in2000.team11.kystklar.data.network.ConnectivityObserver
import no.uio.ifi.in2000.team11.kystklar.ui.boat.BoatScreen
import no.uio.ifi.in2000.team11.kystklar.ui.forecast.ForecastScreen
import no.uio.ifi.in2000.team11.kystklar.ui.map.MapViewModel
import no.uio.ifi.in2000.team11.kystklar.ui.metalerts.MetalertsViewModel
import no.uio.ifi.in2000.team11.kystklar.ui.setting.SettingScreen
import no.uio.ifi.in2000.team11.kystklar.ui.topappbar.TopAppBarViewModel
import no.uio.ifi.in2000.team11.kystklar.ui.weather.WeatherScreen

const val FORECAST_ROUTE = "forecastroute"
const val WEATHER_ROUTE = "weatherroute"
const val BOAT_ROUTE = "boatroute"
const val SETTING_ROUTE = "settingroute"

@Composable
fun Navigation(connectivityObserver: ConnectivityObserver) {
    val navController = rememberNavController()

    val mapViewModel: MapViewModel = run {
        val context = LocalContext.current
        val activity = context.findComponentActivity()

        viewModel(
            viewModelStoreOwner = activity,
            factory = object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return MapViewModel(activity.application) as T
                }
            }
        )
    }
    val metAlertsViewModel: MetalertsViewModel = viewModel()
    val topAppBarViewModel: TopAppBarViewModel = viewModel()

    NavHost(navController = navController, startDestination = FORECAST_ROUTE) {
        composable(FORECAST_ROUTE) {
            ForecastScreen(
                metAlertsViewModel = metAlertsViewModel,
                topAppBarViewModel = topAppBarViewModel,
                navController = navController,
                connectivityObserver = connectivityObserver
            )
        }
        composable(WEATHER_ROUTE) {
            WeatherScreen(
                metAlertsViewModel = metAlertsViewModel,
                navController = navController,
                mapViewModel = mapViewModel,
                topAppBarViewModel = topAppBarViewModel,
                connectivityObserver = connectivityObserver
            )
        }
        composable(BOAT_ROUTE) {
            BoatScreen(
                metAlertsViewModel = metAlertsViewModel,
                navController = navController,
                mapViewModel = mapViewModel,
                topAppBarViewModel = topAppBarViewModel,
                connectivityObserver = connectivityObserver
            )
        }
        composable(SETTING_ROUTE) {
            SettingScreen(
                navController = navController,
                connectivityObserver = connectivityObserver
            )
        }
    }
}

fun Context.findComponentActivity(): ComponentActivity {
    var context = this
    while (context is ContextWrapper) {
        if (context is ComponentActivity) return context
        context = context.baseContext
    }
    throw IllegalStateException("No ComponentActivity found in context hierarchy")
}
