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
import com.linkly.idlescreen.phone.PayApp.PayUiRequest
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

private sealed class ActiveApp {
    object IDLE : ActiveApp()
    object PAY : ActiveApp()
    data class MODULE(val appId: String) : ActiveApp()
}

// Module Screen Handler
object ModuleUI {
    var uiLaunchable: PluginUiLaunchable ? = null
    var screens = mutableListOf<PluginUiShowScreen>()
    fun getUiScreens(): List<PluginUiShowScreen> {
        val returnVal = screens.toList()
        screens.clear()
        return returnVal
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

    // User Interface For the PayApp
    val payAppScreen: PayAppHost = DefaultPayAppHost
    val payController = rememberPayControllerFromForegroundService()

    val payUiRequest = payController.uiRequest.collectAsState(initial = PayUiRequest.None).value
    val payTransRec = payController.transRec.collectAsState(initial = null).value

    val payShowing = (payUiRequest is PayUiRequest.Show && payTransRec != null)

    //--------------------------------------------------------------------

    var isLauncherOpen by remember { mutableStateOf(false) }
    var activeApp by remember { mutableStateOf<ActiveApp>(ActiveApp.IDLE) }
    var hasRunPowerUp by remember { mutableStateOf(false) }
    var isPowerUpComplete by remember { mutableStateOf(false) }
    var mpos2RequestModuleId by remember { mutableStateOf("") }

    // Reusable transaction record for PayApp; Idle owns it and can reuse it
    val sharedTransRec = remember { TransRec() }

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
    var widgetsState by remember { mutableStateOf<List<WidgetPayload>>(emptyList()) }
    // Track auto-dismiss deadlines per widget appId (epoch millis when the widget should be removed).
    var widgetAutoDismissDeadlines by remember { mutableStateOf<Map<String, Long>>(emptyMap()) }
    var widgetsEnabled by remember { mutableStateOf(true) }
    var statusBarState by remember { mutableStateOf<StatusBarPayload?>(defaultStatusBar) }
    var launcherEntries by remember { mutableStateOf<List<LauncherItem>>(emptyList()) }
    var launchBarState by remember { mutableStateOf<LaunchBarPayload?>(LaunchBarPayload(items = emptyList())) }
    var launchBarPluginEntries by remember { mutableStateOf<List<LaunchBarItem>>(emptyList()) }
    var advertisingState by remember { mutableStateOf<AdvertisingPayload?>(defaultAdvertising) }
    var toastsState by remember { mutableStateOf<List<IdleToast>>(emptyList()) }
    var toastsEnabled by remember { mutableStateOf(true) }
    var widgetGridAutoColumns by remember { mutableStateOf(1) }

    var idleCardReadEnabled by remember { mutableStateOf(false) }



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


    // Implement how the modules will get stuff to us to put on the IdleScreen
    val moduleCallbacks = remember {
        object : ModuleCallbacks {

            override fun stopCardReader(){
                Log.d("IdleHostCallbacks", "stopCardReader")
                idleCardReadEnabled = true
            }
            override fun startIdleCardRead(msr:Boolean, contactless: Boolean){
                Log.d("IdleHostCallbacks", "startIdleCardRead")
                idleCardReadEnabled = false
            }
            override fun setUiScreenRequest(uiRequest: PluginUiShowScreen){
                ModuleUI.screens.add(uiRequest)
            }
            override fun setUiScreenRequestIdle(uiRequest: PluginUiLaunchable){
                ModuleUI.uiLaunchable = uiRequest
            }


            override fun setWidgetsEnabled(enabled: Boolean) {
                widgetsEnabled = enabled
                if (!enabled) {
                    widgetsState = emptyList()
                }
            }

            override fun updateWidget(
                appId: String,
                newRender: RenderNode,
                onClick: Action?,
                spanColumns: Int,
                section: WidgetSection,
                pinToTop: Boolean,
                pinToBottom: Boolean,
                backgroundColor: String?,
                showBorder: Boolean?,
                autoDismissAfterMs: Long?,
            ) {
                if (!widgetsEnabled) return
                val now = System.currentTimeMillis()
                val hasMatch = widgetsState.any { widget: WidgetPayload -> widget.appId == appId }

                // Update or insert the widget payload
                widgetsState = if (hasMatch) {
                    widgetsState.map { widget: WidgetPayload ->
                        if (widget.appId == appId) widget.copy(
                            render = newRender,
                            onClick = onClick ?: widget.onClick,
                            spanColumns = spanColumns,
                            section = section,
                            pinToTop = pinToTop,
                            pinToBottom = pinToBottom,
                            backgroundColor = backgroundColor ?: widget.backgroundColor,
                            showBorder = showBorder ?: widget.showBorder,
                            autoDismissAfterMs = autoDismissAfterMs ?: widget.autoDismissAfterMs,
                        ) else widget
                    }
                } else {
                    widgetsState + WidgetPayload(
                        appId = appId,
                        render = newRender,
                        onClick = onClick,
                        spanColumns = spanColumns,
                        section = section,
                        pinToTop = pinToTop,
                        pinToBottom = pinToBottom,
                        backgroundColor = backgroundColor,
                        showBorder = showBorder,
                        autoDismissAfterMs = autoDismissAfterMs,
                    )
                }

                // Maintain auto-dismiss deadlines map in sync with the latest timeout config.
                widgetAutoDismissDeadlines = widgetAutoDismissDeadlines.toMutableMap().apply {
                    when (val timeout = autoDismissAfterMs ?: widgetsState.firstOrNull { it.appId == appId }?.autoDismissAfterMs) {
                        null -> remove(appId) // no timeout requested
                        else -> put(appId, now + timeout.coerceAtLeast(0L))
                    }
                }
            }
            override fun removeWidget(appId: String) {
                widgetsState = widgetsState.filterNot { widget: WidgetPayload -> widget.appId == appId }
                // Clear any pending auto-dismiss deadline for this widget.
                widgetAutoDismissDeadlines = widgetAutoDismissDeadlines - appId
            }

            override fun removeAllWidgets() {
                widgetsState = emptyList()
                widgetAutoDismissDeadlines = emptyMap()
            }

            override fun updateStatusBarBadge(
                key: String,
                icon: String?,
                text: String?,
                onClick: Action?,
                badgeValue: Int?,
                badgeDotStyleOverride: BadgeDotStyle?,
            ) {
                statusBarState = statusBarState?.let { sb ->
                    val current = sb.appLine
                    val existingBadges = current?.badges.orEmpty()

                    // Treat blank icon strings as "no icon" at render time; store as empty string.
                    val normalizedIcon: String = icon?.takeIf { it.isNotBlank() } ?: ""

                    val updatedBadges = existingBadges.map { badge ->
                        if (badge.name == key) {
                            badge.copy(
                                icon = normalizedIcon.ifBlank { badge.icon },
                                text  = text ?: badge.text,
                                onClick = onClick ?: badge.onClick,
                                badgeDotValue = badgeValue ?: badge.badgeDotValue,
                                // Only override the dot style when a new override is provided;
                                // otherwise keep the existing per-badge override.
                                badgeDotStyleOverride = badgeDotStyleOverride ?: badge.badgeDotStyleOverride,
                            )
                        } else badge
                    }

                    val hasMatch = existingBadges.any { it.name == key }
                    val finalBadges = if (!hasMatch) {
                        updatedBadges + AppLineBadge(
                            name = key,
                            icon = normalizedIcon,
                            text = text ?: key,
                            onClick = onClick,
                            badgeDotValue = badgeValue,
                            badgeBelowIcon = false,
                            badgeDotStyleOverride = badgeDotStyleOverride,
                        )
                    } else {
                        updatedBadges
                    }

                    sb.copy(appLine = AppLine(badges = finalBadges))
                }
            }
            override fun removeStatusBarBadge(key: String) {
                statusBarState = statusBarState?.let { sb ->
                    val current = sb.appLine
                    if (current == null) return@let sb

                    val filteredBadges = current.badges.filterNot { it.name == key }
                    sb.copy(appLine = AppLine(badges = filteredBadges))
                }
            }

            override fun setStatusBarBadgesEnabled(enabled: Boolean) {
                statusBarState = statusBarState?.copy(showBadges = enabled)
                    ?: StatusBarPayload(showBadges = enabled)
            }

            override fun getStatusBarBadges(): List<AppLineBadge> {
                return statusBarState?.appLine?.badges ?: emptyList()
            }
            override fun clearStatusBarBadges() {
                statusBarState = statusBarState?.copy(appLine = AppLine(badges = emptyList()))
            }

            override fun addSystemIcon(name: String, icon: String, text: String?) {
                statusBarState = statusBarState?.let { sb ->
                    val sys = sb.systemLine ?: SystemLine()
                    val icons = sys.systemIcons
                    // Store text, but only the icon is rendered in StatusBar
                    val updated = icons.filterNot { it.name == name } + SystemIcon(
                        name = name,
                        icon = icon,
                        text = text
                    )
                    sb.copy(systemLine = sys.copy(systemIcons = updated))
                }
            }
            override fun removeSystemIcon(name: String) {
                statusBarState = statusBarState?.let { sb ->
                    val sys = sb.systemLine ?: return@let sb
                    val updated = sys.systemIcons.filterNot { it.name == name }
                    sb.copy(systemLine = sys.copy(systemIcons = updated))
                }
            }
            override fun setStatusBarCardLogos(cfg: StatusBarCardLogos) {
                statusBarState = statusBarState?.copy(cardLogos = cfg)
                    ?: StatusBarPayload(cardLogos = cfg)
            }

            // persistent JSON vars backed by SharedPreferences
            private val prefs = ctx.getSharedPreferences("plugin_vars", Context.MODE_PRIVATE)
            private val json = Json { ignoreUnknownKeys = true }

            override fun loadModuleVars(pluginId: String): JsonObject? {
                val raw = prefs.getString(pluginId, null) ?: return null
                val base = try {
                    json.decodeFromString(JsonObject.serializer(), raw)
                } catch (e: Exception) {
                    Log.w("IdleHostCallbacks", "Failed to decode plugin vars for $pluginId", e)
                    return null
                }

                // Fix the Vars so that we have the vars we should have got form TMS if they are not there.

                if (!base.containsKey("firstTimeRun")) {
                    val module = PayAppModuleRegistry.getModuleById(pluginId)
                    return buildJsonObject {
                        put("firstTimeRun", false)
                     //   put("mustHaveMerchantPassword",  module?.enginePlugin?.manifest?.mustHaveMerchantPassword ?: false)
                        put("requiresMerchantPassword",  module?.manifest?.mustHaveMerchantPassword ?: false)
                        put("onlyLaunchIfStandalone",  module?.manifest?.onlyLaunchIfStandalone ?: false)
                        put("widgetNodeName",  "")
                        put("widgetFileName",  "")
                        put("allowWidget", module?.manifest?.supportWidgets ?: false)
                        put("allowBadge", module?.manifest?.supportBadges ?: false)
                        put("allowToasts", module?.manifest?.supportToasts ?: false)
                        put("moduleEnabled", true)

                    }
                }

                // If mustHaveMerchantPassword already present, just return as-is.
                if (base.containsKey("mustHaveMerchantPassword")) {
                    return base
                }

                // Otherwise, look up the module manifest and default the flag from there.
                val manifestFlag = try {
                    val module = PayAppModuleRegistry.getModuleById(pluginId)
                    module?.manifest?.mustHaveMerchantPassword ?: false


                } catch (e: Exception) {
                    Log.w("IdleHostCallbacks", "Failed to resolve manifest for $pluginId", e)
                    false
                }

                return buildJsonObject {
                    base.forEach { (k, v) -> put(k, v) }
                    put("mustHaveMerchantPassword", manifestFlag)
                }
            }
            override fun storeModuleVars(pluginId: String, vars: JsonObject) {
                val raw = try {
                    json.encodeToString(JsonObject.serializer(), vars)
                } catch (e: Exception) {
                    Log.w("IdleHostCallbacks", "Failed to encode plugin vars for $pluginId", e)
                    return
                }
                prefs.edit().putString(pluginId, raw).apply()
            }
            override fun setLauncherEntry(category: String, screen: LaunchableScreen) {
                removeLauncherEntry(screen)
                val newLaunchEntry = LauncherItem(
                    label = screen.label ?: "",
                    icon = screen.icon ?: "",
                    id = screen.id,
                    moduleId = screen.moduleId ?: "",
                    category = category
                )
                launcherEntries += newLaunchEntry
            }
            override fun removeLauncherEntry(screen: LaunchableScreen)
            {
                launcherEntries = launcherEntries.filterNot { entry ->
                    entry.id == screen.id && entry.moduleId == screen.moduleId
                }
            }

            override fun setLaunchBarEntry(id: String, screen: LaunchableScreen){

                // Use a stable unique key per (module, screen). Labels can collide.
                val moduleId = screen.moduleId
                val screenId = screen.id
                val key = listOfNotNull(moduleId, screenId).joinToString(":")

                // Remove any existing entry for this exact key, then add/replace.
                launchBarPluginEntries = launchBarPluginEntries.filterNot { it.id == key }

                val item = LaunchBarItem(
                    id = key,
                    appId = moduleId,
                    icon = screen.icon ?: "",
                    label = screen.label,
                    onClick = Action(
                        type = ActionType.LAUNCH_APP,
                        appId = moduleId,
                        reason = screenId
                    )
                )
                launchBarPluginEntries = launchBarPluginEntries + item
            }
            override  fun removeLaunchBarEntry(screen: LaunchableScreen){
                val moduleId = screen.moduleId
                val screenId = screen.id
                val key = listOfNotNull(moduleId, screenId).joinToString(":")

                launchBarPluginEntries = launchBarPluginEntries.filterNot { it.id == key }
            }
            override  fun updateLaunchBarDotValue(id: String, screen: LaunchableScreen, dotValue: Int?, dotStyle: BadgeDotStyle?, )
             {
                val moduleId = screen.moduleId
                val screenId = screen.id
                val key = listOfNotNull(moduleId, screenId).joinToString(":")

                launchBarPluginEntries = launchBarPluginEntries.map { item ->
                    if (item.id == key) {
                        item.copy(
                            dotValue = dotValue,
                            badge = dotValue,
                            badgeDotStyleOverride = dotStyle
                        )
                    } else item
                }
             }

            override fun clearLaunchBarEntries() {
                launchBarPluginEntries = emptyList()
            }


            override fun doMpos2Request(mpos2Request: CommonRequestProperties, id: String) {
                Log.d("IdleHostCallbacks", "doMpos2Request: $mpos2Request")

                mpos2RequestModuleId =  id
                // Delegate MPOS2 -> TransRec translation to the shared mapper.
//                val ok = Mpos2ToTransRec.applyToTransRec(mpos2Request, sharedTransRec)
//                if (!ok) {
//                    Log.w("IdleHostCallbacks", "Unsupported or invalid MPOS2 request: $mpos2Request")
//                    return
//                }
                sharedTransRec.tamounts.amount= when(mpos2Request) {
                    is TransactionRequest -> {
                        mpos2Request.amount
                    }

                    else -> 0
                }!!
      //          sharedTransRec.tamounts.amount = mpos2Request.requestType.

                // Now that sharedTransRec has been populated, switch the UI
                // into PAY so the PayApp state machine can run the sale.
                isLauncherOpen = false
                isPowerUpComplete = true   // ensure normal sale, not POWER_UP


              //    activeApp = ActiveApp.PAY


                payController.startSale(sharedTransRec, reason = id)


                Log.d(
                    "IdleHostCallbacks",
                    "MPOS2 translated, entering PAY: amount=${sharedTransRec.tamounts.amount}"
                )
            }
            override fun updatePosDialog(
                line1: String,
                line2: String,
                okButton: Boolean,
                cancelButton: Boolean,
                noButton: Boolean,
                yesButton: Boolean,
                inputButton: Boolean
            ) {
                // For now just log; later you can wire this into a POS dialog UI.
                Log.d("IdleHostCallbacks", "updatePosDialog: $line1 | $line2")
            }

            override fun setToastsEnabled(enabled: Boolean) {
                toastsEnabled = enabled
                if (!enabled) {
                    toastsState = emptyList()
                }
            }

            override fun addToast(toast: IdleToast) {
                if (!toastsEnabled) return
                toastsState = toastsState + toast
            }
            override fun removeToast(id: String) {
                toastsState = toastsState.filterNot { it.id == id }
            }
            override fun removeToastsByOwner(ownerModuleId: String) {
                toastsState = toastsState.filterNot { it.ownerModuleId == ownerModuleId }
            }
            override fun getToastCountForOwner(ownerModuleId: String): Int {
                return toastsState.count { it.ownerModuleId == ownerModuleId }
            }

            override fun updateAdvertisingItems(newItems: List<AdItem>, onClick: Action?) {
                advertisingState = advertisingState?.copy(
                    items = newItems,
                    onClick = onClick ?: advertisingState?.onClick
                ) ?: AdvertisingPayload(onClick = onClick, items = newItems)
            }
            override fun appendAdvertisingItems(extraItems: List<AdItem>) {
                advertisingState = advertisingState?.let { adv ->
                    adv.copy(items = adv.items + extraItems)
                } ?: AdvertisingPayload(onClick = defaultAdvertising.onClick, items = extraItems)
            }
            override fun setAdvertisingImage(file: String, durationMs: Long?, onClick: Action?) {
                val item = AdItem(
                    type = AdType.IMAGE,
                    file = file,
                    durationMs = durationMs
                )
                advertisingState = AdvertisingPayload(
                    onClick = onClick,
                    items = listOf(item)
                )
            }
            override fun setOrAppendAdvertisingImage(file: String, durationMs: Long?, onClick: Action?) {
                val item = AdItem(
                    type = AdType.IMAGE,
                    file = file,
                    durationMs = durationMs
                )
                advertisingState = advertisingState?.let { adv ->
                    adv.copy(items = adv.items + item)
                } ?: AdvertisingPayload(
                    onClick = onClick,
                    items = listOf(item)
                )
            }
            override fun setAdvertisingImageClick(onClick: Action?) {
                advertisingState = advertisingState?.copy(onClick = onClick)
                    ?: advertisingState
            }

            // Card logos are now delivered via setStatusBarCardLogos and stored in statusBarState,
            // so we no longer keep a separate cardLogosState here.
            override fun updateCardLogos(newLogos: List<CardLogo>) {
                // No-op or hook for future global logo row; currently unused.
            }

            override fun addSecondaryScreen(ownerModuleId: String, node: RenderNode,
                                            removeOnExit: Boolean, screenName: String?, width:Int) {
                secondaryScreenController.addSecondaryScreen(
                    ownerId = ownerModuleId, node = node,
                    removeOnExit = removeOnExit,
                    screenName = screenName,
                    width = width)
            }

            // remove by ModuleId and/or name
            override fun removeSecondaryScreen(ownerModuleId: String, screenName: String?) {
                secondaryScreenController.removeSecondaryScreen(ownerId = ownerModuleId, screenName = screenName)
            }

            // remove by Name.
            override fun removeSecondaryScreen(screenName: String?) {
                secondaryScreenController.removeSecondaryScreen(ownerId = "", screenName = screenName)
            }

            override fun updateSecondaryScreen(ownerModuleId: String, node: RenderNode, screenName: String?) {
                secondaryScreenController.updateSecondaryScreen(ownerId = ownerModuleId, node = node, screenName)
            }

            override fun getWidgetGridAutoColumns(): Int = widgetGridAutoColumns
        }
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
    }
    // Create all of the Modules the app has defined.
    val modules = remember(Unit) {
        PayAppModuleRegistry.getOrCreateModules()
    }

    // After modules are created, run a one-time PayApp power-up sequence by
    // entering PAY in power-up-only mode once. PayAppScreen's POWER_UP state
    // is responsible for calling PluginManager.onPowerUp() and then exiting
    // back to Idle via its END state.
    LaunchedEffect(modules) {
        if (!hasRunPowerUp) {

            // Dump all module manifests to filesDir/manifests on startup for inspection
            val outputDir = ctx.filesDir?.let { File(it, "manifests") }
            if (outputDir != null) {
                if (!outputDir.exists()) {
                    outputDir.mkdirs()
                }
                modules.forEach { wrapper ->
                    val manifest = wrapper.manifest
                    dumpModuleManifestDebug(
                        moduleId = manifest.moduleId,
                        toLogcat = false,
                        toFile = true,
                        outputDir = outputDir,
                        fileName = null
                    )
                }
            }

            hasRunPowerUp = true
            isPowerUpComplete = false

            payController.startPowerUp(sharedTransRec)

        }
    }

    //----------- Helper Functions for our IdleScreen implementation ------------
    fun checkPayAppReturn(){
        val mid = mpos2RequestModuleId
        if (mpos2RequestModuleId != "")
        {
            mpos2RequestModuleId = ""
            modules.forEach {module ->
                if (module.moduleEnabled) {
                    if (module.manifest.moduleId == mid)
                        module.onPayAppReturn(sharedTransRec)
                }
            }
        }
    }
    fun sendHealthMessage() {
        val json = Json { prettyPrint = false }
        val modulesJson = buildJsonObject {
            modules.forEach { module ->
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
        modules.forEach {module ->
           // val engine = module
            if (module.moduleEnabled) {
                if (module.manifest.registeredEntryPoints.contains(ModuleEntryPoints.OnHealthMessageResponse)) {
                    module.onHealthMessageResponse(healthResponse)
                }
            }
        }
    }
    fun checkPeriodicTimers() {
        val now = System.currentTimeMillis()
        val due = PluginManager.pollDueTimers(now)
        if (due.isNotEmpty()) {
            due.forEach { timer ->
                val module = PayAppModuleRegistry.getModuleById(timer.ownerModuleId)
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
        if (widgetAutoDismissDeadlines.isNotEmpty()) {
            val (expiredIds, activeIds) = widgetAutoDismissDeadlines.entries.partition { it.value <= now }
            if (expiredIds.isNotEmpty()) {
                val expiredSet = expiredIds.map { it.key }.toSet()
                widgetsState = widgetsState.filterNot { it.appId in expiredSet }
                widgetAutoDismissDeadlines = activeIds.associate { it.toPair() }
            }
        }
    }
    fun openAppLauncher() {   isLauncherOpen = true }
    fun closeAppLauncher() {  isLauncherOpen = false }
    fun callModule(action: Action) {
        modules.forEach { module ->
            if (module.manifest.moduleId == action.appId) {
                module.onActionClicked(action)
                return@forEach
            }
        }
    }
    fun launchViaModule(actionToLaunch: Action, rawAppId: String): Boolean {
        val plugin = modules.firstOrNull { wrapper ->
            wrapper.manifest.moduleId.equals(rawAppId, ignoreCase = true)
        }
        return if (plugin != null) {
            plugin.onLaunchScreen(actionToLaunch)
            activeApp = ActiveApp.MODULE(rawAppId)
            true
        } else false
    }
    fun launchApp(action: Action) {
        val rawAppId = action.appId?.trim().orEmpty()
        if (rawAppId.isNotBlank() && launchViaModule(action, rawAppId)) {
            closeAppLauncher()
            activeApp = ActiveApp.MODULE(rawAppId)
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

    // Periodically (every 60s) fire the OnHealthMessageBuild entry point for
    // all modules that register it, aggregate their health JSON keyed by
    // pluginId, and dump the composed health message to console.
    LaunchedEffect(Unit) {
        while (true) {
            delay(60_000L)
            sendHealthMessage()
        }
    }
    // 3-second resolution timer dispatcher for modules
    LaunchedEffect(modules) {
        while (true) {
            checkPeriodicTimers()
            delay(3_000L)
        }
    }


    //------ Our actual Renderer

    Box(Modifier.fillMaxSize()) {
        when (val app = activeApp) {
            is ActiveApp.IDLE -> {
                // Hack to allow the Launched App to start a new sale....
          //      checkPayAppReturn()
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
                    isCovered = payShowing

                )
                if (isLauncherOpen) {
                    OpenLauncher(launcherEntries)
                }
             }
            is ActiveApp.PAY -> {
//                payAppHost.PayAppSurface(
//                    transRec = sharedTransRec,
//                    powerUpOnly = !isPowerUpComplete,
//                    isPowerUpComplete = isPowerUpComplete,
//                    onFinished = { activeApp = ActiveApp.IDLE },
//                    onEventComplete = { }
//                )
            }
            is ActiveApp.MODULE -> {

                //--- We Render Launchable Module Screens here.
                val launchable = remember(app.appId) {
                    ModuleUI.getUiScreenRequestIdle()
                }
                if (launchable != null) {
                    launchable.Content(
                        modifier = Modifier,
                        onExit = {
                            activeApp = ActiveApp.IDLE
                            ModuleUI.clearUiScreenRequestIdle()
                        })
                } else {
                    activeApp = ActiveApp.IDLE
                }
            }
        }

        // New PayController test...

        //---- Show PayApp Screen if we are being asked to by the PayController.
        if (payUiRequest is PayUiRequest.Show && payTransRec != null) {

            Log.d("IdleHost", "Showing PayUiRequest.Show = ${payTransRec.tamounts.amount}")

            payAppScreen.PayAppSurface(
                transRec = payTransRec,
                powerUpOnly = payUiRequest.reason == "POWER_UP",
                isPowerUpComplete = isPowerUpComplete,
                onFinished = {
                    payController.finish()
                    activeApp = ActiveApp.IDLE
                    checkPayAppReturn()

                             },
                onEventComplete = { /* optional */ }
            )
        }



        if (toastsEnabled && toastsState.isNotEmpty()) {
            DrawToasts(
                theme = theme,
                dispatch = dispatch,
                toastsState = toastsState,
                onClearToast = { id -> toastsState = toastsState.filterNot { it.id == id } }
            )
        }
    }
}
