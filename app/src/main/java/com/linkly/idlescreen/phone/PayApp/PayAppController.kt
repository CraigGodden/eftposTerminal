package com.linkly.idlescreen.phone.PayApp

import android.util.Log
import com.linkly.idlescreen.phone.app.softpos.ModuleUI
import com.linkly.idlescreen.phone.plugin.BaseModule
import com.linkly.idlescreen.phone.plugin.ModuleEntryPoints
import com.linkly.idlescreen.phone.plugin.PluginManager
import com.linkly.idlescreen.phone.plugin.PluginUiShowScreen
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.yield
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlin.collections.isNotEmpty


sealed class PayUiState {
    data object Hidden : PayUiState()

    data class PowerUp(
        val transRec: TransRec,
        val message: String? = null,
        val isCancellable: Boolean = false
    ) : PayUiState()

    data class SaleEntry(
        val transRec: TransRec,
        val title: String? = null,
        val prompt: String? = null
    ) : PayUiState()

    data class Processing(
        val transRec: TransRec,
        val step: String? = null
    ) : PayUiState()

    data class Completed(
        val transRec: TransRec,
        val result: String // e.g. "APPROVED", "DECLINED"
    ) : PayUiState()

    data class Error(
        val transRec: TransRec?,
        val message: String
    ) : PayUiState()
}

sealed class PayUiEvent {
    data object CancelPressed : PayUiEvent()
    data object ContinuePressed : PayUiEvent()
    data class RetryPressed(val reason: String? = null) : PayUiEvent()
    data object DismissPressed : PayUiEvent()

    data object ContinueClicked : PayUiEvent()
    data object CancelClicked : PayUiEvent()
    data object Finished : PayUiEvent()
}


sealed class PayUiResult {
    object Completed : PayUiResult()
    object Cancelled : PayUiResult()
}


sealed class PayUiRequest {
    object None : PayUiRequest()
    data class Show(val reason: String? = null) : PayUiRequest()   // simplest first step


    data class ShowSale(
        val transRec: TransRec,
        val reason: String? = null,
        val result: CompletableDeferred<PayUiResult> = CompletableDeferred()
    ) : PayUiRequest()


}

class PayAppController(private val appScope: CoroutineScope) {


    // Demo Only vars
    private val _uiRequest = MutableStateFlow<PayUiRequest>(PayUiRequest.None)
    val uiRequest: StateFlow<PayUiRequest> = _uiRequest
    private val _transRec = MutableStateFlow<TransRec?>(null)
    val transRec: StateFlow<TransRec?> = _transRec





    // Possible Real Screen interface Vars
    private val _screen = MutableStateFlow<PayScreen>(PayScreen.Hidden)
    val screen: StateFlow<PayScreen> = _screen.asStateFlow()

    // Holds the active "await result" for whichever screen is currently shown.
    private var pendingResult: CompletableDeferred<PayUiResult>? = null

    private var flowJob: Job? = null

    private var lastTransRec: TransRec = TransRec()


    var msrEnabled = false
    var contactlessEnabled = false
    fun setIdleCardReader(msrEnabled: Boolean, contactlessEnabled: Boolean) {
        this.msrEnabled = msrEnabled
        this.contactlessEnabled = contactlessEnabled
    }




    fun startPowerUp() {
        flowJob?.cancel()

        flowJob = appScope.launch {
            _screen.value = PayScreen.PowerUp(transRec = TransRec(), isComplete = false)

            for (module in ModuleUI.modules_) {
                if (!isActive) break

                val result = runModuleEventWithUi(
                    resumeScreen = _screen.value,
                    event = { module.PowerUpEvent() }
                )

//                if (result == PayUiResult.Cancelled) {
//                    finishOverlay()
//                    return@launch
//                }
            }


            for (module in ModuleUI.modules_) {
                if (!isActive) break

                val result = runModuleEventWithUi(
                    resumeScreen = _screen.value,
                    event = { module.onSystemReady() }
                )
            }

            // Close the initial PowerUp screen after all module events finish.
            _screen.value = PayScreen.Hidden
            finishOverlay()
        }
    }

