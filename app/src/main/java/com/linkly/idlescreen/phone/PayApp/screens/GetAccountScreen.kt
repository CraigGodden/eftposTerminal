package com.linkly.idlescreen.phone.PayApp.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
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

@Composable
fun GetAccountScreen(
    transRec: TransRec,
    modifier: Modifier = Modifier
): Pair<NextStateResult?, PayState?> {
    val fired = remember { mutableStateOf(false) }
    val amountText = "Amount: $" + "%.2f".format(transRec.tamounts.amount / 100.0)

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Select Account",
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
            text = "Choose the account (e.g. Cheque, Savings, Credit).",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White
        )
        Spacer(Modifier.height(16.dp))
        Button(onClick = { fired.value = true }) { Text("OK") }
    }

    return if (fired.value) NextStateResult.NEXT to null else null to null
}
