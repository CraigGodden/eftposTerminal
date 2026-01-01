package com.linkly.idlescreen.phone.PayApp.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.linkly.idlescreen.phone.PayApp.NextStateResult
import com.linkly.idlescreen.phone.PayApp.PayState
import com.linkly.idlescreen.phone.PayApp.TransRec
import kotlinx.coroutines.delay

@Composable
fun ResultScreen(
    transRec: TransRec,
    modifier: Modifier = Modifier,
    onExit: () -> Unit = {}
): Pair<NextStateResult?, PayState?> {
    val fired = remember { mutableStateOf(false) }
    val amountText = "Amount: $" + "%.2f".format(transRec.tamounts.amount / 100.0)

    val resultText = when {
        transRec.approved -> "Approved"
        transRec.cancelled -> "Cancelled"
        transRec.declined -> "Declined"
        else -> "Cancelled"
    }

    LaunchedEffect(Unit) {
        delay(3000L)
        fired.value = true
        onExit()
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Result",
            style = MaterialTheme.typography.headlineSmall,
            color = Color.White
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = resultText,
            style = MaterialTheme.typography.bodyLarge,
            color = Color.White
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = amountText,
            style = MaterialTheme.typography.bodyLarge,
            color = Color.White
        )
        Spacer(Modifier.height(16.dp))
        Button(onClick = {
            onExit()
            fired.value = true
        }) { Text("OK") }
    }

    return if (fired.value) NextStateResult.NEXT to null else null to null
}
