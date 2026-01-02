package com.linkly.idlescreen.phone.modules.purchase.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.linkly.idlescreen.phone.plugin.ModuleResult

@Composable
fun PurchaseAmountScreen(
    modifier: Modifier = Modifier,
    onFinished: (ModuleResult, amountCents: Long, txnType: String) -> Unit
) {
    // Always start from 0 for the launchable purchase keypad.
    val input = remember { mutableStateOf("") }
    // Track current transaction type: "PURCHASE" or "REFUND".
    val txnTypeState = remember { mutableStateOf("PURCHASE") }

    fun appendDigit(d: String) {
        if (input.value.length < 7) {
            input.value += d
        }
    }

    fun backspace() {
        if (input.value.isNotEmpty()) {
            input.value = input.value.dropLast(1)
        }
    }

    fun toAmountCents(): Long {
        if (input.value.isEmpty()) return 0L
        return input.value.toLongOrNull() ?: 0L
    }

    val amountCents = toAmountCents()
    val formatted = "${'$'}" + "%.2f".format(amountCents / 100.0)

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(0.8f),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val title = if (txnTypeState.value == "REFUND") "Enter Refund Amount" else "Enter Purchase Amount"
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = formatted,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            // NEW: txn type toggle between amount and keypad
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)
            ) {
                val current = txnTypeState.value
                Button(
                    onClick = { txnTypeState.value = "PURCHASE" },
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp),
                    enabled = current != "PURCHASE"
                ) {
                    Text("Purchase")
                }
                Button(
                    onClick = { txnTypeState.value = "REFUND" },
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp),
                    enabled = current != "REFUND"
                ) {
                    Text("Refund")
                }
            }

            Spacer(Modifier.height(24.dp))

            val rows = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9"),
                listOf("C", "0", "Back")
            )

            rows.forEach { row ->
                Row(
                    modifier = Modifier
                        .padding(vertical = 6.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)
                ) {
                    row.forEach { label ->
                        Button(
                            onClick = {
                                when (label) {
                                    "C" -> input.value = ""      // clear all digits
                                    "Back" -> backspace()          // remove last digit
                                    else -> appendDigit(label)
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(64.dp)
                        ) {
                            Text(label)
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = {
                        // Explicit cancel result; caller can treat this as "no amount".
                        onFinished(ModuleResult.EndCancel, 0L, txnTypeState.value)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                ) {
                    Text("Cancel")
                }
                Button(
                    onClick = {
                        // Only treat as valid if > 0; otherwise, also cancel.
                        if (amountCents > 0) {
                            onFinished(ModuleResult.Continue, amountCents, txnTypeState.value)
                        } else {
                            onFinished(ModuleResult.EndCancel, 0L, txnTypeState.value)
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                ) {
                    Text("OK")
                }
            }
        }
    }
}
