package com.linkly.idlescreen.phone.app

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.linkly.idlescreen.phone.plugin.IdleToast
import kotlinx.coroutines.delay

/**
 * Toast card UI extracted from IdleRenderer to keep that file smaller.
 */
@Composable
fun ToastCard(
    toast: IdleToast,
    asset: (String?) -> String?,
    onClicked: (id: String, dismissOnly: Boolean) -> Unit
) {
    val id = toast.id

    // Auto-dismiss after timeoutMs if > 0
    LaunchedEffect(id, toast.timeoutMs) {
        if (toast.timeoutMs > 0) {
            delay(toast.timeoutMs)
            onClicked(id, true)
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(6.dp, RoundedCornerShape(12.dp))
            .clip(RoundedCornerShape(12.dp))
            // Main card click should run the action + dismiss
            .clickable { onClicked(id, false) },
        colors = CardDefaults.cardColors(containerColor = Color(0xEE222222))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Optional icon on the left
            toast.icon?.let { iconPath ->
                SimpleImage(
                    path = asset(iconPath),
                    size = 20.dp
                )
                Spacer(Modifier.width(8.dp))
            }

            // Text in the middle, takes remaining space
            Text(
                text = toast.text,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White,
                modifier = Modifier.weight(1f)
            )

            Spacer(Modifier.width(8.dp))

            // Cancel (X) on the far right that ONLY dismisses the toast
            Text(
                text = "✕",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.8f),
                modifier = Modifier.clickable { onClicked(id, true) }
            )
        }
    }
}
