package com.linkly.idlescreen.phone.modules.purchase.ui.purchase.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.linkly.idlescreen.phone.modules.purchase.ui.purchase.Size

@Composable
fun SimpleAlertDialog(
    showDialog: Boolean,
    onDismiss: (() -> Unit)? = null,
    onConfirm: () -> Unit,
    title: String,
    message: String,
    confirmButtonText: String = "OK",
    dismissButtonText: String = "Cancel",
) {
    if (showDialog) {
        AlertDialog(
            modifier = Modifier.padding(horizontal = Size.normal),
            onDismissRequest = onDismiss ?: { },
            title = { Text(title) },
            text = { Text(message) },
            confirmButton = {
                TextButton(onClick = onConfirm) {
                    Text(confirmButtonText)
                }
            },
            dismissButton =
                onDismiss?.let {
                    {
                        TextButton(onClick = onDismiss) {
                            Text(dismissButtonText)
                        }
                    }
                },
        )
    }
}
