package com.linkly.idlescreen.phone.PayApp

import androidx.compose.runtime.Composable

/**
 * Default implementation that simply delegates to the existing PayAppScreen.
 */
object DefaultPayAppHost : PayAppHost {
    @Composable
    override fun PayAppSurface(
        transRec: TransRec,
        onFinished: () -> Unit,
        onEventComplete: () -> Unit
    ) {
        PayAppScreen(
            onOk = { onFinished() },
            transRecParam = transRec,
            onEventComplete = onEventComplete
        )
    }
}