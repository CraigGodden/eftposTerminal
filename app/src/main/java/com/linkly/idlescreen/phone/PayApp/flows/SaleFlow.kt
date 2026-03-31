package com.linkly.idlescreen.phone.PayApp.flows

import android.util.Log
import com.linkly.idlescreen.phone.PayApp.PayScreen
import com.linkly.idlescreen.phone.PayApp.PayUiResult
import com.linkly.idlescreen.phone.PayApp.TransRec
import com.linkly.idlescreen.phone.plugin.BaseModule
import com.linkly.idlescreen.phone.plugin.ModuleEntryPoints
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.isActive

/**
 * Sale flow state machine (state-driven).
 *
 */
internal class SaleFlow(
    private val setTransRec: (TransRec?) -> Unit,
    private val setScreen: (PayScreen) -> Unit,
    private val finishOverlay: () -> Unit,
    private val runEntryPointAcrossModulesWithUi: suspend (
        entryPoint: ModuleEntryPoints,
        transRec: TransRec,
        resumeScreen: PayScreen,
        block: suspend (BaseModule) -> Unit,
    ) -> PayUiResult,
    private val showScreenAndAwaitResult: (PayScreen) -> CompletableDeferred<PayUiResult>,
    private val consumePendingRetryReason: () -> String?,
    private val runPayAppReturnAcrossModulesWithUi: suspend (transRec: TransRec, resumeScreen: PayScreen) -> PayUiResult,
) {

    private enum class Step {
        TxnStart,
        SaleEntryAwait,
        GetCardEntryPoint,
        GetCardAwait,
        CardRead,
        HostMessageSend,
        ProcessingAwait,
        HostMessageResponse,
        PrintingAwait,
        CompletedAwait,
        Done,
    }

    private fun isRetryable(step: Step): Boolean {
        return when (step) {
            Step.GetCardEntryPoint,
            Step.GetCardAwait,
            Step.ProcessingAwait,
            Step.HostMessageResponse -> true

            else -> false
        }
    }

    private fun shouldAwait(step: Step): Boolean {
        return when (step) {
            Step.SaleEntryAwait,
            Step.GetCardAwait,
            Step.ProcessingAwait,
            Step.PrintingAwait,
            Step.CompletedAwait -> true

            else -> false
        }
    }

    private suspend fun showAndMaybeAwait(step: Step, screen: PayScreen): PayUiResult {
        setScreen(screen)
        return if (shouldAwait(step)) showScreenAndAwaitResult(screen).await() else PayUiResult.Completed
    }

    suspend fun run(transRec: TransRec) {
        setTransRec(transRec)

        var step = Step.TxnStart
        var lastRetryableStep: Step? = null

        try {
            while (currentCoroutineContext().isActive) {
                // Retry: UI sets a reason, controller exposes it via consumePendingRetryReason().
                val retryReason = consumePendingRetryReason()
                if (retryReason != null) {
                    val target = lastRetryableStep
                    if (target != null) {
                        Log.d("PayAppController", "Retry requested ($retryReason). Jumping back to $target")
                        step = target
                    } else {
                        Log.d("PayAppController", "Retry requested ($retryReason) but no retryable step recorded; ignoring")
                    }
                }

                if (step == Step.Done) {
                    // Give modules a chance to react just before we return to idle.
                    // They can show screens via ModuleUI and we'll display them using the controller's UI runner.
                    val resumeScreen = PayScreen.Completed(transRec = transRec)
                    val r = runPayAppReturnAcrossModulesWithUi(transRec, resumeScreen)
                    if (r == PayUiResult.Cancelled) {
                        finishOverlay()
                        return
                    }

                    finishOverlay()
                    return
                }

                if (isRetryable(step)) lastRetryableStep = step

                // Each step returns the next step explicitly.
                step = when (step) {
                    Step.TxnStart -> {
                        val screen = PayScreen.SaleEntry(transRec = transRec)
                        setScreen(screen)

                        val r = runEntryPointAcrossModulesWithUi(
                            ModuleEntryPoints.OnTxnStart,
                            transRec,
                            screen,
                        ) { m -> m.onTxnStart(transRec) }

                        if (r == PayUiResult.Cancelled) {
                            finishOverlay(); return
                        }

                        Step.SaleEntryAwait
                    }

                    Step.SaleEntryAwait -> {
                        val screen = PayScreen.SaleEntry(transRec = transRec)
                        val r = showAndMaybeAwait(step, screen)
                        if (r == PayUiResult.Cancelled) {
                            finishOverlay(); return
                        }
                        Step.GetCardEntryPoint
                    }

                    Step.GetCardEntryPoint -> {
                        val screen = PayScreen.GetCard(transRec = transRec)
                        setScreen(screen)

                        val r = runEntryPointAcrossModulesWithUi(
                            ModuleEntryPoints.OnGetCard,
                            transRec,
                            screen,
                        ) { m -> m.onGetCard(transRec) }

                        if (r == PayUiResult.Cancelled) {
                            finishOverlay(); return
                        }

                        Step.GetCardAwait
                    }

                    Step.GetCardAwait -> {
                        val screen = PayScreen.GetCard(transRec = transRec)
                        val r = showAndMaybeAwait(step, screen)
                        if (r == PayUiResult.Cancelled) {
                            finishOverlay(); return
                        }
                        Step.CardRead
                    }

                    Step.CardRead -> {
                        val screen = PayScreen.Processing(transRec = transRec, step = "afterCardRead")
                        setScreen(screen)

                        val r = runEntryPointAcrossModulesWithUi(
                            ModuleEntryPoints.OnCardRead,
                            transRec,
                            screen,
                        ) { m -> m.onCardRead(transRec) }

                        if (r == PayUiResult.Cancelled) {
                            finishOverlay(); return
                        }

                        Step.HostMessageSend
                    }

                    Step.HostMessageSend -> {
                        val screen = PayScreen.Processing(transRec = transRec, step = "processing")
                        setScreen(screen)

                        val r = runEntryPointAcrossModulesWithUi(
                            ModuleEntryPoints.OnHostMessageSend,
                            transRec,
                            screen,
                        ) { m -> m.onHostMessageSend(transRec) }

                        if (r == PayUiResult.Cancelled) {
                            finishOverlay(); return
                        }

                        Step.ProcessingAwait
                    }

                    Step.ProcessingAwait -> {
                        val screen = PayScreen.Processing(transRec = transRec, step = "processing")
                        val r = showAndMaybeAwait(step, screen)
                        if (r == PayUiResult.Cancelled) {
                            finishOverlay(); return
                        }
                        Step.HostMessageResponse
                    }

                    Step.HostMessageResponse -> {
                        val screen = PayScreen.Processing(transRec = transRec, step = "processing")
                        setScreen(screen)

                        val r = runEntryPointAcrossModulesWithUi(
                            ModuleEntryPoints.OnHostMessageResponse,
                            transRec,
                            screen,
                        ) { m -> m.onHostMessageResponse(transRec) }

                        if (r == PayUiResult.Cancelled) {
                            finishOverlay(); return
                        }

                        Step.PrintingAwait
                    }

                    Step.PrintingAwait -> {
                        val screen = PayScreen.Printing(transRec = transRec)
                        val r = showAndMaybeAwait(step, screen)
                        if (r == PayUiResult.Cancelled) {
                            finishOverlay(); return
                        }
                        Step.CompletedAwait
                    }

                    Step.CompletedAwait -> {
                        val screen = PayScreen.Completed(transRec = transRec)
                        val r = showAndMaybeAwait(step, screen)
                        if (r == PayUiResult.Cancelled) {
                            finishOverlay(); return
                        }
                        Step.Done
                    }

                    Step.Done -> Step.Done
                }
            }
        } catch (t: Throwable) {
            Log.e("PayAppController", "Sale flow crashed", t)
            finishOverlay()
        }
    }
}
