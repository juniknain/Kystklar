package no.uio.ifi.in2000.team11.kystklar.ui.forecast

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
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


@Composable
fun ForecastOverview(
    temperature: Double? = null,
    waterTemperature: Double? = null,
    conditionsMet: Int,
) {
    // Choose emoji to show
    val emojiResource = when {
        conditionsMet >= 4 -> R.drawable.smile
        conditionsMet >= 2 -> R.drawable.ic_neutral
        else -> R.drawable.ic_frown
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 40.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        // Icon will be based on preferences set by the user
        Image(
            painter = painterResource(id = emojiResource),
            contentDescription = when (emojiResource) {
                R.drawable.smile -> "Good conditions"
                R.drawable.ic_neutral -> "Fair conditions"
                else -> "Poor conditions"
            },
            modifier = Modifier
                .padding(end = 20.dp)
                .width(140.dp)
                .height(140.dp)
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Row(
                modifier = Modifier
                    .padding(15.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = R.drawable.thermometer),
                    contentDescription = "thermometer",
                    modifier = Modifier
                        .width(35.dp)
                        .height(35.dp)
                )

                Text(
                    text = temperature?.let { "${it.toInt()}℃" } ?: "-℃",
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .width(114.dp)
                        .height(58.dp),
                    style = TextStyle(
                        fontSize = 48.sp,
                        fontWeight = FontWeight(700),
                        color = DarkBlue,
                    )
                )
            }

            Text(
                text = "Vanntemperatur: ${waterTemperature?.toInt() ?: "-"}℃",
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .width(184.dp)
                    .height(22.dp),
                style = TextStyle(
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkBlue,
                )
            )
        }
    }
}