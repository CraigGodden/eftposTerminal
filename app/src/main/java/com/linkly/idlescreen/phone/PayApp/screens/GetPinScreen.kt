package com.linkly.idlescreen.phone.PayApp.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.linkly.idlescreen.phone.PayApp.TransRec
import com.linkly.idlescreen.phone.PayApp.NextStateResult
import com.linkly.idlescreen.phone.PayApp.PayState
import com.linkly.idlescreen.phone.plugin.BaseModule
import com.linkly.idlescreen.phone.plugin.PayAppInterface

@Composable
fun GetPinScreen(
    transRec: TransRec,
    modules: List<BaseModule>,
    modifier: Modifier = Modifier
): Pair<NextStateResult?, PayState?> {
    var fired by remember { mutableStateOf(false) }
    val amountText = "Amount: $" + "%.2f".format(transRec.tamounts.amount / 100.0)

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Enter PIN",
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
            text = "Customer enters PIN on the PIN pad.",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White
        )
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = {
                // Before leaving the PIN screen, notify all modules that
                // the PIN has been entered.
                modules.forEach { module ->
                    val engine = module
                    if (!engine.moduleEnabled) return@forEach
                    engine.onPinEntered(transRec)
                }
                fired = true
            }
        ) {
            Text("OK")
        }
    }

    // When OK is pressed, we signal NEXT so the PayApp flow advances
    // to the PROCESSING state.
    return if (fired) NextStateResult.NEXT to null else null to null
}