    private suspend fun runModuleEventWithUi(
        resumeScreen: PayScreen,
        event: suspend () -> Unit
    ): PayUiResult {
        // Clear legacy queue and the single-slot before this event starts.
        ModuleUI.clearUiScreens()
        ModuleUI.clearUiShowScreen()

        val moduleJob = appScope.launch { event() }

        try {
            var next: PluginUiShowScreen? = null
            var iterations = 0
            while (iterations < 10 && currentCoroutineContext().isActive) {
                next = ModuleUI.takeUiShowScreen()
                if (next != null) break

                if (!moduleJob.isActive) break

                iterations += 1
                yield()
            }

            if (next == null) {
                // No module UI posted during the event call; move on.
                moduleJob.cancel()
                return PayUiResult.Completed
            }

            val result = showScreenAndAwaitResult(PayScreen.ModuleScreen(screen = next)).await()
            if (result == PayUiResult.Cancelled) {
                moduleJob.cancel()
                return PayUiResult.Cancelled
            }

            _screen.value = resumeScreen
            moduleJob.cancel()
            return PayUiResult.Completed
        } finally {
            moduleJob.cancel()
        }
    }


    private var tickCount = 0;
    private val tickResolution = 3000
    private val ticksForHealthChek = 60000 / tickResolution
    private var tickerJob = appScope.launch {
        while (isActive) {
            checkPeriodicTimers()
            if (tickCount++ == ticksForHealthChek ){
                sendHealthMessage()
                tickCount = 0;
            }
            delay(3_000)
        }
    }


    fun startSale(transRec: TransRec, reason: String? = null) {

        lastTransRec = transRec;
        mpos2RequestModuleId = reason ?: "";

        _transRec.value = transRec
        _uiRequest.value = PayUiRequest.Show(reason)
    }

    fun startSale2(transRec: TransRec, reason: String? = null) {
        // Stop any existing flow first
        flowJob?.cancel()

        lastTransRec = transRec
        mpos2RequestModuleId = reason ?: ""
        _transRec.value = transRec

        flowJob = appScope.launch {
            try {
                // 1) Transaction start hooks (modules may show UI)
                _screen.value = PayScreen.SaleEntry(transRec = transRec)

                // Let enabled modules run OnTxnStart and potentially show a UI.
                for (module in ModuleUI.modules_) {
                    if (!isActive) break
                    if (!module.moduleEnabled) continue
                    if (!module.manifest.registeredEntryPoints.contains(ModuleEntryPoints.OnTxnStart)) continue

                    val r = runModuleEventWithUi(resumeScreen = _screen.value) {
                        module.onTxnStart(transRec)
                    }
                    if (r == PayUiResult.Cancelled) {
                        finishOverlay()
                        return@launch
                    }
                }

                // Wait for user to continue/cancel on the entry screen.
                when (showScreenAndAwaitResult(PayScreen.SaleEntry(transRec = transRec)).await()) {
                    PayUiResult.Completed -> Unit
                    PayUiResult.Cancelled -> {
                        finishOverlay()
                        return@launch
                    }
                }

                // 2) Get Card screen + module OnGetCard, and allow module UI
                _screen.value = PayScreen.GetCard(transRec = transRec)
                for (module in ModuleUI.modules_) {
                    if (!isActive) break
                    if (!module.moduleEnabled) continue
                    if (!module.manifest.registeredEntryPoints.contains(ModuleEntryPoints.OnGetCard)) continue

                    val r = runModuleEventWithUi(resumeScreen = _screen.value) {
                        module.onGetCard(transRec)
                    }
                    if (r == PayUiResult.Cancelled) {
                        finishOverlay()
                        return@launch
                    }
                }

                when (showScreenAndAwaitResult(PayScreen.GetCard(transRec = transRec)).await()) {
                    PayUiResult.Completed -> Unit
                    PayUiResult.Cancelled -> {
                        finishOverlay()
                        return@launch
                    }
                }

                // 3) After card read event (modules may show UI like DCC)
                _screen.value = PayScreen.Processing(transRec = transRec, step = "afterCardRead")
                for (module in ModuleUI.modules_) {
                    if (!isActive) break
                    if (!module.moduleEnabled) continue
                    if (!module.manifest.registeredEntryPoints.contains(ModuleEntryPoints.OnCardRead)) continue

                    val r = runModuleEventWithUi(resumeScreen = _screen.value) {
                        module.onCardRead(transRec)
                    }
                    if (r == PayUiResult.Cancelled) {
                        finishOverlay()
                        return@launch
                    }
                }

                // 4) Host processing (OnHostMessageSend/Response)
                _screen.value = PayScreen.Processing(transRec = transRec, step = "processing")
                for (module in ModuleUI.modules_) {
                    if (!isActive) break
                    if (!module.moduleEnabled) continue
                    if (!module.manifest.registeredEntryPoints.contains(ModuleEntryPoints.OnHostMessageSend)) continue

                    val r = runModuleEventWithUi(resumeScreen = _screen.value) {
                        module.onHostMessageSend(transRec)
                    }
                    if (r == PayUiResult.Cancelled) {
                        finishOverlay()
                        return@launch
                    }
                }

                // Wait for the processing UI to complete
                when (showScreenAndAwaitResult(PayScreen.Processing(transRec = transRec, step = "processing")).await()) {
                    PayUiResult.Completed -> Unit
                    PayUiResult.Cancelled -> {
                        finishOverlay()
                        return@launch
                    }
                }

                // Let modules observe host response.
                for (module in ModuleUI.modules_) {
                    if (!isActive) break
                    if (!module.moduleEnabled) continue
                    if (!module.manifest.registeredEntryPoints.contains(ModuleEntryPoints.OnHostMessageResponse)) continue

                    val r = runModuleEventWithUi(resumeScreen = _screen.value) {
                        module.onHostMessageResponse(transRec)
                    }
                    if (r == PayUiResult.Cancelled) {
                        finishOverlay()
                        return@launch
                    }
                }

                // 5) Printing
                _screen.value = PayScreen.Printing(transRec = transRec)
                when (showScreenAndAwaitResult(PayScreen.Printing(transRec = transRec)).await()) {
                    PayUiResult.Completed -> Unit
                    PayUiResult.Cancelled -> {
                        finishOverlay()
                        return@launch
                    }
                }

                // 6) Completion screen
                _screen.value = PayScreen.Completed(transRec = transRec)
                showScreenAndAwaitResult(PayScreen.Completed(transRec = transRec)).await()

                finish()
                finishOverlay()
            } catch (t: Throwable) {
                Log.e("PayAppController", "Sale flow crashed", t)
                finishOverlay()
            }
        }
    }

