package com.example.upscmate.ui.components.common.dialogs

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.upscmate.R

@Composable
fun ConsentDialog(onConsentResult: (Boolean) -> Unit) {
    AlertDialog(
        onDismissRequest = { onConsentResult(false) },
        title = { Text(text = stringResource(id = R.string.analytics_consent_title)) },
        text = { Text(text = stringResource(id = R.string.analytics_consent_message)) },
        confirmButton = {
            TextButton(onClick = { onConsentResult(true) }) {
                Text(text = stringResource(id = R.string.accept))
            }
        },
        dismissButton = {
            TextButton(onClick = { onConsentResult(false) }) {
                Text(text = stringResource(id = R.string.decline))
            }
        }
    )
}