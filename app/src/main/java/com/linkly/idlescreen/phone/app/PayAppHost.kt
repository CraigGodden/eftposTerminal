package com.linkly.idlescreen.phone.app

import androidx.compose.runtime.Composable
import com.linkly.idlescreen.phone.PayApp.TransRec

/**
 * Abstraction for rendering the PayApp UI from the IdleScreen.
 * Idle depends on this interface instead of the concrete PayAppScreen
 * so different PayApp implementations or fakes can be plugged in.
 */
interface PayAppHost {
    @Composable
    fun PayAppSurface(
        transRec: TransRec,
        powerUpOnly: Boolean,
        isPowerUpComplete: Boolean,
        onFinished: () -> Unit,
        onEventComplete: () -> Unit
    )
}
