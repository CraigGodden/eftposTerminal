package com.linkly.idlescreen.phone.PayApp.flows

import android.util.Log
import com.linkly.idlescreen.phone.PayApp.PayScreen
import com.linkly.idlescreen.phone.PayApp.PayUiResult
import com.linkly.idlescreen.phone.PayApp.TransRec
import com.linkly.idlescreen.phone.app.softpos.ModuleUI
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

/**
 * Power-up flow state machine.
 *
 * Owns the control flow for PowerUp and delegates rendering + module UI interruptions
 * to PayAppController via the passed callbacks.
 */
internal class PowerUpFlow(
    private val appScope: CoroutineScope,
    private val setTransRec: (TransRec?) -> Unit,
    private val setScreen: (PayScreen) -> Unit,
    private val finishOverlay: () -> Unit,
    private val runModuleEventWithUi: suspend (resumeScreen: PayScreen, event: suspend () -> Unit) -> PayUiResult,
    private val showCompleteScreen: Boolean = false,
    private val completeScreenDelayMs: Long = 150,
) {
    private enum class Step {
        ShowPowerUp,
        RunPowerUpEvent,
        RunSystemReady,
        MarkCompleteAndAutoDismiss,
        Done,
    }

    suspend fun run() {
        val trans = TransRec()
        setTransRec(trans)

        var step = Step.ShowPowerUp
        var powerUpScreen = PayScreen.PowerUp(transRec = trans, isComplete = false)

        try {
            while (currentCoroutineContext().isActive) {
                when (step) {
                    Step.ShowPowerUp -> {
                        powerUpScreen = PayScreen.PowerUp(transRec = trans, isComplete = false)
                        setScreen(powerUpScreen)
                        step = Step.RunPowerUpEvent
                    }

                    Step.RunPowerUpEvent -> {
                        for (module in ModuleUI.modules_) {
                            if (!currentCoroutineContext().isActive) return

                            val r = runModuleEventWithUi(
                                powerUpScreen,
                                { module.PowerUpEvent() },
                            )
                            if (r == PayUiResult.Cancelled) {
                                finishOverlay()
                                return
                            }
                        }
                        step = Step.RunSystemReady
                    }

                    Step.RunSystemReady -> {
                        for (module in ModuleUI.modules_) {
                            if (!currentCoroutineContext().isActive) return

                            val r = runModuleEventWithUi(
                                powerUpScreen,
                                { module.onSystemReady() },
                            )
                            if (r == PayUiResult.Cancelled) {
                                finishOverlay()
                                return
                            }
                        }

                        // After system-ready, either show a brief "complete" state or close immediately.
                        step = if (showCompleteScreen) Step.MarkCompleteAndAutoDismiss else Step.Done
                    }

                    Step.MarkCompleteAndAutoDismiss -> {
                        val completeScreen = PayScreen.PowerUp(transRec = trans, isComplete = true)
                        setScreen(completeScreen)

                        // Optional pause to ensure the user sees the "complete" state.
                        if (completeScreenDelayMs > 0) delay(completeScreenDelayMs)

                        step = Step.Done
                    }

                    Step.Done -> {
                        finishOverlay()
                        return
                    }
                }
            }
        } catch (t: Throwable) {
            Log.e("PayAppController", "PowerUp flow crashed", t)
            finishOverlay()
        }
    }
}
