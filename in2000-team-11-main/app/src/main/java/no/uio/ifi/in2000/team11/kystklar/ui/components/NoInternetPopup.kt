package no.uio.ifi.in2000.team11.kystklar.ui.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import no.uio.ifi.in2000.team11.kystklar.R

@Composable
fun NoInternetPopup(
    onDismiss: () -> Unit = {},
    onRetry: (() -> Unit)? = null
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.no_internet_title)) },
        text = { Text(stringResource(R.string.no_internet_message)) },
        confirmButton = {
            if (onRetry != null) {
                TextButton(onClick = onRetry) {
                    Text(stringResource(R.string.retry))
                }
            }
        }
    )
}