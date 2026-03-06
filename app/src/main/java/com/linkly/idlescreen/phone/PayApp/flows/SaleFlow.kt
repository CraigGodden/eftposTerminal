package com.linkly.idlescreen.phone.PayApp.flows

import android.util.Log
import com.linkly.idlescreen.phone.PayApp.PayScreen
import com.linkly.idlescreen.phone.PayApp.PayUiEvent
import com.linkly.idlescreen.phone.PayApp.PayUiResult
import com.linkly.idlescreen.phone.PayApp.TransRec
import com.linkly.idlescreen.phone.plugin.BaseModule
import com.linkly.idlescreen.phone.plugin.ModuleEntryPoints
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.isActive

/**
 * Sale flow state machine.
 *
 * Each step is a handler, so customizing behavior is as simple as editing/adding a single step.
 */
internal class SaleFlow(
    private val appScope: CoroutineScope,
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
) {

    // --- Core machine types ---

    private enum class StepId {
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

    private data class Running(
        val transRec: TransRec,
        val step: StepId,
        val lastScreen: PayScreen? = null,
        val lastStepStartedAtMs: Long = 0L,
        val lastRetryableStep: StepId? = null,
    )

    private data class Ctx(
        val transRec: TransRec,
        val setScreen: (PayScreen) -> Unit,
        val finishOverlay: () -> Unit,
        val runEntryPointAcrossModulesWithUi: suspend (
            entryPoint: ModuleEntryPoints,
            transRec: TransRec,
            resumeScreen: PayScreen,
            block: suspend (BaseModule) -> Unit,
        ) -> PayUiResult,
        val showScreenAndAwaitResult: (PayScreen) -> CompletableDeferred<PayUiResult>,
        val screenFor: (StepId, TransRec) -> PayScreen?,
        val showAndMaybeAwait: suspend (StepId, Running) -> PayUiResult,
        val defaultNext: (StepId) -> StepId,
    )

    private sealed interface StepResult {
        data class Next(val next: StepId) : StepResult
        data object Finished : StepResult
        data object Cancelled : StepResult
    }

    private interface StepHandler {
        val id: StepId
        suspend fun run(ctx: Ctx, state: Running): StepResult
    }

    // --- Shared helpers ---

    private fun isRetryable(step: StepId): Boolean {
        return when (step) {
            StepId.GetCardEntryPoint,
            StepId.GetCardAwait,
            StepId.ProcessingAwait,
            StepId.HostMessageResponse -> true

            else -> false
        }
    }

    private fun defaultNext(step: StepId): StepId {
        return when (step) {
            StepId.TxnStart -> StepId.SaleEntryAwait
            StepId.SaleEntryAwait -> StepId.GetCardEntryPoint
            StepId.GetCardEntryPoint -> StepId.GetCardAwait
            StepId.GetCardAwait -> StepId.CardRead
            StepId.CardRead -> StepId.HostMessageSend
            StepId.HostMessageSend -> StepId.ProcessingAwait
            StepId.ProcessingAwait -> StepId.HostMessageResponse
            StepId.HostMessageResponse -> StepId.PrintingAwait
            StepId.PrintingAwait -> StepId.CompletedAwait
            StepId.CompletedAwait -> StepId.Done
            StepId.Done -> StepId.Done
        }
    }

    private fun shouldAwaitUi(step: StepId): Boolean {
        return when (step) {
            StepId.SaleEntryAwait,
            StepId.GetCardAwait,
            StepId.ProcessingAwait,
            StepId.PrintingAwait,
            StepId.CompletedAwait -> true

            else -> false
        }
    }

    private fun screenFor(step: StepId, transRec: TransRec): PayScreen? {
        return when (step) {
            StepId.TxnStart,
            StepId.SaleEntryAwait -> PayScreen.SaleEntry(transRec = transRec)

            StepId.GetCardEntryPoint,
            StepId.GetCardAwait -> PayScreen.GetCard(transRec = transRec)

            StepId.CardRead -> PayScreen.Processing(transRec = transRec, step = "afterCardRead")

            StepId.HostMessageSend,
            StepId.ProcessingAwait,
            StepId.HostMessageResponse -> PayScreen.Processing(transRec = transRec, step = "processing")

            StepId.PrintingAwait -> PayScreen.Printing(transRec = transRec)
            StepId.CompletedAwait -> PayScreen.Completed(transRec = transRec)

            StepId.Done -> null
        }
    }

    private suspend fun showAndMaybeAwait(step: StepId, ctx: Ctx, state: Running): PayUiResult {
        val screen = ctx.screenFor(step, state.transRec) ?: return PayUiResult.Completed
        ctx.setScreen(screen)
        return if (shouldAwaitUi(step)) ctx.showScreenAndAwaitResult(screen).await() else PayUiResult.Completed
    }

    // --- Step implementations (customize per-step here) ---

    private object TxnStartStep : StepHandler {
        override val id: StepId = StepId.TxnStart

        override suspend fun run(ctx: Ctx, state: Running): StepResult {
            val screen = ctx.screenFor(id, state.transRec) ?: return StepResult.Finished
            ctx.setScreen(screen)

            val r = ctx.runEntryPointAcrossModulesWithUi(
                ModuleEntryPoints.OnTxnStart,
                state.transRec,
                screen,
            ) { m -> m.onTxnStart(state.transRec) }

            if (r == PayUiResult.Cancelled) return StepResult.Cancelled
            return StepResult.Next(ctx.defaultNext(id))
        }
    }

    private object SaleEntryAwaitStep : StepHandler {
        override val id: StepId = StepId.SaleEntryAwait

        override suspend fun run(ctx: Ctx, state: Running): StepResult {
            val r = ctx.showAndMaybeAwait(id, state)
            if (r == PayUiResult.Cancelled) return StepResult.Cancelled
            return StepResult.Next(ctx.defaultNext(id))
        }
    }

    private object GetCardEntryPointStep : StepHandler {
        override val id: StepId = StepId.GetCardEntryPoint

        override suspend fun run(ctx: Ctx, state: Running): StepResult {
            val screen = ctx.screenFor(id, state.transRec) ?: return StepResult.Finished
            ctx.setScreen(screen)

            val r = ctx.runEntryPointAcrossModulesWithUi(
                ModuleEntryPoints.OnGetCard,
                state.transRec,
                screen,
            ) { m -> m.onGetCard(state.transRec) }

            if (r == PayUiResult.Cancelled) return StepResult.Cancelled
            return StepResult.Next(ctx.defaultNext(id))
        }
    }

    private object GetCardAwaitStep : StepHandler {
        override val id: StepId = StepId.GetCardAwait

        override suspend fun run(ctx: Ctx, state: Running): StepResult {
            val r = ctx.showAndMaybeAwait(id, state)
            if (r == PayUiResult.Cancelled) return StepResult.Cancelled
            return StepResult.Next(ctx.defaultNext(id))
        }
    }

    private object CardReadStep : StepHandler {
        override val id: StepId = StepId.CardRead

        override suspend fun run(ctx: Ctx, state: Running): StepResult {
            val screen = ctx.screenFor(id, state.transRec) ?: return StepResult.Finished
            ctx.setScreen(screen)

            val r = ctx.runEntryPointAcrossModulesWithUi(
                ModuleEntryPoints.OnCardRead,
                state.transRec,
                screen,
            ) { m -> m.onCardRead(state.transRec) }

            if (r == PayUiResult.Cancelled) return StepResult.Cancelled
            return StepResult.Next(ctx.defaultNext(id))
        }
    }

    private object HostMessageSendStep : StepHandler {
        override val id: StepId = StepId.HostMessageSend

        override suspend fun run(ctx: Ctx, state: Running): StepResult {
            val screen = ctx.screenFor(id, state.transRec) ?: return StepResult.Finished
            ctx.setScreen(screen)

            val r = ctx.runEntryPointAcrossModulesWithUi(
                ModuleEntryPoints.OnHostMessageSend,
                state.transRec,
                screen,
            ) { m -> m.onHostMessageSend(state.transRec) }

            if (r == PayUiResult.Cancelled) return StepResult.Cancelled
            return StepResult.Next(ctx.defaultNext(id))
        }
    }

    private object ProcessingAwaitStep : StepHandler {
        override val id: StepId = StepId.ProcessingAwait

        override suspend fun run(ctx: Ctx, state: Running): StepResult {
            val r = ctx.showAndMaybeAwait(id, state)
            if (r == PayUiResult.Cancelled) return StepResult.Cancelled
            return StepResult.Next(ctx.defaultNext(id))
        }
    }

    private object HostMessageResponseStep : StepHandler {
        override val id: StepId = StepId.HostMessageResponse

        override suspend fun run(ctx: Ctx, state: Running): StepResult {
            val screen = ctx.screenFor(id, state.transRec) ?: return StepResult.Finished
            ctx.setScreen(screen)

            val r = ctx.runEntryPointAcrossModulesWithUi(
                ModuleEntryPoints.OnHostMessageResponse,
                state.transRec,
                screen,
            ) { m -> m.onHostMessageResponse(state.transRec) }

            if (r == PayUiResult.Cancelled) return StepResult.Cancelled
            return StepResult.Next(ctx.defaultNext(id))
        }
    }

    private object PrintingAwaitStep : StepHandler {
        override val id: StepId = StepId.PrintingAwait

        override suspend fun run(ctx: Ctx, state: Running): StepResult {
            val r = ctx.showAndMaybeAwait(id, state)
            if (r == PayUiResult.Cancelled) return StepResult.Cancelled
            return StepResult.Next(ctx.defaultNext(id))
        }
    }

    private object CompletedAwaitStep : StepHandler {
        override val id: StepId = StepId.CompletedAwait

        override suspend fun run(ctx: Ctx, state: Running): StepResult {
            val r = ctx.showAndMaybeAwait(id, state)
            if (r == PayUiResult.Cancelled) return StepResult.Cancelled
            return StepResult.Next(ctx.defaultNext(id))
        }
    }

    private object DoneStep : StepHandler {
        override val id: StepId = StepId.Done

        override suspend fun run(ctx: Ctx, state: Running): StepResult {
            return StepResult.Finished
        }
    }

    private fun handlerFor(step: StepId): StepHandler {
        return when (step) {
            StepId.TxnStart -> TxnStartStep
            StepId.SaleEntryAwait -> SaleEntryAwaitStep
            StepId.GetCardEntryPoint -> GetCardEntryPointStep
            StepId.GetCardAwait -> GetCardAwaitStep
            StepId.CardRead -> CardReadStep
            StepId.HostMessageSend -> HostMessageSendStep
            StepId.ProcessingAwait -> ProcessingAwaitStep
            StepId.HostMessageResponse -> HostMessageResponseStep
            StepId.PrintingAwait -> PrintingAwaitStep
            StepId.CompletedAwait -> CompletedAwaitStep
            StepId.Done -> DoneStep
        }
    }

    // --- Public runner ---

    suspend fun run(transRec: TransRec) {
        setTransRec(transRec)

        lateinit var ctxRef: Ctx
        ctxRef = Ctx(
            transRec = transRec,
            setScreen = setScreen,
            finishOverlay = finishOverlay,
            runEntryPointAcrossModulesWithUi = runEntryPointAcrossModulesWithUi,
            showScreenAndAwaitResult = showScreenAndAwaitResult,
            screenFor = { step, tr -> screenFor(step, tr) },
            showAndMaybeAwait = { step, running -> showAndMaybeAwait(step, ctxRef, running) },
            defaultNext = { step -> defaultNext(step) },
        )

        var state = Running(
            transRec = transRec,
            step = StepId.TxnStart,
            lastStepStartedAtMs = System.currentTimeMillis(),
        )

        try {
            while (currentCoroutineContext().isActive) {
                val retryReason = consumePendingRetryReason()
                if (retryReason != null) {
                    val target = state.lastRetryableStep
                    if (target != null) {
                        Log.d("PayAppController", "Retry requested ($retryReason). Jumping back to $target")
                        state = state.copy(step = target)
                    } else {
                        Log.d("PayAppController", "Retry requested ($retryReason) but no retryable step recorded; ignoring")
                    }
                }

                if (state.step == StepId.Done) {
                    finishOverlay()
                    return
                }

                state = state.copy(
                    lastStepStartedAtMs = System.currentTimeMillis(),
                    lastRetryableStep = if (isRetryable(state.step)) state.step else state.lastRetryableStep,
                )

                val handler = handlerFor(state.step)
                when (val r = handler.run(ctxRef, state)) {
                    StepResult.Cancelled -> {
                        finishOverlay()
                        return
                    }

                    StepResult.Finished -> {
                        finishOverlay()
                        return
                    }

                    is StepResult.Next -> {
                        state = state.copy(step = r.next)
                    }
                }
            }
        } catch (t: Throwable) {
            Log.e("PayAppController", "Sale flow crashed", t)
            finishOverlay()
        }
    }

    /** Sale flow currently ignores explicit UI events; retry is signaled via [consumePendingRetryReason]. */
    fun onUiEvent(event: PayUiEvent) {
        // placeholder if we later want to handle sale-specific UI events.
    }
}
