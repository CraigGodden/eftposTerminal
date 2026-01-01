package com.linkly.idlescreen.phone.PayApp.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.linkly.idlescreen.phone.PayApp.TransRec
import com.linkly.idlescreen.phone.PayApp.NextStateResult
import com.linkly.idlescreen.phone.PayApp.PayState
import com.linkly.idlescreen.phone.plugin.GetCardButton

@Composable
fun GetCardScreen(
    transRec: TransRec,
    modifier: Modifier = Modifier,
    extraButtons: List<GetCardButton> = emptyList(),
): Pair<NextStateResult?, PayState?> {
    val fired = remember { mutableStateOf(false) }
    val cancelled = remember { mutableStateOf(false) }
    val amountText = "Amount: $" + "%.2f".format(transRec.tamounts.amount / 100.0)

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // New: plugin-provided buttons shown above the core Get Card text
        extraButtons.forEach { btn ->
            Button(onClick = {
                transRec.cardType = btn.cardType
                fired.value = true
            }) {
                Text(btn.label)
            }
            Spacer(Modifier.height(8.dp))
        }

        Text(
            text = "Get Card",
            style = MaterialTheme.typography.headlineSmall,
            color = Color.White
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = amountText,
            style = MaterialTheme.typography.bodyLarge,
            color = Color.White
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Please present or insert card.",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White
        )
        Spacer(Modifier.height(16.dp))

        // OK and Cancel on the same row
        Row(modifier = Modifier.padding(horizontal = 8.dp)) {
            Button(onClick = { fired.value = true }, modifier = Modifier.weight(1f)) {
                Text("OK")
            }
            Spacer(Modifier.height(0.dp))
            Button(onClick = { cancelled.value = true }, modifier = Modifier.weight(1f)) {
                Text("Cancel")
            }
        }

        // Card-type shortcut buttons under the main controls
        Spacer(Modifier.height(12.dp))
        Button(onClick = {
            transRec.cardType = "VISA"
            fired.value = true
        }) { Text("Visa Card") }

        Spacer(Modifier.height(8.dp))
        Button(onClick = {
            transRec.cardType = "AMEX"
            fired.value = true
        }) { Text("Amex Card") }

        Spacer(Modifier.height(8.dp))
        Button(onClick = {
            transRec.cardType = "MASTERCARD"
            fired.value = true
        }) { Text("Mastercard") }

        Spacer(Modifier.height(8.dp))
        Button(onClick = {
            transRec.cardType = "EFTPOS"
            fired.value = true
        }) { Text("Eftpos") }
    }

    return when {
        cancelled.value -> NextStateResult.STATE to PayState.CANCELLED
        fired.value     -> NextStateResult.NEXT to null
        else            -> null to null
    }
}
