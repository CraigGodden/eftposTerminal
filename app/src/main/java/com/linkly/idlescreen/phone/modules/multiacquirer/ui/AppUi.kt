package com.linkly.idlescreen.phone.modules.multiacquirer.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.linkly.idlescreen.phone.PayApp.TransRec
import com.linkly.idlescreen.phone.plugin.ModuleResult
import kotlinx.coroutines.delay

@Composable
fun MultiAcquirerFullScreen(
    transRec: TransRec,
    modifier: Modifier,
    onFinished: (ModuleResult, name: String?) -> Unit
) {
    // Automatically finish after 2 seconds, returning "acquirer2"
    LaunchedEffect(Unit) {
        delay(2000L)
        onFinished(ModuleResult.Continue, "acquirer2")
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
            Text(
                text = "Multi-Acquirer",
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White
            )

            // Optional: show amount for context
            val cents = transRec.tamounts.amount
            Text(
                text = "Amount: $" + "%.2f".format(cents / 100.0),
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White
            )

            Spacer(Modifier.height(16.dp))

            // Spinning dialog indicator
            CircularProgressIndicator(
                modifier = Modifier.size(40.dp),
                color = Color.White
            )

            // Status text
            Text(
                text = "Clearing Reversal",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.9f)
            )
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

            androidx.compose.material3.Button(onClick = { onDismissed() }) {
                Text("OK")
            }
        }
    }
}