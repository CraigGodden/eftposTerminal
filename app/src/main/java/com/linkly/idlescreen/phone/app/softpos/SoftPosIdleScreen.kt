package com.linkly.idlescreen.phone.app.softpos

import android.content.ComponentName
import android.util.Log
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.IBinder
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.linkly.companion.api.CommonRequestProperties
import com.linkly.companion.api.TransactionRequest
import com.linkly.idlescreen.phone.PayApp.DefaultPayAppHost
import com.linkly.idlescreen.phone.PayApp.Mpos2ToTransRec
import com.linkly.idlescreen.phone.PayApp.PayAppController
import com.linkly.idlescreen.phone.PayApp.PayAppHost
import com.linkly.idlescreen.phone.PayApp.PayAppModuleRegistry
import com.linkly.idlescreen.phone.PayApp.PayAppService
import com.linkly.idlescreen.phone.PayApp.PayOverlayHost
import com.linkly.idlescreen.phone.PayApp.PayScreen
import com.linkly.idlescreen.phone.PayApp.PayUiRequest
import com.linkly.idlescreen.phone.PayApp.PayUiState
import com.linkly.idlescreen.phone.PayApp.TransRec
import com.linkly.idlescreen.phone.app.Action
import com.linkly.idlescreen.phone.app.ActionType
import com.linkly.idlescreen.phone.app.AdItem
import com.linkly.idlescreen.phone.app.AdType
import com.linkly.idlescreen.phone.app.AdvertisingPayload
import com.linkly.idlescreen.phone.app.AppLauncher
import com.linkly.idlescreen.phone.app.AppLine
import com.linkly.idlescreen.phone.app.AppLineBadge
import com.linkly.idlescreen.phone.app.BadgeDotStyle
import com.linkly.idlescreen.phone.app.DateConfig
import com.linkly.idlescreen.phone.app.DrawToasts
import com.linkly.idlescreen.phone.app.IdleBody
import com.linkly.idlescreen.phone.app.IdleScreenLayout
import com.linkly.idlescreen.phone.app.IdleToast
import com.linkly.idlescreen.phone.app.LaunchBarItem
import com.linkly.idlescreen.phone.app.LaunchBarPayload
import com.linkly.idlescreen.phone.app.LauncherItem
import com.linkly.idlescreen.phone.app.MenuButton
import com.linkly.idlescreen.phone.app.RenderNode
import com.linkly.idlescreen.phone.app.SecondaryDisplayHost
import com.linkly.idlescreen.phone.app.SecondaryScreenContent
import com.linkly.idlescreen.phone.app.SecondaryScreenController
import com.linkly.idlescreen.phone.app.SecondaryScreenEntry
import com.linkly.idlescreen.phone.app.StatusBarCardLogos
import com.linkly.idlescreen.phone.app.StatusBarPayload
import com.linkly.idlescreen.phone.app.SystemIcon
import com.linkly.idlescreen.phone.app.SystemLine
import com.linkly.idlescreen.phone.app.TimeConfig
import com.linkly.idlescreen.phone.app.WidgetPayload
import com.linkly.idlescreen.phone.app.WidgetSection
import com.linkly.idlescreen.phone.app.dumpModuleManifestDebug
import com.linkly.idlescreen.phone.plugin.*
import kotlinx.coroutines.delay
import kotlinx.serialization.json.*
import java.io.File
import kotlin.collections.plus

//private sealed class ActiveApp {
//    object IDLE : ActiveApp()
//    object PAY : ActiveApp()
//    data class MODULE(val appId: String) : ActiveApp()
//}

// Module Screen Handler
object ModuleUI {

    var modules_: List<BaseModule> = emptyList()
    fun setModules(moduleList: List<BaseModule>){
        modules_ = moduleList
    }


    var uiLaunchable: PluginUiLaunchable ? = null
    var screens = mutableListOf<PluginUiShowScreen>()
    fun getUiScreens(): List<PluginUiShowScreen> {
        val returnVal = screens.toList()
        screens.clear()
        return returnVal
    }
    fun clearUiScreens() {
        screens.clear()
    }
    fun clearUiScreenRequestIdle() {
        uiLaunchable = null
    }
    fun getUiScreenRequestIdle(): PluginUiLaunchable? {
        return uiLaunchable
    }

    // Lets use this object to allow my TMS t call here and clear the SS
    var ssCallback: () -> Unit = {}
    fun resetSecondaryScreen() {
        ssCallback()
    }
    fun onResetSecondaryScreen(callback: () -> Unit) {
        ssCallback = callback
    }

