package com.linkly.idlescreen.phone.PayApp.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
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

@Composable
fun BlankScreen(
    transRec: TransRec,
    modifier: Modifier = Modifier,
    isComplete: Boolean,
    title: String = "Starting up…"
): Pair<NextStateResult?, PayState?> {
    val shouldExitState = remember { mutableStateOf(false) }


    // Pretend delay for the startup screen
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
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = Color.White
        )
        Spacer(Modifier.height(24.dp))
    }

    return if (shouldExitState.value) {
        NextStateResult.NEXT to null
    } else {
        null to null
    }
}
