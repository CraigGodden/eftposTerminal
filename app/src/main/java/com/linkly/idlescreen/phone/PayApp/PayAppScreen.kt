package com.linkly.idlescreen.phone.PayApp

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.linkly.idlescreen.phone.PayApp.plugin.GetCardButton
import com.linkly.idlescreen.phone.PayApp.plugin.PayAppModule
import com.linkly.idlescreen.phone.PayApp.plugin.PayAppModuleRegistry
import com.linkly.idlescreen.phone.PayApp.plugin.PluginEntryPoints
import com.linkly.idlescreen.phone.PayApp.plugin.PluginManager
import com.linkly.idlescreen.phone.PayApp.plugin.PluginResult
import com.linkly.idlescreen.phone.PayApp.screens.*
import com.linkly.idlescreen.phone.idle.IdlePayload

@Composable
fun PayAppScreen(onOk: () -> Unit, payload: IdlePayload? = null, powerUpOnly: Boolean = false, isPowerUpComplete: Boolean = false) {
    val transRec = remember { TransRec().apply { tamounts.amount = 4120 } }

    // Modules are created and registered once via PayAppModuleRegistry in IdleRenderer.
    // Here, just reference the already-created list from the registry to avoid
    // constructing new module instances on each PayAppScreen usage.
    val modules: List<PayAppModule> = remember {
        val modulesList = PayAppModuleRegistry.modules
        modulesList
    }

    // Global plugin UI state: one fullscreen or one popup displayed at a time
    var currentPluginFullScreenModule by remember { mutableStateOf<PayAppModule?>(null) }
    var currentPluginPopupModule by remember { mutableStateOf<PayAppModule?>(null) }

    // Instead of a single active full-screen module, maintain a queue so
    // multiple modules can show consecutive screens for the same event.
    var fullScreenQueue by remember { mutableStateOf<List<PayAppModule>>(emptyList()) }
    var popupQueue by remember { mutableStateOf<List<PayAppModule>>(emptyList()) }

    // Track which plugin entry points have already run for a given PayState in this visit.
    // This avoids ad-hoc per-state flags like selectAccountPluginsRun/pinEntryPluginsRun.
    var pluginsRunByState by remember {
        mutableStateOf<Map<PayState, Set<PluginEntryPoints>>>(emptyMap())
    }
    // Track the next state that plugins requested for each PayState via runPlugins.
    var pluginNextStateByState by remember {
        mutableStateOf<Map<PayState, PayState>>(emptyMap())
    }

    fun hasRunPluginsFor(state: PayState, entryPoint: PluginEntryPoints): Boolean {
        return pluginsRunByState[state]?.contains(entryPoint) == true
    }

    fun markPluginsRunFor(state: PayState, entryPoint: PluginEntryPoints) {
        val existing = pluginsRunByState[state] ?: emptySet()
        pluginsRunByState = pluginsRunByState.toMutableMap().apply {
            this[state] = existing + entryPoint
        }
    }

    fun resetPluginsRunFor(state: PayState) {
        if (pluginsRunByState.containsKey(state)) {
            pluginsRunByState = pluginsRunByState - state
        }
        if (pluginNextStateByState.containsKey(state)) {
            pluginNextStateByState = pluginNextStateByState - state
        }
    }

    LaunchedEffect(Unit) {
        //modules.forEach { it.onSaleCreated(transRec) }
    }

    var currentState by remember { mutableStateOf(if (powerUpOnly) PayState.POWER_UP else PayState.START) }
    var previousState by remember { mutableStateOf<PayState?>(null) }
    var hasDispatchedPowerUp by remember { mutableStateOf(false) }

    // Ensure the TransRec always reflects the currently active PayState
    LaunchedEffect(currentState) {
        transRec.currentState = currentState
        // When we leave POWER_UP into END during the boot session, treat
        // that as completion so future PAY launches are normal sales.
        if (currentState == PayState.END && powerUpOnly) {
            hasDispatchedPowerUp = true
        }
    }

    fun clearPluginUi() {
        fullScreenQueue = emptyList()
        popupQueue = emptyList()
        currentPluginFullScreenModule = null
        currentPluginPopupModule = null
    }

    fun advanceFullScreenQueue(result: PluginResult) {
        val oldQueue = fullScreenQueue
        val currentModule = oldQueue.firstOrNull()
        // Reset this module's UI intent so it doesn't keep grabbing screens
        currentModule?.enginePlugin?.apply {
            wantsFullScreenUi = false
            wantsPopupUi = false
        }

        val remaining = oldQueue.drop(1)
        fullScreenQueue = remaining
        currentPluginFullScreenModule = remaining.firstOrNull()

        if (remaining.isEmpty()) {
            // If a plugin has requested an explicit next state via TransRec,
            // honor that first; otherwise fall back to PluginResult mapping.
            val hint = transRec.requestedNextState
            if (hint != null) {
                transRec.requestedNextState = null
                currentState = hint
            } else {
                currentState = when (result) {
                    PluginResult.End -> { transRec.markApproved(); PayState.RESULT }
                    PluginResult.EndCancel -> { transRec.markCancelled(); PayState.RESULT }
                    PluginResult.Error -> { transRec.markDeclined(); PayState.RESULT }
                    PluginResult.Continue ->
                        when (currentState) {
                            // Full-screen UI for this event-only state should
                            // advance to GET_ACCOUNT when it returns Continue.
                            PayState.AFTER_CARD_READ -> PayState.GET_ACCOUNT
                            else -> currentState
                        }
                }
            }
        }
    }

    fun advancePopupQueue() {
        val oldQueue = popupQueue
        val currentModule = oldQueue.firstOrNull()
        // Reset this module's UI intent for popups as well
        currentModule?.enginePlugin?.apply {
            wantsFullScreenUi = false
            wantsPopupUi = false
        }

        val remaining = oldQueue.drop(1)
        popupQueue = remaining
        currentPluginPopupModule = remaining.firstOrNull()
        // When empty, fall back to normal screen for currentState
    }

    // Helper that modules can use in any event: set wantsFullScreenUi/wantsPopupUi inside
    // their engine hook, then call this entry-based helper to choose what to display.
    fun selectPluginUiForEvent(entryPoint: PluginEntryPoints) {
        fullScreenQueue = emptyList()
        popupQueue = emptyList()
        currentPluginFullScreenModule = null
        currentPluginPopupModule = null

        val fullCandidates = mutableListOf<PayAppModule>()
        val popupCandidates = mutableListOf<PayAppModule>()

        for (module in modules) {
            val hasFull = module::class.java.declaredMethods.any { method ->
                method.name == "FullScreenDisplay" &&
                        method.declaringClass != PayAppModule::class.java
            }
            val hasPopup = module::class.java.declaredMethods.any { method ->
                method.name == "GetCardOverlay" &&
                        method.declaringClass != PayAppModule::class.java
            }

            if (hasFull && module.shouldShowFullScreen(transRec)) {
                fullCandidates += module
            }
            if (hasPopup && module.shouldShowGetCardOverlay(transRec)) {
                popupCandidates += module
            }
        }

        fullScreenQueue = fullCandidates
        popupQueue = popupCandidates
        currentPluginFullScreenModule = fullScreenQueue.firstOrNull()
        if (currentPluginFullScreenModule == null) {
            currentPluginPopupModule = popupQueue.firstOrNull()
        }
    }

    /**
     * Generic helper: run the given plugin entry point on all engine plugins and
     * convert the resulting PluginResult into a PayState, allowing plugins to
     * optionally set transRec.requestedNextState as a hint.
     */
    fun runPlugins(entryPoint: PluginEntryPoints, defaultNext: PayState): PayState {
        var nextState = defaultNext

        for (module in modules) {
            val engine = module.enginePlugin ?: continue
            val result = when (entryPoint) {
                // Per-sale entry points we care about in the payment flow
                PluginEntryPoints.OnTxnStart              -> engine.onTxnStart(transRec)
                PluginEntryPoints.OnCardRead              -> engine.onCardRead(transRec)
                PluginEntryPoints.OnSelectAccount         -> engine.onSelectAccount(transRec)
                PluginEntryPoints.OnPinEntry              -> engine.onPinEntry(transRec)
                PluginEntryPoints.OnProcessing            -> engine.onProcessing(transRec)
                PluginEntryPoints.OnTxnComplete           -> engine.onTxnComplete(transRec)

                // All other entry points are dispatched from the engine/idle host
                // via PluginManager and do not need PayAppScreen involvement.
                else -> PluginResult.Continue
            }

            // If a plugin has set an explicit next state, honor that and stop.
            val hint = transRec.requestedNextState
            if (hint != null) {
                transRec.requestedNextState = null
                nextState = hint
                break
            }

            nextState = when (result) {
                PluginResult.End       -> { transRec.markApproved(); PayState.RESULT }
                PluginResult.EndCancel -> { transRec.markCancelled(); PayState.RESULT }
                PluginResult.Error     -> { transRec.markDeclined(); PayState.RESULT }
                PluginResult.Continue  -> defaultNext
            }

            if (nextState != defaultNext) break
        }

        return nextState
    }

    // Map each PayState to the PluginEntryPoints that should be considered at that state.
    fun entryPointsForState(state: PayState): List<PluginEntryPoints> = when (state) {
        PayState.POWER_UP          -> emptyList() // POWER_UP uses onPowerUp + UI flags only
        PayState.START             -> listOf(PluginEntryPoints.OnTxnStart)
        PayState.GET_CARD          -> listOf(PluginEntryPoints.OnGetCard)
        PayState.AFTER_CARD_READ   -> listOf(PluginEntryPoints.OnCardRead)
        PayState.GET_ACCOUNT       -> listOf(PluginEntryPoints.OnSelectAccount)
        PayState.GET_PIN           -> listOf(PluginEntryPoints.OnPinEntry)
        PayState.PROCESSING        -> listOf(PluginEntryPoints.OnProcessing)
        PayState.PRINTING          -> emptyList()
        PayState.RESULT            -> emptyList()
        PayState.END               -> listOf(PluginEntryPoints.OnTxnComplete)
    }

    // Fire all plugin entry points associated with the current state once per visit,
    // and let them request fullscreen/popup UI.
    fun runStatePluginsOnce(state: PayState) {
        for (entry in entryPointsForState(state)) {
            if (!hasRunPluginsFor(state, entry)) {
                val nextFromPlugins = runPlugins(entry, state)
                pluginNextStateByState = pluginNextStateByState.toMutableMap().apply {
                    this[state] = nextFromPlugins
                }
                selectPluginUiForEvent(entry)
                markPluginsRunFor(state, entry)
            }
        }
        // Do NOT reset here; we reset when the state actually changes
    }

    // Helper to apply a transition from a page
    fun applyTransition(result: NextStateResult?, target: PayState?, defaultNext: PayState) {
        if (result == null) return
        val oldState = currentState
        previousState = currentState
        currentState = when (result) {
            NextStateResult.STATE -> target ?: defaultNext
            NextStateResult.NEXT -> defaultNext
        }
        if (currentState != oldState) {
            resetPluginsRunFor(oldState)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF121212))
    ) {
        Column(Modifier.fillMaxSize()) {
            // Top bar shown on every Pay screen
            PayTopBar(
                canGoBack = previousState != null && !powerUpOnly,
                onBack = {
                    if (!powerUpOnly) {
                        previousState?.let { prev ->
                            val tmp = currentState
                            currentState = prev
                            previousState = if (prev == PayState.START) null else tmp
                            resetPluginsRunFor(tmp)
                        }
                    }
                },
                onCancel = {
                    if (!powerUpOnly) {
                        transRec.markCancelled()
                        val oldState = currentState
                        previousState = currentState
                        currentState = PayState.RESULT
                        resetPluginsRunFor(oldState)
                    } else {
                        // In power-up-only mode, cancel should just exit back to idle
                        onOk()
                    }
                }
            )

            Box(
                modifier = Modifier
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                when {
                    currentPluginFullScreenModule != null -> {
                        val module = currentPluginFullScreenModule!!
                        module.FullScreenDisplay(
                            transRec = transRec,
                            modifier = Modifier.fillMaxSize(),
                            onFinished = { result ->
                                when (currentState) {
                                    PayState.START           -> markPluginsRunFor(PayState.START,           PluginEntryPoints.OnTxnStart)
                                    PayState.GET_CARD        -> markPluginsRunFor(PayState.GET_CARD,        PluginEntryPoints.OnGetCard)
                                    PayState.AFTER_CARD_READ -> markPluginsRunFor(PayState.AFTER_CARD_READ, PluginEntryPoints.OnCardRead)
                                    PayState.GET_ACCOUNT     -> markPluginsRunFor(PayState.GET_ACCOUNT,     PluginEntryPoints.OnSelectAccount)
                                    PayState.GET_PIN         -> markPluginsRunFor(PayState.GET_PIN,         PluginEntryPoints.OnPinEntry)
                                    PayState.PROCESSING      -> markPluginsRunFor(PayState.PROCESSING,      PluginEntryPoints.OnProcessing)
                                    PayState.PRINTING        -> markPluginsRunFor(PayState.PRINTING,        PluginEntryPoints.OnPrePrint)
                                    PayState.END             -> markPluginsRunFor(PayState.END,             PluginEntryPoints.OnTxnComplete)
                                    else -> Unit
                                }
                                advanceFullScreenQueue(result)
                            }
                        )
                    }

                    currentPluginPopupModule != null -> {
                        val module = currentPluginPopupModule!!
                        module.GetCardOverlay(
                            transRec = transRec,
                            modifier = Modifier.fillMaxSize(),
                            onDismissed = {
                                when (currentState) {
                                    // Popup-based UI for this event-only state
                                    // (including POWER_UP and AFTER_CARD_READ) should
                                    // simply advance through the popup queue; state
                                    // transitions remain under plugin/state control.
                                    PayState.START       -> markPluginsRunFor(PayState.START,       PluginEntryPoints.OnTxnStart)
                                    PayState.GET_CARD    -> markPluginsRunFor(PayState.GET_CARD,    PluginEntryPoints.OnGetCard)
                                    PayState.AFTER_CARD_READ -> markPluginsRunFor(PayState.AFTER_CARD_READ, PluginEntryPoints.OnCardRead)
                                    PayState.GET_ACCOUNT -> markPluginsRunFor(PayState.GET_ACCOUNT, PluginEntryPoints.OnSelectAccount)
                                    PayState.GET_PIN     -> markPluginsRunFor(PayState.GET_PIN,     PluginEntryPoints.OnPinEntry)
                                    PayState.PROCESSING  -> markPluginsRunFor(PayState.PROCESSING,  PluginEntryPoints.OnProcessing)
                                    PayState.END         -> markPluginsRunFor(PayState.END,         PluginEntryPoints.OnTxnComplete)
                                    else -> Unit
                                }
                                advancePopupQueue()
                            }
                        )
                    }

                    else -> {
                        // No plugin UI active:
                        // run any state-level plugins (once), then draw normal screens
                        LaunchedEffect(currentState) {
                            if (currentState == PayState.POWER_UP) {
                                // First entry into POWER_UP: call engine onPowerUp once,
                                // then inspect wantsFullScreenUi/wantsPopupUi and
                                // queue any module UI for this event via selectPluginUiForEvent.
                                if (!hasDispatchedPowerUp) {
                                    hasDispatchedPowerUp = true
                                    PluginManager.onPowerUp()
                                    // Let modules that set wantsFullScreenUi or wantsPopupUi
                                    // during onPowerUp register their UI (full-screen or popup).
                                    selectPluginUiForEvent(PluginEntryPoints.OnPowerUp)
                                }
                            } else if (!powerUpOnly) {
                                runStatePluginsOnce(currentState)
                            }
                        }

                        when (currentState) {
                            PayState.POWER_UP -> {
                                // If any module requested full-screen/popup UI during
                                // onPowerUp, it will already be handled by the
                                // currentPluginFullScreenModule/currentPluginPopupModule
                                // branches above. When there is no module UI, show the
                                // generic PowerUpScreen and then exit to END.
                                if (currentPluginFullScreenModule == null && currentPluginPopupModule == null) {
                                    val (result, target) = PowerUpScreen(
                                        transRec = transRec,
                                        modifier = Modifier.padding(24.dp),
                                        isComplete = hasDispatchedPowerUp
                                    )
                                    if (result != null) {
                                        applyTransition(result, target, PayState.END)
                                    }
                                }
                            }
                            PayState.START -> {
                                val (result, target) = StartScreen(
                                    transRec = transRec,
                                    modifier = Modifier.padding(24.dp)
                                )
                                applyTransition(result, target, PayState.GET_CARD)
                            }

                            PayState.GET_CARD -> {
                                val extraButtons: List<GetCardButton> = PluginManager.getGetCardButtons()
                                val (result, _) = GetCardScreen(
                                    transRec = transRec,
                                    modifier = Modifier.padding(24.dp),
                                    extraButtons = extraButtons
                                )

                                // Whatever cardType was set by GetCardScreen,
                                // always go through AFTER_CARD_READ so plugins
                                // see the event via OnCardRead.
                                applyTransition(result, PayState.AFTER_CARD_READ, PayState.AFTER_CARD_READ)
                            }

                            PayState.AFTER_CARD_READ -> {
                                // AFTER_CARD_READ is a pure event. OnCardRead has
                                // been dispatched via runStatePluginsOnce. If no plugin
                                // requested UI for this state, move on to the state
                                // chosen by plugins (if different), otherwise GET_ACCOUNT.
                                val ranCardRead = hasRunPluginsFor(PayState.AFTER_CARD_READ, PluginEntryPoints.OnCardRead)
                                if (ranCardRead && currentPluginFullScreenModule == null && currentPluginPopupModule == null) {
                                    val pluginNext = pluginNextStateByState[PayState.AFTER_CARD_READ]
                                    currentState = when {
                                        pluginNext != null && pluginNext != PayState.AFTER_CARD_READ -> pluginNext
                                        else -> PayState.GET_ACCOUNT
                                    }
                                    resetPluginsRunFor(PayState.AFTER_CARD_READ)
                                }
                            }

                            PayState.GET_ACCOUNT -> {
                                val (result, target) = GetAccountScreen(
                                    transRec = transRec,
                                    modifier = Modifier.padding(24.dp)
                                )
                                applyTransition(result, target, PayState.GET_PIN)
                            }

                            PayState.GET_PIN -> {
                                val (result, target) = GetPinScreen(
                                    transRec = transRec,
                                    modifier = Modifier.padding(24.dp)
                                )
                                applyTransition(result, target, PayState.PROCESSING)
                            }

                            PayState.PROCESSING -> {
                                val (result, target) = ProcessingScreen(
                                    transRec = transRec,
                                    modifier = Modifier.padding(24.dp)
                                )
                                applyTransition(result, target, PayState.PRINTING)
                            }

                            PayState.PRINTING -> {
                                val (result, target) = PrintingScreen(
                                    transRec = transRec,
                                    modifier = Modifier.padding(24.dp)
                                )
                                applyTransition(result, target, PayState.RESULT)
                            }

                            PayState.RESULT -> {
                                val (result, target) = ResultScreen(
                                    transRec = transRec,
                                    modifier = Modifier.padding(24.dp)
                                )
                                if (result != null) {
                                    applyTransition(result, target, PayState.END)
                                }
                            }

                            PayState.END -> {
                                if (powerUpOnly) {
                                    // In power-up-only mode, don't render ResultScreen or
                                    // any other PayApp UI; just return immediately to Idle.
                                    LaunchedEffect(Unit) { onOk() }
                                } else {
                                    // Normal transaction END flow
                                    LaunchedEffect(Unit) { onOk() }
                                    val (result, _) = ResultScreen(
                                        transRec = transRec,
                                        modifier = Modifier.padding(24.dp)
                                    )
                                    if (result != null) {
                                        onOk()
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PayTopBar(
    canGoBack: Boolean,
    onBack: () -> Unit,
    onCancel: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF1E1E1E))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Button(
            enabled = canGoBack,
            onClick = { if (canGoBack) onBack() }
        ) {
            Text("Back")
        }

        Button(onClick = onCancel) {
            Text("Cancel")
        }
    }
}
