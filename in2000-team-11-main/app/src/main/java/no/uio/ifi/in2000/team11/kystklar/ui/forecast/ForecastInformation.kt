package no.uio.ifi.in2000.team11.kystklar.ui.forecast

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import no.uio.ifi.in2000.team11.kystklar.R
import no.uio.ifi.in2000.team11.kystklar.ui.theme.DarkBlue
import java.text.DecimalFormat

@Composable
fun ForecastInformation(
    windSpeed: Double? = null,
    windGust: Double? = null,
    waveHeight: Double? = null,
    precipitation: Double? = null,
    currentSpeed: Double? = null,
) {
    val df = DecimalFormat("#.##")

    val labelWidth = 140.dp
    val valueWidth = 140.dp

    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Wind
        Row(verticalAlignment = Alignment.CenterVertically) {
            Row(
                modifier = Modifier.width(labelWidth),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_wind),
                    contentDescription = "wind",
                    modifier = Modifier
                        .width(36.dp)
                        .height(36.dp)
                        .padding(end = 8.dp)
                )

                Text(
                    text = "Vind:",
                    style = TextStyle(
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkBlue
                    )
                )
            }
            Column(
                modifier = Modifier.width(valueWidth),
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = buildString {
                        append(windSpeed?.let { df.format(it) } ?: "N/A")
                        if (windGust != null) {
                            append(" (${windGust.toInt()}) ")
                        }
                        append(" m/s")
                    },
                    style = TextStyle(
                        fontSize = 18.sp,
                        color = DarkBlue,
                        textAlign = TextAlign.End
                    ),
                    modifier = Modifier.width(valueWidth)
                )

                Text(
                    text = when (windSpeed) {
                        null -> "N/A"
                        in 0.0..0.299 -> "Stille"
                        in 0.3..1.599 -> "Flau vind"
                        in 1.6..3.399 -> "Svak vind"
                        in 3.4..5.499 -> "Lett bris"
                        in 5.5..7.999 -> "Laber bris"
                        in 8.0..10.799 -> "Frisk bris"
                        in 10.8..13.899 -> "Liten kuling"
                        in 13.9..17.199 -> "Stiv kuling"
                        in 17.2..20.799 -> "Sterk kuling"
                        in 20.8..24.499 -> "Liten storm"
                        in 24.5..28.499 -> "Full storm"
                        in 28.5..32.699 -> "Sterk storm"
                        in 32.7..50.09 -> "Orkan"
                        else -> "SØK DEKNING"
                    }
                )
            }
        }

        // Precipitation
        Row(verticalAlignment = Alignment.CenterVertically) {
            Row(
                modifier = Modifier.width(labelWidth),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_cloud_rain),
                    contentDescription = "rain",
                    modifier = Modifier
                        .width(36.dp)
                        .height(36.dp)
                        .padding(end = 8.dp)
                )

                Text(
                    text = "Nedbør:",
                    style = TextStyle(
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkBlue
                    )
                )
            }

            Text(
                text = precipitation?.let { df.format(it) + " mm" } ?: "N/A",
                style = TextStyle(
                    fontSize = 18.sp,
                    color = DarkBlue,
                    textAlign = TextAlign.End
                ),
                modifier = Modifier.width(valueWidth)
            )
        }

        // Wave height
        Row(verticalAlignment = Alignment.CenterVertically) {
            Row(
                modifier = Modifier.width(labelWidth),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_waves_three_darker),
                    contentDescription = "wave height",
                    modifier = Modifier
                        .width(36.dp)
                        .height(36.dp)
                        .padding(end = 8.dp)
                )

                Text(
                    text = "Bølgehøyde:",
                    style = TextStyle(
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkBlue
                    )
                )
            }

            Text(
                text = waveHeight?.let { df.format(it) + " m" } ?: "N/A",
                style = TextStyle(
                    fontSize = 18.sp,
                    color = DarkBlue,
                    textAlign = TextAlign.End
                ),
                modifier = Modifier.width(valueWidth)
            )
        }

        // Current speed
        Row(verticalAlignment = Alignment.CenterVertically) {
            Row(
                modifier = Modifier.width(labelWidth),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_chevrons_right),
                    contentDescription = "current",
                    modifier = Modifier
                        .width(36.dp)
                        .height(36.dp)
                        .padding(end = 8.dp)
                )

                Text(
                    text = "Havstrøm:",
                    style = TextStyle(
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkBlue
                    )
                )
            }

            Text(
                text = currentSpeed?.let { df.format(it) + " m/s" } ?: "N/A",
                style = TextStyle(
                    fontSize = 18.sp,
                    color = DarkBlue,
                    textAlign = TextAlign.End
                ),
                modifier = Modifier.width(valueWidth)
            )
        }
    }
}