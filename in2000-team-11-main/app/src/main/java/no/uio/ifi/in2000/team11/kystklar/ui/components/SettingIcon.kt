package no.uio.ifi.in2000.team11.kystklar.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import no.uio.ifi.in2000.team11.kystklar.ui.theme.DarkBlue


@Composable
fun SettingIcon(name: String, title: String, modifier: Modifier) {

    val context = LocalContext.current
    val drawableId = remember(name) {
        context.resources.getIdentifier(
            name,
            "drawable",
            context.packageName
        )
    }
    Row {
        Icon(
            modifier = Modifier
                .padding(start = 10.dp, end = 15.dp, bottom = 3.dp)
                .width(32.dp)
                .height(32.dp),
            painter = painterResource(id = drawableId),
            contentDescription = name,
            tint = DarkBlue
        )
        Text(
            modifier = Modifier
                .width(100.dp)
                .height(32.dp),
            text = title,
            style = TextStyle(
                fontSize = 16.sp,
                fontWeight = FontWeight(600),
                color = DarkBlue
            )
        )
    }
}