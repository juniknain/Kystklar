package no.uio.ifi.in2000.team11.kystklar.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import no.uio.ifi.in2000.team11.kystklar.R
import no.uio.ifi.in2000.team11.kystklar.BOAT_ROUTE
import no.uio.ifi.in2000.team11.kystklar.FORECAST_ROUTE
import no.uio.ifi.in2000.team11.kystklar.SETTING_ROUTE
import no.uio.ifi.in2000.team11.kystklar.WEATHER_ROUTE
import no.uio.ifi.in2000.team11.kystklar.ui.theme.DarkBlue
import no.uio.ifi.in2000.team11.kystklar.ui.theme.DarkGreen
import no.uio.ifi.in2000.team11.kystklar.ui.theme.LightBlue
import no.uio.ifi.in2000.team11.kystklar.ui.theme.LightGreen

@Composable
fun BottomAppBar(navController: NavController) {
    val currentRoute = navController.currentBackStackEntry?.destination?.route

    androidx.compose.material3.BottomAppBar(
        containerColor = LightBlue
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            BottomAppBarItem(
                navController,
                FORECAST_ROUTE,
                R.drawable.ic_weather,
                "Vær",
                currentRoute
            )
            BottomAppBarItem(
                navController,
                WEATHER_ROUTE,
                R.drawable.ic_map,
                "Kart",
                currentRoute
            )
            BottomAppBarItem(
                navController,
                BOAT_ROUTE,
                R.drawable.ic_anchor,
                "Trafikk",
                currentRoute
            )
            BottomAppBarItem(
                navController,
                SETTING_ROUTE,
                R.drawable.ic_settings,
                "Preferanser",
                currentRoute
            )
        }
    }
}

@Composable
fun BottomAppBarItem(
    navController: NavController,
    route: String,
    iconRes: Int,
    label: String,
    currentRoute: String?
) {
    val isSelected = currentRoute == route
    val iconTint = if (isSelected) DarkGreen.darken() else DarkBlue
    val borderColor = if (isSelected) DarkGreen.copy(alpha = 0.5f) else LightBlue
    val backgroundColor = if (isSelected) LightGreen else LightBlue
    val shape = RoundedCornerShape(12.dp)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .border(
                width = if (isSelected) 2.dp else 0.dp,
                color = borderColor,
                shape = shape
            )
            .background(backgroundColor, shape = shape)
            .padding(start = 5.dp, end = 5.dp, top = 0.dp, bottom = 4.dp)
    ) {
        IconButton(onClick = { navController.navigate(route) }) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = label,
                tint = iconTint
            )
        }
        Text(text = label, color = iconTint)
    }
}

fun Color.darken(darkenBy: Float = 0.3f): Color {
    return copy(
        red = red * darkenBy,
        green = green * darkenBy,
        blue = blue * darkenBy,
        alpha = alpha
    )
}