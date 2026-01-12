package com.linkly.idlescreen.phone.app

import androidx.compose.runtime.Composable
import com.linkly.idlescreen.phone.PayApp.TransRec
import com.linkly.idlescreen.phone.idle.IdlePayload

/**
 * Abstraction for rendering the PayApp UI from the IdleScreen.
 * Idle depends on this interface instead of the concrete PayAppScreen
 * so different PayApp implementations or fakes can be plugged in.
 */
interface PayAppHost {
    @Composable
    fun PayAppSurface(
        transRec: TransRec,
        payload: IdlePayload,
        powerUpOnly: Boolean,
        isPowerUpComplete: Boolean,
        onFinished: () -> Unit
    )
}
