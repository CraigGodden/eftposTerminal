package com.linkly.idlescreen.phone.PayApp

import android.util.Log
import com.linkly.idlescreen.phone.PayApp.flows.PowerUpFlow
import com.linkly.idlescreen.phone.PayApp.flows.SaleFlow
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


//sealed class PayUiState {
//    data object Hidden : PayUiState()
//
//    data class PowerUp(
//        val transRec: TransRec,
//        val message: String? = null,
//        val isCancellable: Boolean = false
//    ) : PayUiState()
//
//    data class SaleEntry(
//        val transRec: TransRec,
//        val title: String? = null,
//        val prompt: String? = null
//    ) : PayUiState()
//
//    data class Processing(
//        val transRec: TransRec,
//        val step: String? = null
//    ) : PayUiState()
//
//    data class Completed(
//        val transRec: TransRec,
//        val result: String // e.g. "APPROVED", "DECLINED"
//    ) : PayUiState()
//
//    data class Error(
//        val transRec: TransRec?,
//        val message: String
//    ) : PayUiState()
//}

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


//sealed class PayUiRequest {
//    object None : PayUiRequest()
//    data class Show(val reason: String? = null) : PayUiRequest()   // simplest first step
//
//
//    data class ShowSale(
//        val transRec: TransRec,
//        val reason: String? = null,
//        val result: CompletableDeferred<PayUiResult> = CompletableDeferred()
//    ) : PayUiRequest()
//
//
//}

class PayAppController(private val appScope: CoroutineScope) {


    // Demo Only vars
 //   private val _uiRequest = MutableStateFlow<PayUiRequest>(PayUiRequest.None)
  //  val uiRequest: StateFlow<PayUiRequest> = _uiRequest
    private val _transRec = MutableStateFlow<TransRec?>(null)
    val transRec: StateFlow<TransRec?> = _transRec





    // Possible Real Screen interface Vars
    private val _screen = MutableStateFlow<PayScreen>(PayScreen.Hidden)
    val screen: StateFlow<PayScreen> = _screen.asStateFlow()

    // Holds the active "await result" for whichever screen is currently shown.
    private var pendingResult: CompletableDeferred<PayUiResult>? = null

    // --- Flow control extras ---
    // Retry support: UI can request a retry, and the flow will jump to the last retryable step.
    private var pendingRetryReason: String? = null

    private var flowJob: Job? = null

    private var lastTransRec: TransRec = TransRec()


    var msrEnabled = false
    var contactlessEnabled = false
    fun setIdleCardReader(msrEnabled: Boolean, contactlessEnabled: Boolean) {
        this.msrEnabled = msrEnabled
        this.contactlessEnabled = contactlessEnabled
    }

    fun startPowerUp() {
        // Stop any existing flow first
        flowJob?.cancel()

        flowJob = appScope.launch {
            PowerUpFlow(
                appScope = appScope,
                setTransRec = { _transRec.value = it },
                setScreen = { _screen.value = it },
                finishOverlay = { finishOverlay() },
                runModuleEventWithUi = { resumeScreen, event -> runModuleEventWithUi(resumeScreen, event) },
            ).run()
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
       // _uiRequest.value = PayUiRequest.Show(reason)
    }

    fun startSale2(transRec: TransRec, reason: String? = null) {
        // Stop any existing flow first
        flowJob?.cancel()

        lastTransRec = transRec
        mpos2RequestModuleId = reason ?: ""
        _transRec.value = transRec

        flowJob = appScope.launch {
            SaleFlow(
                setTransRec = { _transRec.value = it },
                setScreen = { _screen.value = it },
                finishOverlay = { finishOverlay() },
                runEntryPointAcrossModulesWithUi = { entryPoint, tr, resumeScreen, block ->
                    runEntryPointAcrossModulesWithUi(
                        entryPoint = entryPoint,
                        transRec = tr,
                        resumeScreen = resumeScreen,
                        block = block,
                    )
                },
                showScreenAndAwaitResult = { screen -> showScreenAndAwaitResult(screen) },
                consumePendingRetryReason = { consumePendingRetryReason() },
                runPayAppReturnAcrossModulesWithUi = { tr, resumeScreen ->
                    runPayAppReturnAcrossModulesWithUi(transRec = tr, resumeScreen = resumeScreen)
                },
            ).run(transRec)
        }
    }

    private suspend fun runEntryPointAcrossModulesWithUi(
        entryPoint: ModuleEntryPoints,
        transRec: TransRec,
        resumeScreen: PayScreen,
        block: suspend (BaseModule) -> Unit
    ): PayUiResult {
        for (module in ModuleUI.modules_) {
            if (!currentCoroutineContext().isActive) break
            if (!module.moduleEnabled) continue
            if (!module.manifest.registeredEntryPoints.contains(entryPoint)) continue

            val r = runModuleEventWithUi(resumeScreen = resumeScreen) {
                block(module)
            }
            if (r == PayUiResult.Cancelled) return PayUiResult.Cancelled
        }
        return PayUiResult.Completed
    }

    // -----------------------------
    // Sale flow state machine (flattened)
    // -----------------------------

    // REMOVE the entire inlined sale flow state machine section:
    // - SaleFlowStep enum
    // - SaleFlowState sealed interface
    // - cancelledStateOrNull/isRetryableStep/screenForStep/nextStep/runEntryPointForStep/awaitUiForStep
    // - stepSaleFlow/runSaleStateMachine

    // For retry: SaleFlow pulls and clears this.
    private fun consumePendingRetryReason(): String? {
        val r = pendingRetryReason
        pendingRetryReason = null
        return r
    }

    fun finish() {
        _screen.value = PayScreen.Hidden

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

    fun onUiCompleted() {
       // val req = _uiRequest.value
       // if (req is PayUiRequest.ShowSale) req.result.complete(PayUiResult.Completed)
    }
    fun onUiEvent(event: PayUiEvent) {
        when (event) {
            PayUiEvent.ContinueClicked,
            PayUiEvent.ContinuePressed,
            PayUiEvent.Finished,
            PayUiEvent.DismissPressed -> {
                pendingResult?.complete(PayUiResult.Completed)
                pendingResult = null
            }

            PayUiEvent.CancelClicked,
            PayUiEvent.CancelPressed -> {
                pendingResult?.complete(PayUiResult.Cancelled)
                pendingResult = null
            }

            is PayUiEvent.RetryPressed -> {
                // Signal the state machine to jump back to the last retryable step.
                pendingRetryReason = event.reason

                // Also complete any current screen awaiter so the flow can progress immediately.
                pendingResult?.complete(PayUiResult.Completed)
                pendingResult = null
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

    private suspend fun runPayAppReturnAcrossModulesWithUi(
        transRec: TransRec,
        resumeScreen: PayScreen,
    ): PayUiResult {
        // Prefer manifest gating if present; fall back to calling all enabled modules.
        for (module in ModuleUI.modules_) {
            if (!currentCoroutineContext().isActive) break
            if (!module.moduleEnabled) continue

            // If module advertises OnAppReturn entry point, treat that as subscription.
            val subscribed = module.manifest.registeredEntryPoints.contains(ModuleEntryPoints.OnAppReturn)
            if (!subscribed) continue

            val r = runModuleEventWithUi(resumeScreen = resumeScreen) {
                module.onPayAppReturn(transRec)
            }
            if (r == PayUiResult.Cancelled) return PayUiResult.Cancelled
        }
        return PayUiResult.Completed
    }


}
