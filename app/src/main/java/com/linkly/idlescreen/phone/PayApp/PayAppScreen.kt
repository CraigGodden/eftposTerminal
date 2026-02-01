package com.linkly.idlescreen.phone.PayApp

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.linkly.idlescreen.phone.plugin.GetCardButton
import com.linkly.idlescreen.phone.plugin.PayAppInterface
import com.linkly.idlescreen.phone.plugin.PayAppModuleRegistry
import com.linkly.idlescreen.phone.plugin.ModuleEntryPoints
import com.linkly.idlescreen.phone.plugin.PluginManager
import com.linkly.idlescreen.phone.plugin.ModuleResult
import com.linkly.idlescreen.phone.PayApp.screens.*

@Composable
fun PayAppScreen(
    onOk: () -> Unit,
    powerUpOnly: Boolean = false,
    isPowerUpComplete: Boolean = false,
    transRecParam: TransRec? = null,
    onEventComplete: () -> Unit = {}
) {
    val transRec = remember {
        // If the caller supplies a TransRec, reuse it; otherwise create a
        // fresh one with the default demo amount.
        transRecParam ?: TransRec().apply { tamounts.amount = 4120 }
    }

    // Modules are created and registered once via PayAppModuleRegistry in IdleRenderer.
    // Here, just reference the already-created list from the registry to avoid
    // constructing new module instances on each PayAppScreen usage.
    val modules: List<PayAppInterface> = remember {
        val modulesList = PayAppModuleRegistry.modules
        modulesList
    }

    // Global plugin UI state: one fullscreen or one popup displayed at a time
    var currentPluginFullScreenModule by remember { mutableStateOf<PayAppInterface?>(null) }
    var currentPluginPopupModule by remember { mutableStateOf<PayAppInterface?>(null) }

    // Instead of a single active full-screen module, maintain a queue so
    // multiple modules can show consecutive screens for the same event.
    var fullScreenQueue by remember { mutableStateOf<List<PayAppInterface>>(emptyList()) }
    var popupQueue by remember { mutableStateOf<List<PayAppInterface>>(emptyList()) }

    // Track which plugin entry points have already run for a given PayState in this visit.
    // This avoids ad-hoc per-state flags like selectAccountPluginsRun/pinEntryPluginsRun.
    var pluginsRunByState by remember {
        mutableStateOf<Map<PayState, Set<ModuleEntryPoints>>>(emptyMap())
    }
    // Track the next state that plugins requested for each PayState via runPlugins.
    var pluginNextStateByState by remember {
        mutableStateOf<Map<PayState, PayState>>(emptyMap())
    }

    fun hasRunPluginsFor(state: PayState, entryPoint: ModuleEntryPoints): Boolean {
        return pluginsRunByState[state]?.contains(entryPoint) == true
    }

    fun markPluginsRunFor(state: PayState, entryPoint: ModuleEntryPoints) {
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

    var currentState by remember { mutableStateOf(if (powerUpOnly) PayState.POWER_UP else PayState.START) }
    var previousState by remember { mutableStateOf<PayState?>(null) }
    var hasDispatchedPowerUp by remember { mutableStateOf(false) }
    var skipScreen by remember { mutableStateOf(false) }


    // Ensure the TransRec always reflects the currently active PayState
    LaunchedEffect(currentState) {
        transRec.currentState = currentState

        //-- Hack to allow modules to change the receipt before the print screen takes control
        if (currentState== PayState.PROCESSING)
        {
            //about to go to the printing state...
            for (module in modules) {
                val engine = module.enginePlugin ?: continue
                if (!engine.moduleEnabled) continue;
                engine.onPrint(transRec);  // should send Mpo2, but we dont have it.
            }

        }
        if (!powerUpOnly && currentState == PayState.START)
        {
            Log.d("PayAppScreen", "PayAppScreen START");

            // Tell every module thats enabled that we have a OnTxn
            for (module in modules) {
                val engine = module.enginePlugin ?: continue
                if (!engine.moduleEnabled) continue;
                engine.onTxn(transRec);  // should send Mpo2, but we dont have it.
            }
        }
        // When we leave POWER_UP into END during the boot session, treat
        // that as completion so future PAY launches are normal sales.
        if (currentState == PayState.END && powerUpOnly) {

            // Issue the system Ready Event to all modules
            for (module in modules) {
                val engine = module.enginePlugin ?: continue
             //  if (!engine.moduleEnabled) continue;
                engine.onSystemReady();
            }
            hasDispatchedPowerUp = true
        }
    }

    fun clearPluginUi() {
        fullScreenQueue = emptyList()
        popupQueue = emptyList()
        currentPluginFullScreenModule = null
        currentPluginPopupModule = null
    }

    fun sendMpos2ResponseToModules()
    {
        var mpos2resp = TransRecToMpos2.toJsonObject(transRec)

        // Let modules inspect/modify the MPOS2 response JSON.
        for (module in modules) {
            val engine = module.enginePlugin ?: continue
            if (engine.moduleEnabled) {
                val (modified, changed) = engine.onMpos2Response(mpos2resp)
                if (changed) {
                    mpos2resp = modified
                }
            }
        }
        Log.d("PayAppScreen", "MPOS2 response ${mpos2resp} ")
    }
    fun advanceFullScreenQueue(result: ModuleResult) {
        val oldQueue = fullScreenQueue
        val currentModule = oldQueue.firstOrNull()
        // Reset this module's UI intent so it doesn't keep grabbing screens
        currentModule?.enginePlugin?.apply {
            wantsFullScreenUi = false
            wantsPopupUi = false
        }

        val remaining = oldQueue.drop(1)

        // If this module requested to end or cancel the txn, do not
        // show any additional plugin UIs for this event. Clear both
        // queues so we go straight into the RESULT flow.
        if (result == ModuleResult.End || result == ModuleResult.EndCancel || result == ModuleResult.Error) {
            fullScreenQueue = emptyList()
            popupQueue = emptyList()
            currentPluginFullScreenModule = null
            currentPluginPopupModule = null
        } else {
            fullScreenQueue = remaining
            currentPluginFullScreenModule = remaining.firstOrNull()
        }

        if (fullScreenQueue.isEmpty()) {
            // If a plugin has requested an explicit next state via TransRec,
            // honor that first; otherwise fall back to PluginResult mapping.
            val hint = transRec.requestedNextState
            if (hint != null) {
                transRec.requestedNextState = null
                currentState = hint
            } else {
                currentState = when (result) {
                    ModuleResult.End -> { transRec.markApproved(); PayState.CANCELLED }
                    ModuleResult.EndCancel -> { transRec.markCancelled(); PayState.CANCELLED }
                    ModuleResult.Error -> { transRec.markDeclined(); PayState.CANCELLED }
                    ModuleResult.Continue ->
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
    fun selectPluginUiForEvent(entryPoint: ModuleEntryPoints) {
        fullScreenQueue = emptyList()
        popupQueue = emptyList()
        currentPluginFullScreenModule = null
        currentPluginPopupModule = null

        val fullCandidates = mutableListOf<PayAppInterface>()
        val popupCandidates = mutableListOf<PayAppInterface>()

        for (module in modules) {
            val hasFull = module::class.java.declaredMethods.any { method ->
                method.name == "FullScreenDisplay" &&
                        method.declaringClass != PayAppInterface::class.java
            }
            val hasPopup = module::class.java.declaredMethods.any { method ->
                method.name == "GetCardOverlay" &&
                        method.declaringClass != PayAppInterface::class.java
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
    fun runPlugins(entryPoint: ModuleEntryPoints, defaultNext: PayState): PayState {
        var nextState = defaultNext

        for (module in modules) {
            val engine = module.enginePlugin ?: continue
            if (!engine.moduleEnabled) continue

            val result = when (entryPoint) {
                // Per-sale entry points we care about in the payment flow
                ModuleEntryPoints.OnTxnStart      -> engine.onTxnStart(transRec)
                ModuleEntryPoints.OnGetCard       -> engine.onGetCard(transRec)
                ModuleEntryPoints.OnCardRead      -> engine.onCardRead(transRec)
                ModuleEntryPoints.OnAccountSelect -> engine.onAccountSelect(transRec)
                ModuleEntryPoints.OnPinEntry      -> engine.onPinEntry(transRec)
                ModuleEntryPoints.OnPinEntered    -> engine.onPinEntered(transRec)
                ModuleEntryPoints.OnHostMessageSend    -> engine.onHostMessageSend(transRec)
                ModuleEntryPoints.OnHostMessageResponse    -> engine.onHostMessageResponse(transRec)
             //   ModuleEntryPoints.OnPrint         -> engine.onPrint(transRec)
                ModuleEntryPoints.OnPrinted       -> engine.onPrinted(transRec)
                ModuleEntryPoints.OnPosResponse   -> engine.onPosResponse(transRec)
                ModuleEntryPoints.OnTxnComplete   -> engine.onTxnComplete(transRec)
                ModuleEntryPoints.OnTxnRatingEnd  -> engine.onTxnRatingEnd(transRec)

                // All other entry points are dispatched from the engine/idle host
                // via PluginManager and do not need PayAppScreen involvement.
                else -> ModuleResult.Continue
            }

            // If a plugin has set an explicit next state, honor that and stop.
            val hint = transRec.requestedNextState
            if (hint != null) {
                transRec.requestedNextState = null
                nextState = hint
                break
            }

            nextState = when (result) {
                ModuleResult.End       -> { transRec.markApproved(); PayState.CANCELLED }
                ModuleResult.EndCancel -> { transRec.markCancelled(); PayState.CANCELLED }
                ModuleResult.Error     -> { transRec.markDeclined(); PayState.CANCELLED }
                ModuleResult.Continue  -> defaultNext
            }
            if (nextState != defaultNext) break
        }
        return nextState
    }

    /*
    ------------------------------------------------------------
    these all run after the screen is drawn.....
    - which is normally fine except for printing which will mean the receipt is already built
    - fixed by printing on the transition to printing.

    I really need a better PayApp loop!!!!

     */
    // Map each PayState to the PluginEntryPoints that should be considered at that state.
    fun entryPointsForState(state: PayState): List<ModuleEntryPoints> = when (state) {
        PayState.POWER_UP        -> listOf(ModuleEntryPoints.OnPowerUp)
        PayState.START           -> listOf(ModuleEntryPoints.OnTxnStart)
        PayState.GET_CARD        -> listOf(ModuleEntryPoints.OnGetCard)
        PayState.AFTER_CARD_READ -> listOf(ModuleEntryPoints.OnCardRead)
        PayState.GET_ACCOUNT     -> listOf(ModuleEntryPoints.OnAccountSelect)
        PayState.GET_PIN         -> listOf(ModuleEntryPoints.OnPinEntry)
        PayState.PROCESSING      -> listOf(ModuleEntryPoints.OnHostMessageSend)
        PayState.PRINTING        -> emptyList()  //listOf(ModuleEntryPoints.OnPrint)
        PayState.AFTER_PRINT     -> listOf(ModuleEntryPoints.OnPrinted)
        PayState.POS_RESPONSE     -> listOf(ModuleEntryPoints.OnPosResponse)
        PayState.CANCELLED        -> emptyList()
        PayState.END             ->{
            listOf(ModuleEntryPoints.OnTxnComplete)
            listOf(ModuleEntryPoints.OnTxnRatingEnd)
        }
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

   //     Log.d("PayAppScreen", "Applying transition from $currentState to $target with result $result")

        onEventComplete()

        val oldState = currentState
        previousState = currentState
        currentState = when (result) {
            NextStateResult.STATE -> target ?: defaultNext
            NextStateResult.NEXT -> defaultNext
        }
        if (currentState != oldState) {
            skipScreen = false;
            resetPluginsRunFor(oldState)
        }
    }

    // Ensure we only notify completion once per PayAppScreen instance.
    var hasNotifiedEventComplete by remember { mutableStateOf(false) }
    LaunchedEffect(currentState) {
        if (!hasNotifiedEventComplete && currentState == PayState.END) {
            hasNotifiedEventComplete = true
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF121212))
    ) {
        Column(Modifier.fillMaxSize()) {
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
                                    PayState.START           -> markPluginsRunFor(PayState.START,           ModuleEntryPoints.OnTxnStart)
                                    PayState.GET_CARD        -> markPluginsRunFor(PayState.GET_CARD,        ModuleEntryPoints.OnGetCard)
                                    PayState.AFTER_CARD_READ -> markPluginsRunFor(PayState.AFTER_CARD_READ, ModuleEntryPoints.OnCardRead)
                                    PayState.GET_ACCOUNT     -> markPluginsRunFor(PayState.GET_ACCOUNT,     ModuleEntryPoints.OnAccountSelect)
                                    PayState.GET_PIN         -> markPluginsRunFor(PayState.GET_PIN,         ModuleEntryPoints.OnPinEntry)
                                    PayState.PROCESSING      -> markPluginsRunFor(PayState.PROCESSING,      ModuleEntryPoints.OnHostMessageSend)
                                    PayState.PRINTING        -> markPluginsRunFor(PayState.PRINTING,        ModuleEntryPoints.OnPrint)
                                    PayState.AFTER_PRINT     -> markPluginsRunFor(PayState.AFTER_PRINT,     ModuleEntryPoints.OnPrinted)
                                    PayState.POS_RESPONSE     -> markPluginsRunFor(PayState.POS_RESPONSE,     ModuleEntryPoints.OnPosResponse)
                                    PayState.END             -> {
                                        markPluginsRunFor(PayState.END,             ModuleEntryPoints.OnTxnComplete)
                                        markPluginsRunFor(PayState.END,             ModuleEntryPoints.OnTxnRatingEnd)
                                    }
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
                                    PayState.START       -> markPluginsRunFor(PayState.START,       ModuleEntryPoints.OnTxnStart)
                                    PayState.GET_CARD    -> markPluginsRunFor(PayState.GET_CARD,    ModuleEntryPoints.OnGetCard)
                                    PayState.AFTER_CARD_READ -> markPluginsRunFor(PayState.AFTER_CARD_READ, ModuleEntryPoints.OnCardRead)
                                    PayState.GET_ACCOUNT -> markPluginsRunFor(PayState.GET_ACCOUNT, ModuleEntryPoints.OnAccountSelect)
                                    PayState.GET_PIN     -> markPluginsRunFor(PayState.GET_PIN,     ModuleEntryPoints.OnPinEntry)
                                    PayState.PROCESSING  -> markPluginsRunFor(PayState.PROCESSING,  ModuleEntryPoints.OnHostMessageSend)
                                    PayState.PRINTING    -> markPluginsRunFor(PayState.PRINTING,    ModuleEntryPoints.OnPrint)
                                    PayState.AFTER_PRINT -> markPluginsRunFor(PayState.AFTER_PRINT, ModuleEntryPoints.OnPrinted)
                                    PayState.POS_RESPONSE -> markPluginsRunFor(PayState.POS_RESPONSE, ModuleEntryPoints.OnPosResponse)
                                    PayState.END         ->
                                    {
                                        markPluginsRunFor(PayState.END,         ModuleEntryPoints.OnTxnComplete)
                                        markPluginsRunFor(PayState.END,         ModuleEntryPoints.OnTxnRatingEnd)
                                    }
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

                            // skip render for these stages..
                            if (currentState == PayState.START ||
                                currentState == PayState.AFTER_PRINT ||
                                currentState == PayState.POS_RESPONSE ) {

                                if (fullScreenQueue.isEmpty())
                                    skipScreen = true;
                            }


                            if (currentState == PayState.POWER_UP) {
                                // First entry into POWER_UP: call engine onPowerUp once,
                                // then inspect wantsFullScreenUi/wantsPopupUi and
                                // queue any module UI for this event via selectPluginUiForEvent.
                                if (!hasDispatchedPowerUp) {
                                    hasDispatchedPowerUp = true
                                    PluginManager.sendPowerUpToModules()
                                    // Let modules that set wantsFullScreenUi or wantsPopupUi
                                    // during onPowerUp register their UI (full-screen or popup).
                                    selectPluginUiForEvent(ModuleEntryPoints.OnPowerUp)
                                }
                            }
                            else if (!powerUpOnly)
                            {
                                runStatePluginsOnce(currentState)

                                if (currentState == PayState.POS_RESPONSE) {
                                    sendMpos2ResponseToModules()
                                }

                            }

                        }

                        when (currentState) {
                            PayState.POWER_UP -> {
                                  val (result, target) = PowerUpScreen(
                                        transRec = transRec,
                                        modifier = Modifier.padding(24.dp),
                                        isComplete = hasDispatchedPowerUp
                                    )
                                    applyTransition(result, target, PayState.END)
                            }
                            PayState.START -> {
                                val (result, target) = StartScreen(
                                    transRec = transRec,
                                    modifier = Modifier.padding(24.dp),
                                    readyToEnd = skipScreen,
                                )
                                applyTransition(result, target, PayState.GET_CARD)
                            }

                            PayState.GET_CARD -> {
                                val extraButtons: List<GetCardButton> = PluginManager.getGetCardButtons()
                                val (result, target) = GetCardScreen(
                                    transRec = transRec,
                                    modifier = Modifier.padding(24.dp),
                                    extraButtons = extraButtons
                                )
                                // Default path after a normal card read is AFTER_CARD_READ,
                                // but if the screen explicitly returns a STATE (e.g. CANCELLED),
                                // applyTransition will honor that target state.
                                applyTransition(result, target, PayState.AFTER_CARD_READ)
                            }

                            PayState.AFTER_CARD_READ -> {
                                // AFTER_CARD_READ is a pure event. OnCardRead has
                                // been dispatched via runStatePluginsOnce. If no plugin
                                // requested UI for this state, move on to the state
                                // chosen by plugins (if different), otherwise GET_ACCOUNT.
                                val ranCardRead = hasRunPluginsFor(PayState.AFTER_CARD_READ, ModuleEntryPoints.OnCardRead)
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
                                    modules = modules,
                                    modifier = Modifier.padding(24.dp)
                                )
                                applyTransition(result, target, PayState.GET_PIN)
                            }

                            PayState.GET_PIN -> {
                                val (result, target) = GetPinScreen(
                                    transRec = transRec,
                                    modules = modules,
                                    modifier = Modifier.padding(24.dp)
                                )
                                applyTransition(result, target, PayState.PROCESSING)
                            }

                            PayState.PROCESSING -> {
                                val (result, target) = ProcessingScreen(
                                    transRec = transRec,
                                    modifier = Modifier.padding(24.dp),
                                    onExit = {
                                        for (module in modules) {
                                            val engine = module.enginePlugin ?: continue
                                            if (engine.moduleEnabled)
                                                engine.onHostMessageResponse(transRec);
                                        }
                                    }
                                )
                                applyTransition(result, target, PayState.PRINTING)
                            }

                            PayState.PRINTING -> {
                                val (result, target) = printingScreen(
                                    transRec = transRec,
                                    modifier = Modifier.padding(24.dp)
                                )
                                applyTransition(result, target, PayState.AFTER_PRINT)
                            }
                            PayState.AFTER_PRINT -> {
                                val (result, target) = BlankScreen(
                                    transRec = transRec,
                                    modifier = Modifier.padding(24.dp),
                                    isComplete = skipScreen,
                                    title = "After Printing Completed"
                                )
                                applyTransition(result, target, PayState.POS_RESPONSE)
                            }
                            PayState.POS_RESPONSE -> {
                                val (result, target) = BlankScreen(
                                    transRec = transRec,
                                    modifier = Modifier.padding(24.dp),
                                    isComplete = skipScreen,
                                    title = "Pos Response"
                                )
                                applyTransition(result, target, PayState.END)
                            }

                            PayState.CANCELLED -> {
                                val (result, target) = ResultScreen(
                                    transRec = transRec,
                                    modifier = Modifier.padding(24.dp),
                                    onExit = {
                                        for (module in modules) {
                                            val engine = module.enginePlugin ?: continue
                                            if (engine.moduleEnabled)
                                                engine.onPosResponse(transRec);
                                        }
                                        sendMpos2ResponseToModules();

                                    }
                                )
                                if (result != null) {
                                    applyTransition(result, target, PayState.END)
                                }
                            }

                            PayState.END -> {
                                if (powerUpOnly) {
                                    // In power-up-only mode, don't render ResultScreen or
                                    // any other PayApp UI; just return immediately to Idle.
                                    LaunchedEffect(Unit) {
                                        // onEventComplete is fired by the state observer above.
                                        onOk()
                                    }
                                } else {
                                    // Normal transaction END flow
                                    LaunchedEffect(Unit) {
                                        // onEventComplete is fired by the state observer above.
                                        onOk()
                                    }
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
