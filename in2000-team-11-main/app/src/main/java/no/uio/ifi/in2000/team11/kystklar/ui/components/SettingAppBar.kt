package no.uio.ifi.in2000.team11.kystklar.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import no.uio.ifi.in2000.team11.kystklar.ui.theme.Cream
import no.uio.ifi.in2000.team11.kystklar.ui.theme.LightBlue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingAppBar(navController: NavController) {
    var showInfoDialog by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(LightBlue)
            .height(120.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CenterAlignedTopAppBar(
            modifier = Modifier
                .fillMaxWidth(),
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = LightBlue,
                titleContentColor = Cream
            ),
            navigationIcon = {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        modifier = Modifier
                            .padding(top = 6.dp)
                            .width(100.dp)
                            .height(100.dp),
                        tint = Cream
                    )
                }
            },
            actions = {
                IconButton(
                    onClick = { showInfoDialog = true },
                    modifier = Modifier.padding(end = 20.dp)
                ) {
                    Icon(
                        Icons.Filled.Info,
                        contentDescription = "Info",
                        modifier = Modifier
                            .padding(top = 6.dp)
                            .width(120.dp)
                            .height(120.dp),
                        tint = Cream
                    )
                }
                if (showInfoDialog) {
                    AlertDialog(
                        onDismissRequest = { showInfoDialog = false },
                        title = {
                            Text(
                                text = "Informasjon",
                                style = TextStyle(fontWeight = FontWeight.Bold)
                            )
                        },
                        text = {
                            Text(
                                text = "Du kan sette dine preferanser for " +
                                        "minimum og maksimum verdier her.\n" +
                                        "Dette vil ha en innvirkning på " +
                                        "appens vurdering av værforholdene."
                            )
                        },
                        confirmButton = {
                            TextButton(onClick = { showInfoDialog = false }) {
                                Text(text = "Lukk")
                            }
                        }
                    )
                }
            },
            title = {
                Text(
                    modifier = Modifier
                        .width(200.dp)
                        .padding(top = 6.dp)
                        .height(39.dp),
                    text = "Preferanser",
                    textAlign = TextAlign.Center,
                    color = Cream,
                    style = TextStyle(
                        fontSize = 36.sp,
                        fontWeight = FontWeight(700)
                    )
                )
            }
        )
    }
}
