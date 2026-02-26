package no.uio.ifi.in2000.team11.kystklar.ui.topappbar

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import androidx.compose.ui.zIndex
import no.uio.ifi.in2000.team11.kystklar.R
import no.uio.ifi.in2000.team11.kystklar.ui.map.formatCoordinates
import no.uio.ifi.in2000.team11.kystklar.ui.metalerts.MetalertsViewModel
import no.uio.ifi.in2000.team11.kystklar.ui.theme.Cream
import no.uio.ifi.in2000.team11.kystklar.ui.theme.DarkBlue
import no.uio.ifi.in2000.team11.kystklar.ui.theme.LightBlue


@SuppressLint("RememberReturnType")
@Composable
fun TopAppBar(
    metalertsViewModel: MetalertsViewModel,
    topAppBarViewModel: TopAppBarViewModel,
    onShowPopupChange: (Boolean) -> Unit
) {
    val latitude by topAppBarViewModel.selectedLatitude.collectAsState()
    val longitude by topAppBarViewModel.selectedLongitude.collectAsState()
    val showSearchBar by topAppBarViewModel.showSearchBar.collectAsState()
    val showSuggestions by topAppBarViewModel.showSuggestions.collectAsState()
    val searchText by topAppBarViewModel.searchText.collectAsState()
    val suggestions by topAppBarViewModel.suggestions.collectAsState()
    val currentLocation by topAppBarViewModel.currentLocation.collectAsState()
    val uiState by metalertsViewModel.metalertsUIState.collectAsState()
    val iconTint = when (uiState.riskMatrixColor) {
        "Yellow" -> Color.Yellow
        "Red" -> Color.Red
        "Orange" -> Color(0xFFFFA500)
        else -> Cream
    }
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    var showInfoDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(LightBlue)
            .pointerInput(Unit) {
                detectTapGestures(onTap = {
                    topAppBarViewModel.toggleSearchBar()
                    focusManager.clearFocus()
                    keyboardController?.hide()
                })
            }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_alert),
                contentDescription = "Farevarsel",
                tint = iconTint,
                modifier = Modifier
                    .width(35.dp)
                    .height(35.dp)
                    .clickable {
                        metalertsViewModel.updateLocation()
                        onShowPopupChange(true)
                    }
            )
            
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.80f)
                    .height(87.dp)
                    .padding(10.dp)
                    .background(Cream, shape = RoundedCornerShape(25.dp)),
                contentAlignment = Alignment.CenterStart
            ) {
                Row(
                    modifier = Modifier.padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_search),
                        contentDescription = "Search icon",
                        tint = LightBlue,
                        modifier = Modifier
                            .padding(start = 10.dp)
                            .height(24.dp)
                            .width(24.dp)
                            .clickable {
                                topAppBarViewModel.toggleSearchBar()
                            }
                    )

                    if (showSearchBar) {
                        TextField(
                            value = searchText,
                            onValueChange = { newText ->
                                topAppBarViewModel.updateSearchText(newText)
                            },
                            placeholder = { Text("Søk...", color = LightBlue) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth(0.87f),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Cream,
                                unfocusedContainerColor = Cream,
                                focusedIndicatorColor = LightBlue,
                                unfocusedIndicatorColor = LightBlue,
                                cursorColor = DarkBlue,
                                focusedTextColor = DarkBlue,
                                unfocusedTextColor = DarkBlue
                            ),
                            keyboardOptions = KeyboardOptions(
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    if (searchText.isNotBlank()) {
                                        if (suggestions.isNotEmpty()) {
                                            val topSuggestion = suggestions.first()
                                            topAppBarViewModel.selectLocation(topSuggestion)
                                            metalertsViewModel.updateLocation()
                                        } else {
                                            topAppBarViewModel.selectLocation(searchText)
                                            metalertsViewModel.updateLocation()
                                        }
                                    }
                                    topAppBarViewModel.toggleSearchBar()
                                }
                            )
                        )
                    } else {
                        Column(
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .padding(start = 5.dp)
                                .weight(1f)
                                .clickable {
                                    topAppBarViewModel.toggleSearchBar()
                                }
                        ) {
                            Text(
                                text = currentLocation,
                                style = MaterialTheme.typography.titleMedium,
                                color = DarkBlue
                            )

                            Text(
                                text = formatCoordinates(
                                    latitude,
                                    longitude
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = DarkBlue
                            )
                        }
                    }
                    if (showSearchBar && showSuggestions && suggestions.isNotEmpty()) {
                        Popup(
                            alignment = Alignment.TopCenter,
                            offset = IntOffset(0, 220),
                            properties = PopupProperties(focusable = false),
                            ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Cream,
                                        shape = RoundedCornerShape(
                                            bottomStart = 15.dp,
                                            bottomEnd = 15.dp
                                        )
                                    )
                                    .border(
                                        1.dp,
                                        LightBlue,
                                        RoundedCornerShape(bottomStart = 15.dp, bottomEnd = 15.dp)
                                    )
                                    .padding(vertical = 8.dp)
                                    .zIndex(10f)
                            ) {
                                LazyColumn(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(400.dp)
                                ) {
                                    items(suggestions) { place ->
                                        Text(
                                            text = place,
                                            color = DarkBlue,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 8.dp, horizontal = 16.dp)
                                                .clickable {
                                                    topAppBarViewModel.selectLocation(place)
                                                    metalertsViewModel.updateLocation()
                                                }
                                        )
                                        if (place != suggestions.last()) {
                                            Spacer(modifier = Modifier.height(4.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            IconButton(
                onClick = {
                    showInfoDialog = true
                }
            ) {
                Icon(
                    Icons.Filled.Info,
                    contentDescription = "Location icon",
                    tint = Cream,
                    modifier = Modifier
                        .height(35.dp)
                        .width(35.dp)
                )
            }
            if (showInfoDialog) {
                AlertDialog(
                    onDismissRequest = { showInfoDialog = false },
                    title = {
                        Text(text = "Informasjon", style = TextStyle(fontWeight = FontWeight.Bold))
                    },
                    text = {
                        Text(
                            text = "For at appen skal vurdere værforholdene riktig, anbefaler vi å " +
                                    "sette dine preferanser under 'Preferanser' med én gang.\n"
                                    + "Formålet med appen er å sjekke sjø- og værforholdene der du " +
                                    "er i forkant av tur.\n"
                                    + "Det er også mulig å sjekke båttrafikk."
                        )
                    },
                    confirmButton = {
                        TextButton(onClick = { showInfoDialog = false }) {
                            Text(text = "Lukk")
                        }
                    }
                )
            }
        }
    }
}