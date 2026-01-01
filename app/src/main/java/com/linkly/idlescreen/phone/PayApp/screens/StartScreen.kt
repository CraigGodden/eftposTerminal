package com.linkly.idlescreen.phone.PayApp.screens

import android.util.Log
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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

@Composable
fun StartScreen(
    transRec: TransRec,
    modifier: Modifier = Modifier,
    readyToEnd: Boolean = false
): Pair<NextStateResult?, PayState?> {
    val fired = remember { mutableStateOf(false) }
    val cancelled = remember { mutableStateOf(false) }
    val amountText = "Amount: $" + "%.2f".format(transRec.tamounts.amount / 100.0)

    val screenInstanceId = remember { System.identityHashCode(Any()) }

//    LaunchedEffect(Unit) {
//        Log.d("StartScreen", "ENTER screenInstance=$screenInstanceId transHash=${System.identityHashCode(transRec)}")
//    }
//    DisposableEffect(Unit) {
//        onDispose {
//            Log.d("StartScreen", "DISPOSE screenInstance=$screenInstanceId")
//        }
//    }

    LaunchedEffect(readyToEnd) {
        if (fired.value == false) {
            fired.value = true
            Log.d("StartScreen", "Firing Kill StartScreen for transaction:")
        }
    }
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Start",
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
            text = "Tap OK to begin the payment.",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White
        )
        Spacer(Modifier.height(16.dp))
        Button(onClick = { fired.value = true }) {
            Text("OK")
        }
        Spacer(Modifier.height(8.dp))
        Button(onClick = { cancelled.value = true }) {
            Text("Cancel")
        }
    }

    return when {
        cancelled.value -> NextStateResult.STATE to PayState.RESULT
        fired.value     -> NextStateResult.NEXT to PayState.GET_CARD
        else            -> null to null
    }
}
