package com.linkly.idlescreen.phone.app

import androidx.compose.runtime.Composable
import com.linkly.idlescreen.phone.PayApp.TransRec
import com.linkly.idlescreen.phone.PayApp.PayAppScreen
import com.linkly.idlescreen.phone.idle.IdlePayload

/**
 * Default implementation that simply delegates to the existing PayAppScreen.
 */
object DefaultPayAppHost : PayAppHost {
    @Composable
    override fun PayAppSurface(
        transRec: TransRec,
        payload: IdlePayload,
        powerUpOnly: Boolean,
        isPowerUpComplete: Boolean,
        onFinished: () -> Unit
    ) {
        PayAppScreen(
            onOk = { onFinished() },
            payload = payload,
            powerUpOnly = powerUpOnly,
            isPowerUpComplete = isPowerUpComplete,
            transRecParam = transRec
        )
    }
}

