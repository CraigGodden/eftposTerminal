package com.linkly.idlescreen.phone.modules.Cloud2.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.linkly.idlescreen.phone.PayApp.TransRec
import com.linkly.idlescreen.phone.plugin.ModuleResult

@Composable
fun Cloud2FullScreen(
    transRec: TransRec,
    modifier: Modifier,
    onFinished: (ModuleResult, Boolean) -> Unit
) {
    val saleCents = transRec.tamounts.amount
    val saleAmountText = "%.2f".format(saleCents / 100.0)

    var inputDigits by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    fun currentInputCents(): Long {
        if (inputDigits.isEmpty()) return 0L
        // Interpret inputDigits as cents directly, or as dollars.cents if user includes decimal
        return try {
            if (inputDigits.contains('.')) {
                (inputDigits.toDouble() * 100).toLong()
            } else {
                inputDigits.toLong()
            }
        } catch (_: Exception) {
            0L
        }
    }

    fun formatInputAmount(): String {
        val cents = currentInputCents()
        return "%.2f".format(cents / 100.0)
    }

    fun handleConfirm() {
        val enteredCents = currentInputCents()
        if (enteredCents == saleCents) {
            errorText = null
            onFinished(ModuleResult.Continue, true)
        } else {
            errorText = "Entered amount does not match sale amount"
            onFinished(ModuleResult.EndCancel, false)
        }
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
                text = "Cloud2 Amount Confirmation",
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Sale amount: $$saleAmountText",
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Enter the amount being processed:",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.9f)
            )

            // Display of current input amount
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "$" + formatInputAmount(),
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            // Simple numeric keypad (0-9 and clear)
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val rows = listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9"),
                    listOf("C", "0", "✔")
                )
                rows.forEach { row ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        row.forEach { label ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(56.dp)
                                    .background(Color.White.copy(alpha = 0.1f))
                                    .clickable {
                                        when (label) {
                                            "C" -> {
                                                inputDigits = ""
                                                errorText = null
                                            }
                                            "✔" -> handleConfirm()
                                            else -> {
                                                // Append digit
                                                inputDigits += label
                                                errorText = null
                                            }
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    color = Color.White,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }

            errorText?.let { err ->
                Text(
                    text = err,
                    color = Color.Red,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(Modifier.height(8.dp))

            // OK and Cancel buttons side by side
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Button(
                    modifier = Modifier.weight(1f),
                    onClick = { handleConfirm() }
                ) {
                    Text("OK")
                }
                Button(
                    modifier = Modifier.weight(1f),
                    onClick = { onFinished(ModuleResult.EndCancel, false) }
                ) {
                    Text("Cancel")
                }
            }
        }
    }
}
