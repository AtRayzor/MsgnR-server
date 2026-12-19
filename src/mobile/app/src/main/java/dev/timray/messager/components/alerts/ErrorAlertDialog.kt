package dev.timray.messager.components.alerts

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Error
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import dev.timray.messager.services.ErrorMessage

data class ErrorAlertState(
    val message: ErrorMessage? = null,
    val open: Boolean = false,
)

@Composable
fun AlertDialog(
    onDismiss: () -> Unit,
    state: ErrorAlertState? = null,
) {
    if (state?.message != null && state.open) {
        val message = state.message
        AlertDialog(
            title = {
                Text(message.title)
            },
            text = {
                Text(message.message)
            },
            dismissButton = {
                TextButton(onClick = {
                    onDismiss()
                }) {
                    Text("DISMISS")
                }
            },
            onDismissRequest = {
                onDismiss()
            },
            confirmButton = {},
            icon = {
                Icon(
                    imageVector = Icons.Filled.Error,
                    contentDescription = null,
                )
            },
        )
    }
}
