package com.linkly.idlescreen.phone.PayApp

import androidx.compose.runtime.Composable

/**
 * Default implementation that simply delegates to the existing PayAppScreen.
 */
object DefaultPayAppHost : PayAppHost {
    @Composable
    override fun PayAppSurface(
        transRec: TransRec,
        powerUpOnly: Boolean,
        isPowerUpComplete: Boolean,
        onFinished: () -> Unit,
        onEventComplete: () -> Unit
    ) {
        PayAppScreen(
            onOk = { onFinished() },
            powerUpOnly = powerUpOnly,
            isPowerUpComplete = isPowerUpComplete,
            transRecParam = transRec,
            onEventComplete = onEventComplete
        )
    }
}