    fun finish() {
        _screen.value = PayScreen.Hidden


        // old....
        _uiRequest.value = PayUiRequest.None
        _transRec.value = null
    }

    fun cancel() {
        finish()
    }
    fun finishOverlay() {
        pendingResult?.complete(PayUiResult.Cancelled)
        pendingResult = null
        _screen.value = PayScreen.Hidden
    }
    suspend fun stopFlow() {
        val job = flowJob ?: return
        flowJob = null
        job.cancelAndJoin()
        finishOverlay()
    }

    /**
     * Generic: show any PayScreen and await a PayUiResult completed by UI events.
     *
     * The caller can: val result = controller.showScreenAndAwaitResult(screen).await()
     */
    fun showScreenAndAwaitResult(screen: PayScreen): CompletableDeferred<PayUiResult> {
        // Cancel any previous pending awaiter to avoid leaking / completing the wrong flow.
        pendingResult?.complete(PayUiResult.Cancelled)

        val result = CompletableDeferred<PayUiResult>()
        pendingResult = result

        _screen.value = screen
        return result
    }

    /**
     * Optional convenience overload for your existing call site.
     * Keeps transRec/reason handling outside the generic method.
     */
    fun showPowerUpAndAwaitResult(transRec: TransRec, reason: String? = null): CompletableDeferred<PayUiResult> {
        _transRec.value = transRec
        return showScreenAndAwaitResult(
            PayScreen.PowerUp(
                transRec = transRec,
                isComplete = false
            )
        )
    }

    fun onUiCompleted() {
        val req = _uiRequest.value
        if (req is PayUiRequest.ShowSale) req.result.complete(PayUiResult.Completed)
    }
    fun onUiEvent(event: PayUiEvent) {
        when (event) {
            PayUiEvent.ContinueClicked,
            PayUiEvent.ContinuePressed,
            PayUiEvent.Finished,
            PayUiEvent.DismissPressed -> {
                pendingResult?.complete(PayUiResult.Completed)
                pendingResult = null
                finish()
            }

            PayUiEvent.CancelClicked,
            PayUiEvent.CancelPressed -> {
                pendingResult?.complete(PayUiResult.Cancelled)
                pendingResult = null
                finish()
            }

            is PayUiEvent.RetryPressed -> {
                // Example navigation: keep awaiting, just change screen elsewhere if needed.
            }
        }
    }

    fun launchModuleScreen(action: com.linkly.idlescreen.phone.app.Action, moduleId: String): Boolean {
        val module = ModuleUI.modules_.firstOrNull { it.manifest.moduleId.equals(moduleId, ignoreCase = true) }
            ?: return false

        ModuleUI.clearUiScreenRequestIdle()
        module.onLaunchScreen(action)

        val launchable = ModuleUI.getUiScreenRequestIdle() ?: return false
        _screen.value = PayScreen.ModuleLaunchable(appId = moduleId, launchable = launchable)
        return true
    }

