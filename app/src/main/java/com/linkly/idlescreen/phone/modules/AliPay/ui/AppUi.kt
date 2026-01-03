package com.linkly.idlescreen.phone.modules.AliPay.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.linkly.idlescreen.phone.PayApp.PayState
import com.linkly.idlescreen.phone.PayApp.TransRec
import com.linkly.idlescreen.phone.plugin.ModuleResult
import kotlinx.coroutines.delay

@Composable
fun AliPayFullScreen(
    transRec: TransRec,
    modifier: Modifier,
    onFinished: (ModuleResult) -> Unit
) {
    LaunchedEffect(Unit) {
        delay(2000L)

        // Should be PRINTING, but the demo payApp will not miss the OnPrint if you do that.....
        transRec.requestedNextState = PayState.PROCESSING
        onFinished(ModuleResult.Continue)
    }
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
            // Header indicating this is AliPay
            Text(
                text = "AliPay Payment",
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White
            )

            // Show the sale amount from TransRec
            val cents = transRec.tamounts.amount
            Text(
                text = "Amount: $" + "%.2f".format(cents / 100.0),
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White
            )

            // New instruction text under amount
            Text(
                text = "Please scan your AliPay code to pay",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.9f)
            )

            Spacer(Modifier.height(16.dp))

            // Mock QR code area
            Box(
                modifier = Modifier
                    .size(200.dp)
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "QR CODE",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF1A237E)
                )
            }

            // Spinning indicator under the QR code
            CircularProgressIndicator(
                modifier = Modifier.size(32.dp),
                color = Color.White
            )

            // Status text under the spinner
            Text(
                text = "Checking server for response...",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.9f)
            )

            Spacer(Modifier.height(24.dp))

            // Cancel button
            Button(onClick = { onFinished(ModuleResult.EndCancel) }) {
                Text("Cancel")
            }
        }
    }
}
