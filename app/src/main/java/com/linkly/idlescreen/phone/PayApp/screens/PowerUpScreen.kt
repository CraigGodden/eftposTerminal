package com.linkly.idlescreen.phone.PayApp.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.linkly.idlescreen.phone.PayApp.NextStateResult
import com.linkly.idlescreen.phone.PayApp.PayState
import com.linkly.idlescreen.phone.PayApp.TransRec
import kotlinx.coroutines.delay

/**
 * Simple power-up splash: shows while PayApp is running its power-up flow.
 * When told that power-up is complete, returns STATE->END so the host can
 * exit back to Idle.
 */
@Composable
fun PowerUpScreen(
    transRec: TransRec,
    modifier: Modifier = Modifier,
    isComplete: Boolean
): Pair<NextStateResult?, PayState?> {
    val shouldExitState = remember { mutableStateOf(false) }

    // Once isComplete becomes true, wait 3 seconds before signalling END.
    LaunchedEffect(isComplete) {
        if (isComplete) {
            shouldExitState.value = true
        } else {
            shouldExitState.value = false
        }
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Starting up…",
            style = MaterialTheme.typography.headlineSmall,
            color = Color.White
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = "Initialising modules.",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White
        )
        Spacer(Modifier.height(24.dp))
        if (!isComplete) {
            CircularProgressIndicator(color = Color.White)
        } else {
            Text(
                text = "Complete",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White
            )
        }
    }

    return if (shouldExitState.value) {
        // When power-up is done and the delay has elapsed, tell PayApp to go straight to END
        NextStateResult.STATE to PayState.END
    } else {
        null to null
    }
}