    // Single Module Screen Code
    @Volatile
    private var pendingShowScreen: PluginUiShowScreen? = null

    // Modules call this to request a module screen. Overwrites any previous pending screen.
    fun setUiShowScreen(screen: PluginUiShowScreen) {
        pendingShowScreen = screen
    }

    // PayAppController calls this to atomically take (drain) the pending screen.
    @Synchronized
    fun takeUiShowScreen(): PluginUiShowScreen? {
        val s = pendingShowScreen
        pendingShowScreen = null
        return s
    }

    fun clearUiShowScreen() {
        pendingShowScreen = null
    }


}



@Composable
fun SoftPosIdleScreen( theme: IdleScreenLayout) {
    val ctx = LocalContext.current


    //------------ New PayApp
    @Composable
    fun rememberPayControllerFromForegroundService(): PayAppController {
        val ctx = LocalContext.current

        // In-process fallback controller so UI keeps working even if the service can't bind.
        val fallbackScope = rememberCoroutineScope()
        val fallbackController = remember { PayAppController(fallbackScope) }

        var controller by remember { mutableStateOf<PayAppController?>(null) }

        DisposableEffect(Unit) {
            // Best-effort start; if it fails, we still have the fallback.
            runCatching { PayAppService.start(ctx) }

            val conn = object : ServiceConnection {
                override fun onServiceConnected(name: ComponentName, service: IBinder) {
                    val svc = (service as PayAppService.LocalBinder).getService()
                    controller = svc.controller
                    Log.d("PayApp", "Bound to PayAppService; using service controller")
                }

                override fun onServiceDisconnected(name: ComponentName) {
                    Log.w("PayApp", "PayAppService disconnected; falling back to in-process controller")
                    controller = null
                }
            }

            val ok = runCatching {
                ctx.bindService(
                    Intent(ctx, PayAppService::class.java),
                    conn,
                    Context.BIND_AUTO_CREATE
                )
            }.getOrDefault(false)

            if (!ok) {
                Log.w("PayApp", "Failed to bind PayAppService; using in-process controller")
            }

            onDispose {
                if (ok) runCatching { ctx.unbindService(conn) }
            }
        }

        // Always return something usable.
        return controller ?: fallbackController
    }
    // Logic Code for the PayApp
   // val appScope = rememberCoroutineScope()
   // val payController = remember { PayAppController(appScope) }

    // Old User Interface For the PayApp
    val payAppScreen: PayAppHost = DefaultPayAppHost


    val payController = rememberPayControllerFromForegroundService()


    // part of the Old PayAppScreen way
    val payUiRequest = payController.uiRequest.collectAsState(initial = PayUiRequest.None).value
    val payTransRec = payController.transRec.collectAsState(initial = null).value
    val payShowing = (payUiRequest is PayUiRequest.Show && payTransRec != null)


    // New....
    val screen by payController.screen.collectAsState(initial = PayScreen.Hidden)
    val isCovered = screen != PayScreen.Hidden




    //--------------------------------------------------------------------

    var isLauncherOpen by remember { mutableStateOf(false) }
   // var activeApp by remember { mutableStateOf<ActiveApp>(ActiveApp.IDLE) }
 //   var hasRunPowerUp by remember { mutableStateOf(false) }
  //  var isPowerUpComplete by remember { mutableStateOf(false) }
  //  var mpos2RequestModuleId by remember { mutableStateOf("") }

    // Reusable transaction record for PayApp; Idle owns it and can reuse it
    //val sharedTransRec = remember { TransRec() }

    // Should not be required when we have a default Theme built into the App.
    val defaultStatusBar: StatusBarPayload = remember {
        StatusBarPayload(
            systemLine = SystemLine(
                time = TimeConfig(show = true, format = "HH:mm"),
                date = DateConfig(show = true, format = "dd MMM yyyy"),
                menuButton = MenuButton(
                    icon = "☰",
                    action = Action(
                        type = ActionType.OPEN_APP_LAUNCHER
                    )
                )
            )
        )
    }

    // Default advertising: empty payload, modules/host can populate it later
    val defaultAdvertising: AdvertisingPayload = remember {
        AdvertisingPayload(onClick = null, items = emptyList())
    }

    //----------- IdleScreen Module Vars ----------
    val widgetsStateState = remember { mutableStateOf<List<WidgetPayload>>(emptyList()) }
    var widgetsState by widgetsStateState
    val widgetAutoDismissDeadlinesState = remember { mutableStateOf<Map<String, Long>>(emptyMap()) }
    var widgetAutoDismissDeadlines by widgetAutoDismissDeadlinesState
    val widgetsEnabledState = remember { mutableStateOf(true) }
    var widgetsEnabled by widgetsEnabledState
    val statusBarStateState = remember { mutableStateOf<StatusBarPayload?>(defaultStatusBar) }
    var statusBarState by statusBarStateState
    val launcherEntriesState = remember { mutableStateOf<List<LauncherItem>>(emptyList()) }
    var launcherEntries by launcherEntriesState
    val launchBarStateState = remember { mutableStateOf<LaunchBarPayload?>(LaunchBarPayload(items = emptyList())) }
    var launchBarState by launchBarStateState
    val launchBarPluginEntriesState = remember { mutableStateOf<List<LaunchBarItem>>(emptyList()) }
    var launchBarPluginEntries by launchBarPluginEntriesState
    val advertisingStateState = remember { mutableStateOf<AdvertisingPayload?>(defaultAdvertising) }
    var advertisingState by advertisingStateState
    val toastsStateState = remember { mutableStateOf<List<IdleToast>>(emptyList()) }
    var toastsState by toastsStateState
    val toastsEnabledState = remember { mutableStateOf(true) }
    var toastsEnabled by toastsEnabledState
    val widgetGridAutoColumnsState = remember { mutableStateOf(1) }
    var widgetGridAutoColumns by widgetGridAutoColumnsState

    // ---------- Secondary screen state: managed via a controller.
    // IMPORTANT: the controller must write into the same Compose state object that we read from,
    // otherwise pops/removals won't trigger recomposition and the secondary display won't clear.
    val secondaryScreensState = remember { mutableStateOf<List<SecondaryScreenEntry>>(emptyList()) }
    val secondaryScreenController = remember { SecondaryScreenController(entriesState = secondaryScreensState) }
    // Observe the full stack so updates/removals (including non-top entries) trigger a re-render.
    val secondaryScreenStack: List<SecondaryScreenEntry> = secondaryScreensState.value
    // helper to expose current active secondary screen entry for rendering
    val activeSecondaryEntry: SecondaryScreenEntry? = secondaryScreenController.activeEntry
    // State that the secondary-display Presentation reads (WidgetGrid content).
    val activeSecondaryContentState = remember { mutableStateOf<SecondaryScreenContent?>(null) }


    val moduleState = remember(
        widgetsStateState,
        widgetAutoDismissDeadlinesState,
        widgetsEnabledState,
        statusBarStateState,
        launcherEntriesState,
        launchBarStateState,
        launchBarPluginEntriesState,
        advertisingStateState,
        toastsStateState,
        toastsEnabledState,
        widgetGridAutoColumnsState,
        secondaryScreenController
    ) {
        ModuleIdleState(
            widgetsState = widgetsStateState,
            widgetAutoDismissDeadlines = widgetAutoDismissDeadlinesState,
            widgetsEnabled = widgetsEnabledState,
            statusBarState = statusBarStateState,
            launcherEntries = launcherEntriesState,
            launchBarState = launchBarStateState,
            launchBarPluginEntries = launchBarPluginEntriesState,
            advertisingState = advertisingStateState,
            toastsState = toastsStateState,
            toastsEnabled = toastsEnabledState,
            widgetGridAutoColumns = widgetGridAutoColumnsState,
            secondaryScreenController = secondaryScreenController
        )
    }

    // Implement how the modules will get stuff to us to put on the IdleScreen
    val moduleCallbacks = remember(ctx, payController, moduleState) {
        ModuleIdleCallbacks(ctx, payController, moduleState)
    }

    // Keep it synced with the controller's active entry by mirroring the top RenderNode
    // into a single-item WidgetGrid.
    LaunchedEffect(activeSecondaryEntry, secondaryScreenStack) {
        val showLastOnly = theme.style.secondaryScreen?.showLastOnly ?: true
        activeSecondaryContentState.value = secondaryScreenController.buildGridContent(showLastOnly = showLastOnly)
    }

    // Register the module Callbacks once only
    LaunchedEffect(Unit) {
        PluginManager.registerIdleHostCallbacks(moduleCallbacks)

        // Single Screen from Module used by new PayAppController.
        ModuleUI.setModules(PayAppModuleRegistry.getOrCreateModules())

        val langStrings  = PluginManager.getLanguageStringsFromModules()
        Dictionary.setGlobalMap(langStrings)
        Dictionary.setLanguage("en")
        Log.d("LangStrings", "Loaded language strings: $langStrings")



        payController.startPowerUp3()
    }
    // Create all of the Modules the app has defined.
    val modules = remember(Unit) {
        PayAppModuleRegistry.getOrCreateModules()
    }


    //----------- Helper Functions for our IdleScreen implementation ------------
    fun openAppLauncher() {   isLauncherOpen = true }
    fun closeAppLauncher() {  isLauncherOpen = false }
    fun callModule(action: Action) {
        payController.handleModuleAction(action)
    }
    fun launchViaModule(actionToLaunch: Action, rawAppId: String): Boolean {
        return payController.launchModuleScreen(actionToLaunch, rawAppId)
    }
    fun launchApp(action: Action) {
        val rawAppId = action.appId?.trim().orEmpty()
        if (rawAppId.isNotBlank() && launchViaModule(action, rawAppId)) {
            closeAppLauncher()
            //activeApp = ActiveApp.IDLE
        }
    }

    val dispatch: (Action?) -> Unit = { action ->
        when (action?.type) {
            ActionType.OPEN_APP_LAUNCHER -> {   openAppLauncher()  }
            ActionType.LAUNCH_APP -> {   launchApp(action)   }
            ActionType.CALL_MODULE -> {  callModule(action)  }
            null -> {}
        }
    }

    @Composable
    fun OpenLauncher(launcherEntries: List<LauncherItem>,) {

        AppLauncher(
            launchBar = launcherEntries,
            onDismiss = { closeAppLauncher() },
            onLaunch = { item ->
                closeAppLauncher()
                val action = Action(
                    type = ActionType.LAUNCH_APP,
                    appId = item?.moduleId,
                    reason = item?.id
                )
                dispatch(action)
            }
        )
    }

    // --- Secondary display wiring (real Android secondary display) ---
    val secondaryDisplayHost = remember {
        SecondaryDisplayHost(
            context = ctx,
            idleTheme = theme,
            activeContentState = activeSecondaryContentState,
            dispatch = dispatch,
        )
    }
    // Put a callback into the ModuleUI object to allow it to clear the secondary screen
    ModuleUI.onResetSecondaryScreen {
        secondaryScreenController.clearAll()
    }

    LaunchedEffect(Unit) {
        secondaryDisplayHost.start()
    }
    DisposableEffect(Unit) {
        onDispose { secondaryDisplayHost.stop() }
    }

   //------ Our actual Renderer

    Box(Modifier.fillMaxSize()) {
        IdleBody(
            theme = theme,
            widgetsState = widgetsState,
            statusBarState = statusBarState,
            advertisingState = advertisingState,
            launchBarState = launchBarState,
            launchBarPluginEntries = launchBarPluginEntries,
            modules = modules,
            badges = moduleCallbacks.getStatusBarBadges(),
            setWidgetGridAutoColumns = { widgetGridAutoColumns = it },
            dispatch = dispatch,
            launcherState = isLauncherOpen,

            // Tell the IdleBody, we dont need it to render anything as we are in a sale.
            isCovered = isCovered

        )
        PayOverlayHost(
            screen = screen,
            controller = payController,
            modifier = Modifier.fillMaxSize()
        )

        if (isLauncherOpen) {
            OpenLauncher(launcherEntries)
        }

    }
    if (toastsEnabled && toastsState.isNotEmpty()) {
        DrawToasts(
            theme = theme,
            dispatch = dispatch,
            toastsState = toastsState,
            onClearToast = { id -> toastsState = toastsState.filterNot { it.id == id } }
        )
    }


    // PayController test that still calls the old PayAppScreen
    //---- Show PayApp Screen if we are being asked to by the PayController.
    if (payUiRequest is PayUiRequest.Show && payTransRec != null) {

        Log.d("IdleHost", "Showing PayUiRequest.Show = ${payTransRec.tamounts.amount}")

        payAppScreen.PayAppSurface(
            transRec = payTransRec,
            powerUpOnly = payUiRequest.reason == "POWER_UP",
            isPowerUpComplete = true,
            onFinished = {
                payController.finish()
             //   activeApp = ActiveApp.IDLE
                //   checkPayAppReturn()
            },
            onEventComplete = { /* optional */ }
        )
    }

    }



