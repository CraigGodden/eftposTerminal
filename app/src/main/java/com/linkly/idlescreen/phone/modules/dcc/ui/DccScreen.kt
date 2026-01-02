package com.linkly.idlescreen.phone.modules.dcc.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.linkly.idlescreen.phone.PayApp.TransRec
import com.linkly.idlescreen.phone.plugin.ModuleResult
import java.text.NumberFormat
import java.util.Locale
import kotlinx.coroutines.delay

/**
 * Simple DCC UI:
 *  1) Show "Getting Rates..." with a spinner for a short mock delay.
 *  2) Then ask: "Proceed in USD$ or AUD$?" with Yes/No buttons
 *     (Yes = USD, No = AUD).
 */
@Composable
fun DccScreen(
    modifier: Modifier = Modifier,
    transRec: TransRec,
    onChoice: (useUsd: Boolean) -> Unit,
    onCancel: () -> Unit
) {
    var loading by remember { mutableStateOf(true) }

    // Capture the AUD amount from the transaction.
    val audAmountCents = transRec.tamounts.amount
    val audFormatter = remember { NumberFormat.getCurrencyInstance(Locale("en", "AU")) }
    val audAmountText = remember(audAmountCents) {
        audFormatter.format(audAmountCents / 100.0)
    }

    // Pretend conversion: use a fixed mock rate, e.g., 1 AUD = 0.65 USD.
    val mockRate = 0.65
    val usdAmountCents = (audAmountCents * mockRate).toLong()
    val usdFormatter = remember { NumberFormat.getCurrencyInstance(Locale.US) }
    val usdAmountText = remember(usdAmountCents) {
        usdFormatter.format(usdAmountCents / 100.0)
    }

    // Mock delay to simulate rate lookup.
    LaunchedEffect(Unit) {
        delay(1000L)
        loading = false
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            // Ensure we have at least a translucent backdrop so text is readable
            .background(Color(0xAA000000)),
        contentAlignment = Alignment.Center
    ) {
        Card(
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFF1E1E1E), // dark card
                contentColor = Color.White          // make all text white by default
            ),
            modifier = Modifier
                .padding(24.dp)
                .fillMaxWidth(0.9f)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxWidth()
            ) {
                if (loading) {
                    Text(
                        text = "Getting Rates...",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White
                    )
                    Spacer(Modifier.height(16.dp))
                    CircularProgressIndicator(color = Color.White)
                } else {
                    Text(
                        text = "Dynamic Currency Conversion",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "Amount in AUD: $audAmountText",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Converted to USD: $usdAmountText (rate $mockRate)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.LightGray
                    )
                    Spacer(Modifier.height(24.dp))

                    Text(
                        text = "Proceed with sale in:",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "USD$ or AUD$",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White
                    )
                    Spacer(Modifier.height(24.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(onClick = { onChoice(true) }) {
                            Text("Yes (USD$)")
                        }
                        Button(onClick = { onChoice(false) }) {
                            Text("No (AUD$)")
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    OutlinedButton(onClick = { onCancel() }) {
                        Text("Cancel")
                    }
                }
            }
        }
    }
}