    fun onModuleUiExited() {
        pendingResult?.complete(PayUiResult.Completed)
        pendingResult = null
        ModuleUI.clearUiScreenRequestIdle()
        _screen.value = PayScreen.Hidden
    }

    fun handleModuleAction(action: com.linkly.idlescreen.phone.app.Action): Boolean {
        val moduleId = action.appId?.trim().orEmpty()
        if (moduleId.isBlank()) return false

        val module = ModuleUI.modules_.firstOrNull { it.manifest.moduleId.equals(moduleId, ignoreCase = true) }
            ?: return false

        ModuleUI.clearUiScreenRequestIdle()
        ModuleUI.clearUiShowScreen()

        module.onActionClicked(action)

        val launchable = ModuleUI.getUiScreenRequestIdle()
        if (launchable != null) {
            _screen.value = PayScreen.ModuleLaunchable(appId = moduleId, launchable = launchable)
            return true
        }

        val showScreen = ModuleUI.takeUiShowScreen()
        if (showScreen != null) {
            _screen.value = PayScreen.ModuleScreen(screen = showScreen)
            return true
        }

        return true
    }
    fun checkPeriodicTimers() {
        val now = System.currentTimeMillis()
        val due = BaseModule.pollDueTimers(now)
        if (due.isNotEmpty()) {
            due.forEach { timer ->
                val module = PluginManager.getModuleById(timer.ownerModuleId)
                    ?: return@forEach
                if (!module.moduleEnabled) return@forEach

                // Unified callback: module figures out which timer by id
                module.onTimedEvent(timer.logicalId)
                // NOTE: Don't clear secondary screens here.
                // Timers can fire while the module is still active; removeOnExit should be applied
                // only when the module exits (onDisabled/onExit), not on any timed event.
            }
        }

        // Enforce widget auto-dismiss based on stored deadlines.
//        if (widgetAutoDismissDeadlines.isNotEmpty()) {
//            val (expiredIds, activeIds) = widgetAutoDismissDeadlines.entries.partition { it.value <= now }
//            if (expiredIds.isNotEmpty()) {
//                val expiredSet = expiredIds.map { it.key }.toSet()
//                widgetsState = widgetsState.filterNot { it.appId in expiredSet }
//                widgetAutoDismissDeadlines = activeIds.associate { it.toPair() }
//            }
//        }
    }
    fun sendHealthMessage() {
        val json = Json { prettyPrint = false }
        val modulesJson = buildJsonObject {
            ModuleUI.modules_.forEach { module ->
                //  val engine = module
                if (module.moduleEnabled) {
                    if (module.manifest.registeredEntryPoints.contains(ModuleEntryPoints.OnHealthMessageBuild)) {
                        val entry = module.onHealthMessage()
                        // NOTE: Don't clear secondary screens here.
                        // Health polling can occur while a module is still active, and removeOnExit=false
                        // screens must never disappear. Even removeOnExit=true should only be applied
                        // when the module actually exits.
                        if (entry != null) {
                            put(entry.key, entry.value)
                        }
                    }
                }
            }
        }
        val healthMessage = buildJsonObject {
            put("type", "SystemHealthMessage")
            put("modules", modulesJson)
        }

        Log.d("Health", "Sending health message: ${json.encodeToString(JsonObject.serializer(), healthMessage)}")

        // Pretend we got back a HealthResponse and send it to all...
        val healthResponse = buildJsonObject {
            put("type", "HealthResponse")
            val modulesJson = buildJsonObject {
                put("TestModuleImpl", buildJsonObject { put("health", "ok") })
            }
            put("modules", modulesJson)
        }
        ModuleUI.modules_.forEach {module ->
            // val engine = module
            if (module.moduleEnabled) {
                if (module.manifest.registeredEntryPoints.contains(ModuleEntryPoints.OnHealthMessageResponse)) {
                    module.onHealthMessageResponse(healthResponse)
                }
            }
        }
    }

    var mpos2RequestModuleId = ""
    fun checkPayAppReturn(){
        val mid = mpos2RequestModuleId
        if (mpos2RequestModuleId != "")
        {
            mpos2RequestModuleId = ""
            ModuleUI.modules_.forEach {module ->
                if (module.moduleEnabled) {
                    if (module.manifest.moduleId == mid)
                        module.onPayAppReturn(lastTransRec)
                }
            }
        }
    }


}
