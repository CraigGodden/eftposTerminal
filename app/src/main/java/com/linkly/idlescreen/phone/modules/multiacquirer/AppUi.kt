package com.linkly.idlescreen.phone.modules.multiacquirer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.linkly.idlescreen.phone.PayApp.TransRec
import com.linkly.idlescreen.phone.PayApp.plugin.PluginResult

@Composable
fun MultiAcquirerFullScreen(
    transRec: TransRec,
    modifier: Modifier,
    onFinished: (PluginResult) -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF1A237E)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(24.dp)
        ) {
            Text(
                text = "Multi-Acquirer",
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White
            )

            // Show which PayState this screen is currently handling
            Text(
                text = "State: ${transRec.currentState}",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.9f)
            )

            Text(
                text = "Waiting for OK…",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.85f)
            )

            transRec.tamounts.amount.let { cents ->
                Text(
                    text = "Amount: $" + "%.2f".format(cents / 100.0),
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White
                )
            }

            Button(onClick = { onFinished(PluginResult.Continue) }) {
                Text("OK")
            }
        }
    }
}

@Composable
fun MultiAcquirerGetCardOverlay(
    transRec: TransRec,
    modifier: Modifier,
    onDismissed: () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xCC000000)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .padding(24.dp)
                .background(Color(0xFF283593))
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "International card read",
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White
            )

            transRec.tamounts.amount.let { cents ->
                Text(
                    text = "Amount: $" + "%.2f".format(cents / 100.0),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White
                )
            }

            Text(
                text = "Press OK to continue.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.9f)
            )

            Button(onClick = { onDismissed() }) {
                Text("OK")
            }
        }
    }
}