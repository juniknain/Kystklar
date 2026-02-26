package no.uio.ifi.in2000.team11.kystklar.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import no.uio.ifi.in2000.team11.kystklar.ui.theme.DarkGreen
import no.uio.ifi.in2000.team11.kystklar.ui.theme.LightGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SliderRow(
    unit: String,
    label: String,
    min: MutableState<Float> = rememberSaveable { mutableFloatStateOf(0f) },
    range: Float,
    max: MutableState<Float> = rememberSaveable { mutableFloatStateOf(range) },
    onMinChange: (Float) -> Unit,
    onMaxChange: (Float) -> Unit
) {
    Column {
        Text(text = label)
        Row(Modifier.padding(1.dp)) {

            Text(
                text = "Min: %.1f".format(min.value) + " $unit", modifier = Modifier
                    .padding(start = 10.dp)
                    .width(110.dp)
                    .height(25.dp),
                color = DarkGreen,
                style = TextStyle(
                    fontSize = 12.sp,
                    fontWeight = FontWeight(500)
                )
            )

            Slider(
                value = min.value,
                onValueChange = { value ->
                    min.value = value
                    onMinChange(value)
                },
                valueRange = 0f..range,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 8.dp, end = 10.dp, top = 5.dp, bottom = 5.dp)
                    .width(120.dp)
                    .height(1.dp),
                colors = SliderDefaults.colors(
                    thumbColor = DarkGreen,
                    activeTrackColor = LightGreen
                ),
                thumb = {
                    Box(
                        modifier = Modifier
                            .background(DarkGreen, shape = CircleShape)
                            .width(20.dp)
                            .height(20.dp)
                    )
                }
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        Row {
            Text(
                text = "Max: %.1f".format(max.value) + unit,
                modifier = Modifier
                    .padding(start = 10.dp, bottom = 10.dp)
                    .width(110.dp)
                    .height(25.dp),
                color = DarkGreen,
                style = TextStyle(
                    fontSize = 12.sp
                ),
                fontWeight = FontWeight(500)
            )

            Slider(
                value = max.value,
                onValueChange = { value ->
                    max.value = value
                    onMaxChange(value)
                },
                valueRange = 0f..range,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 10.dp, end = 10.dp, bottom = 10.dp)
                    .width(120.dp)
                    .height(30.dp),
                colors = SliderDefaults.colors(
                    thumbColor = DarkGreen,
                    activeTrackColor = LightGreen
                ),
                thumb = {
                    Box(
                        modifier = Modifier
                            .background(DarkGreen, shape = CircleShape)
                            .width(20.dp)
                            .height(20.dp)

                    )
                }
            )
        }
    }
}