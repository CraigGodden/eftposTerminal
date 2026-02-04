package com.linkly.idlescreen.phone.app

import android.util.Log
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.linkly.idlescreen.phone.PayApp.Mpos2ToTransRec
import com.linkly.idlescreen.phone.PayApp.TransRec
import com.linkly.idlescreen.phone.components.AppLauncher
import com.linkly.idlescreen.phone.components.resolveThemeColor
import com.linkly.idlescreen.phone.components.toColor
import com.linkly.idlescreen.phone.plugin.*
import kotlinx.coroutines.delay
import kotlinx.serialization.json.*
import com.linkly.idlescreen.phone.app.BadgeDotStyle
import kotlin.text.get

private sealed class ActiveApp {
    object IDLE : ActiveApp()
    object PAY : ActiveApp()
    data class MODULE(val appId: String) : ActiveApp()
}

@Composable
fun IdleScreen(
    theme: IdleScreenLayout,
    payAppHost: PayAppHost = DefaultPayAppHost,
    launcherHost: LauncherHost = DefaultLauncherHost
) {
 //  val assetsBasePath = "idle"

    // Default status bar state, used instead of payload-driven statusBar
    val defaultStatusBar: StatusBarPayload? = remember {
        StatusBarPayload(
            systemLine = SystemLine(

            time = TimeConfig(show = true, format = "HH:mm"),
            date = DateConfig(show = true, format = "dd MMM yyyy"),
            menuButton = MenuButton(
                icon = "icons/icons8-menu-40.png",
                action = Action(
                    type = ActionType.OPEN_APP_LAUNCHER
                )
            )
        )
       )
    }

    // Default advertising: empty payload, modules/host can populate it later
    val defaultAdvertising: AdvertisingPayload? = remember {
        AdvertisingPayload(onClick = null, items = emptyList())
    }

    val ctx = LocalContext.current
    var isLauncherOpen by remember { mutableStateOf(false) }
    var activeApp by remember { mutableStateOf<ActiveApp>(ActiveApp.IDLE) }
    var hasRunPowerUp by remember { mutableStateOf(false) }
    var isPowerUpComplete by remember { mutableStateOf(false) }

    var mpos2RequestModuleId by remember { mutableStateOf("") }

    // Reusable transaction record for PayApp; Idle owns it and can reuse it
    val sharedTransRec = remember { TransRec() }

    // Local mutable copies so they can be updated incrementally
    var widgetsState by remember { mutableStateOf<List<WidgetPayload>>(emptyList()) }
    // Track auto-dismiss deadlines per widget appId (epoch millis when the widget should be removed).
    var widgetAutoDismissDeadlines by remember { mutableStateOf<Map<String, Long>>(emptyMap()) }
    var widgetsEnabled by remember { mutableStateOf(true) }
    var launchBarState by remember { mutableStateOf<LaunchBarPayload?>(LaunchBarPayload(items = emptyList())) }
    var statusBarState by remember { mutableStateOf<StatusBarPayload?>(defaultStatusBar) }
    var launcherEntries by remember { mutableStateOf<Map<String, LauncherEntry>>(emptyMap()) }
 //   var launchBarPluginEntries by remember { mutableStateOf<Map<String, LaunchBarItem>>(emptyMap()) }
    var launchBarPluginEntries by remember { mutableStateOf<List<LaunchBarItem>>(emptyList()) }

    var advertisingState by remember { mutableStateOf<AdvertisingPayload?>(defaultAdvertising) }

    // list of active toasts from modules
    var toastsState by remember { mutableStateOf<List<IdleToast>>(emptyList()) }
    var toastsEnabled by remember { mutableStateOf(true) }

    // Secondary screen state: managed via a controller.
    // IMPORTANT: the controller must write into the same Compose state object that we read from,
    // otherwise pops/removals won't trigger recomposition and the secondary display won't clear.
    val secondaryScreensState = remember { mutableStateOf<List<SecondaryScreenEntry>>(emptyList()) }
    val secondaryScreenController = remember { SecondaryScreenController(entriesState = secondaryScreensState) }

    // Track the current autoColumns value computed by WidgetGrid so
    // non-composable callbacks can expose it to modules.
    var widgetGridAutoColumns by remember { mutableStateOf(1) }

    // Implement how the modules will get stuff to us to put on the IdleScreen
    val moduleCallbacks = remember {
        object : ModuleCallbacks {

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

            override fun updateStatusBarTime(show: Boolean?, format: String?, icon: String?) {
                statusBarState = statusBarState?.let { sb ->
                    val oldSys = sb.systemLine ?: SystemLine()
                    val oldTime = oldSys.time ?: TimeConfig()
                    val newTime = oldTime.copy(
                        show = show ?: oldTime.show,
                        format = format ?: oldTime.format,
                        icon = icon ?: oldTime.icon
                    )
                    sb.copy(systemLine = oldSys.copy(time = newTime))
                } ?: StatusBarPayload(
                    systemLine = SystemLine(
                        time = TimeConfig(
                            show = show ?: true,
                            format = format,
                            icon = icon
                        )
                    )
                )
            }



            override fun updateStatusBarDate(show: Boolean?, format: String?, icon: String?) {
                statusBarState = statusBarState?.let { sb ->
                    val oldSys = sb.systemLine ?: SystemLine()
                    val oldDate = oldSys.date ?: DateConfig()
                    val newDate = oldDate.copy(
                        show = show ?: oldDate.show,
                        format = format ?: oldDate.format,
                        icon = icon ?: oldDate.icon
                    )
                    sb.copy(systemLine = oldSys.copy(date = newDate))
                } ?: StatusBarPayload(
                    systemLine = SystemLine(
                        date = DateConfig(
                            show = show ?: false,
                            format = format,
                            icon = icon
                        )
                    )
                )
            }

            override fun setStatusBarBanner(banner: StatusBarBanner?) {
                statusBarState = statusBarState?.copy(topBanner = banner)
                    ?: StatusBarPayload(topBanner = banner)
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
                        put("requiresMerchantPassword",  module?.enginePlugin?.manifest?.mustHaveMerchantPassword ?: false)
                        put("onlyLaunchIfStandalone",  module?.enginePlugin?.manifest?.onlyLaunchIfStandalone ?: false)
                        put("widgetNodeName",  "")
                        put("widgetFileName",  "")

                        put("allowLaunch", module?.enginePlugin?.manifest?.supportLaunch ?: false)
                     //   put("launchName", module?.enginePlugin?.manifest?.launchName ?: "")
                        put("allowWidget", module?.enginePlugin?.manifest?.supportWidgets ?: false)
                        put("allowBadge", module?.enginePlugin?.manifest?.supportBadges ?: false)
                        put("allowToasts", module?.enginePlugin?.manifest?.supportToasts ?: false)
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
                    module?.enginePlugin?.manifest?.mustHaveMerchantPassword ?: false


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
            override fun setLauncherEntryEnabled(pluginId: String, screen: LaunchableScreen) {
                launcherEntries =
                    launcherEntries + (pluginId to LauncherEntry(label = screen.label, icon = screen.icon, reason = screen.reason))

            }
            override fun setLaunchBarEntryEnabled(id: String, screen: LaunchableScreen){
                fun resolveAsset(rel: String?): String? {
                    val rel2 = rel?.removePrefix("/")
                    return "file:///android_asset/idle/$rel2"
                }
                 val item = LaunchBarItem(
                     id = id,
                     appId = screen.moduleId,
                     // Ensure icons like "icons/foo.png" resolve from android_asset.
                     // The LaunchBar renderer expects asset-prefixed URIs when an icon contains a path.
                     icon = if (screen.icon.contains('/') || screen.icon.contains('.')) {
           //       asset(screen.icon) ?: screen.icon
                        resolveAsset(screen.icon) ?: screen.icon
                     } else {
                         screen.icon
                     },
                     label = screen.label,
                     onClick = Action(type = ActionType.LAUNCH_APP,
                         // IMPORTANT: dispatch routes LAUNCH_APP to the owning module by matching appId to manifest.moduleId.
                         // `id` is just the launch-bar entry id; `screen.moduleId` is the module's id.
                         appId = screen.moduleId,
                          reason = screen.reason)
                 )
                 // Insert or replace by id
                 launchBarPluginEntries = launchBarPluginEntries
                     .filterNot { it.id == id }
                     .plus(item)
            }
            override  fun removeLaunchBarEntry(screen: LaunchableScreen){
                // Remove launch-bar entry for this screen.
                // When we add items we set: id = caller-provided id, appId = screen.moduleId, label = screen.label.
                // So the most reliable match is (appId + label). We also support removing by id==moduleId for legacy callers.
                launchBarPluginEntries = launchBarPluginEntries.filterNot { item ->
                    (item.appId == screen.moduleId && item.label == screen.label) ||
                        (item.id == screen.moduleId)
                }
             }
            override  fun updateLaunchBarDotValue(id: String, screen: LaunchableScreen, dotValue: Int?, dotStyle: BadgeDotStyle?, )
             {
                // Update dot for the matching launch bar item.
                launchBarPluginEntries = launchBarPluginEntries.map { item ->
                    if (item.id == id && item.appId == screen.moduleId && item.label == screen.label) {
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


            override fun doMpos2Request(mpos2Request: JsonObject, id: String) {
                Log.d("IdleHostCallbacks", "doMpos2Request: $mpos2Request")

                mpos2RequestModuleId =  id
                // Delegate MPOS2 -> TransRec translation to the shared mapper.
                val ok = Mpos2ToTransRec.applyToTransRec(mpos2Request, sharedTransRec)
                if (!ok) {
                    Log.w("IdleHostCallbacks", "Unsupported or invalid MPOS2 request: $mpos2Request")
                    return
                }

                // Now that sharedTransRec has been populated, switch the UI
                // into PAY so the PayApp state machine can run the sale.
                isLauncherOpen = false
                isPowerUpComplete = true   // ensure normal sale, not POWER_UP
                activeApp = ActiveApp.PAY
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
                } ?: AdvertisingPayload(onClick = defaultAdvertising?.onClick, items = extraItems)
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
                                            removeOnExit: Boolean,screenName: String?, width:Int) {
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

    // Observe the full stack so updates/removals (including non-top entries) trigger a re-render.
    val secondaryScreenStack: List<SecondaryScreenEntry> = secondaryScreensState.value
    // helper to expose current active secondary screen entry for rendering
    val activeSecondaryEntry: SecondaryScreenEntry? = secondaryScreenController.activeEntry

    // State that the secondary-display Presentation reads (WidgetGrid content).
    val activeSecondaryContentState = remember { mutableStateOf<SecondaryScreenContent?>(null) }

    // Keep it synced with the controller's active entry by mirroring the top RenderNode
    // into a single-item WidgetGrid.
    LaunchedEffect(activeSecondaryEntry, secondaryScreenStack) {
        val showLastOnly = theme.style.secondaryScreen?.showLastOnly ?: true
        activeSecondaryContentState.value = secondaryScreenController.buildGridContent(showLastOnly = showLastOnly)
    }

    fun drawBadgesAsWidget() {
        val badges = moduleCallbacks.getStatusBarBadges()
        val badgeBarPosition = BadgeBarPosition.valueOf(theme.style.badgeBar?.position?:"ON_STATUS_BAR")

        if (badges.isNotEmpty()) {
            // Build a widget that renders the badges using the BADGE_LIST RenderType.
            val badgeWidgetRender = RenderNode(
                type = RenderType.CARD,
                header = RenderNode(
                    type = RenderType.BADGE_LIST,
                    badges = badges
                )
            )

            var widgetSection = WidgetSection.BOTTOM
            if (badgeBarPosition == BadgeBarPosition.BEFORE_STATUS_BAR) {
                widgetSection = WidgetSection.SYSTEM_BAR
            }
            else
                if (badgeBarPosition == BadgeBarPosition.AFTER_STATUS_BAR) {
                    widgetSection = WidgetSection.TOP
                }

            PluginManager.updateWidget(
                appId = "payapp_badges",
                newRender = badgeWidgetRender,
                spanColumns = -1,
                section = widgetSection,
                pinToBottom = true,
                // Transparent background to let theme show through
                backgroundColor = theme.style.badgeBar?.background,//"rgba(0,0,0,0.0)",
                // No border so it feels like part of the bar
                showBorder = false,
                onClick = null
            )

        }
    }
    fun drawCardLogoAsWidget() {
        // Decide whether to let the icon row auto-size or use an explicit icon size.
        // If logoSize <= 0 we delegate sizing to IconRowRenderer; otherwise we pass logoSize.
        val logoSize = theme.style.cardLogoBar?.iconSizeDp ?: 0
        val iconRowSizeDp = if (logoSize > 0) logoSize else null

        val logos = statusBarState?.cardLogos?.items

        val widgetRender = RenderNode(
            type = RenderType.CARD,
            header = RenderNode(
                type = RenderType.ICON_ROW,
                iconRow = RenderIconRowConfig(
                    items = logos,
                    iconSizeDp = iconRowSizeDp,
                    horizontalGapDp = 4,
                    verticalGapDp = 4,
                    scrollIfOverflow = true,
                    scrollSpeedMs = 30000,
                    center = true,
                ),
            ),
        )

        var pinToBottom = false
        var pinToTop = false

        val ws = if (theme.style.cardLogoBar?.position == CardLogoPosition.BOTTOM_OF_SCREEN.name) {
            pinToBottom = true
            WidgetSection.BOTTOM
        } else
        {
            pinToTop = true;
            if (theme.style.cardLogoBar?.position == CardLogoPosition.TOP_OF_SCREEN.name)
            {
                WidgetSection.SYSTEM_BAR
            }
            else {
                WidgetSection.TOP
            }
        }


       PluginManager.updateWidget(
            appId = "cardLogoWidget",
            newRender = widgetRender,
            spanColumns = -1,
            section = ws,
            pinToBottom = pinToBottom,
            pinToTop = pinToTop,
            backgroundColor = "#00000000",
            onClick = null,
            showBorder = false
        )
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
            val outputDir = ctx.filesDir?.let { java.io.File(it, "manifests") }
            if (outputDir != null) {
                if (!outputDir.exists()) {
                    outputDir.mkdirs()
                }
                modules.forEach { wrapper ->
                    val manifest = wrapper.enginePlugin?.manifest ?: return@forEach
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
            activeApp = ActiveApp.PAY
        }
    }

    //----------- Code that interacts with the Modules ------------

    fun checkPayAppReturn(){
        if (mpos2RequestModuleId != "")
        {
            Log.d("IdleHostCallbacks", "Mpos2RequestModuleId: $mpos2RequestModuleId")

            val modId = mpos2RequestModuleId
            mpos2RequestModuleId = ""
            modules.forEach {module ->
                val engine = module.enginePlugin ?: return@forEach
                if (engine.moduleEnabled) {
                    val manifest = engine.manifest
                    if (manifest.moduleId == modId)
                        engine.onPayAppReturn(sharedTransRec)
                }
            }
        }
    }
    fun sendHealthMessage() {
        val json = Json { prettyPrint = false }
        val modulesJson = buildJsonObject {
            modules.forEach { module ->
                val engine = module.enginePlugin ?: return@forEach
                if (engine.moduleEnabled) {
                    val manifest = engine.manifest
                    if (manifest.registeredEntryPoints.contains(ModuleEntryPoints.OnHealthMessageBuild)) {
                        val entry = engine.onHealthMessage()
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
            val engine = module.enginePlugin ?: return@forEach
            if (engine.moduleEnabled) {
                val manifest = engine.manifest
                if (manifest.registeredEntryPoints.contains(ModuleEntryPoints.OnHealthMessageResponse)) {
                    engine.onHealthMessageResponse(healthResponse)
                }
            }
        }
    }
    fun checkPeriodicTimers() {
        val now = System.currentTimeMillis()
        val due = PluginManager.pollDueTimers(now)
        if (due.isNotEmpty()) {
            due.forEach { timer ->
                val module = PayAppModuleRegistry.getModuleById(timer.ownerModuleId)?.enginePlugin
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
    fun asset(rel: String?): String? {
        val rel2 = rel?.removePrefix("/")
        return "file:///android_asset/idle/$rel2"
    }
    val dispatch: (Action?) -> Unit = { action ->
        when (action?.type) {
            ActionType.OPEN_APP_LAUNCHER -> {
                isLauncherOpen = true
            }
            ActionType.LAUNCH_APP -> {

                val targetId = action.appId?.lowercase()
                val launchable = targetId?.let { PluginManager.getLaunchableUi(it) }
                if (launchable != null && targetId != null) {
                    isLauncherOpen = false
                    activeApp = ActiveApp.MODULE(targetId)
                } else {
                    isLauncherOpen = false
                    //       Toast.makeText(ctx, "Launch appId=${action.appId}", Toast.LENGTH_SHORT).show()
                }

//                fun launchViaModule(actionToLaunch: Action, rawAppId: String): Boolean {
//                    val plugin = modules.firstOrNull { wrapper ->
//                        wrapper.enginePlugin?.manifest?.moduleId?.equals(rawAppId, ignoreCase = true) == true
//                    }?.enginePlugin
//                    return if (plugin != null) {
//                        plugin.onLaunchScreen(actionToLaunch)
//                        true
//                    } else false
//                }
//
//                 val rawAppId = action.appId?.trim().orEmpty()
//                if (rawAppId.isNotBlank() && launchViaModule(action, rawAppId)) {
//                    isLauncherOpen = false
//                } else
//                {
//                    // Fallback: use the pre-registered composable launchable UI by appId.
//                    val targetId = rawAppId.lowercase()
//                    val launchable = PluginManager.getLaunchableUi(targetId)
//                    isLauncherOpen = false
//                    if (launchable != null) {
//                        activeApp = ActiveApp.MODULE(targetId)
//                    }
//                }
             }
            ActionType.CALL_MODULE -> {
                modules.forEach { module ->
                    if (module.enginePlugin?.manifest?.moduleId == action.appId) {
                        module.enginePlugin?.onActionClicked(action);
                        return@forEach
                    }
                }
            }
            null -> {}
        }
    }

    // --- Secondary display wiring (real Android secondary display) ---
    val secondaryDisplayHost = remember {
        SecondaryDisplayHost(
            context = ctx,
            idleTheme = theme,
            activeContentState = activeSecondaryContentState,
            asset = ::asset,
            dispatch = dispatch,
        )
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
            sendHealthMessage();
        }
    }
    // 3-second resolution timer dispatcher for modules
    LaunchedEffect(modules) {
        while (true) {
            checkPeriodicTimers();
            delay(3_000L)
        }
    }

    Box(Modifier.fillMaxSize()) {
        when (val app = activeApp) {
            is ActiveApp.IDLE -> {
                Background(theme, ::asset)

                // Hack to allow the Launched App to start a new sale....
                checkPayAppReturn()

                Column(Modifier.fillMaxSize()) {
                    // Partition widgets once into system-bar, top, and bottom sections based on explicit section.
                    val (systemBarWidgets, nonSystemBarWidgets) = widgetsState.partition {
                        it.section == WidgetSection.SYSTEM_BAR
                    }
                   // val (topSectionWidgets, bottomSectionWidgets) = nonSystemBarWidgets.partition { it.section == WidgetSection.TOP }
                    val (topSectionWidgets, bottomSectionWidgets1) = nonSystemBarWidgets.partition { it.section == WidgetSection.TOP }
                    val (bottomSectionWidgets, other) = bottomSectionWidgets1.partition { it.section == WidgetSection.BOTTOM }

//                    val (secondaryScreenSectionWidgets, none) = other.partition { it.section == WidgetSection.SECONDARY_SCREEN }
                    val containerStyle = theme.style.widgetSectionContainer
                    val gap = (containerStyle.gapDp?.dp) ?: 4.dp

                    // Recompute and cache the current autoColumns so modules can query it.
                    widgetGridAutoColumns = rememberWidgetGridAutoColumns()

                    // --- System-bar widget section (very top, above StatusBar) ---
                    if (systemBarWidgets.isNotEmpty()) {
                        WidgetGrid(theme, systemBarWidgets, ::asset, dispatch)
                        Spacer(Modifier.height(gap))
                    }

                    statusBarState?.let { sb ->
                        StatusBar(theme, sb, ::asset, dispatch)

                         // render card logo as widget if required.
                         if (theme.style.cardLogoBar?.position != CardLogoPosition.NONE.name &&
                             theme.style.cardLogoBar?.position == CardLogoPosition.BOTTOM_OF_SCREEN.name ||
                             theme.style.cardLogoBar?.position == CardLogoPosition.AFTER_STATUS_BAR.name ||
                             theme.style.cardLogoBar?.position == CardLogoPosition.TOP_OF_SCREEN.name
                             )
                         {
                             drawCardLogoAsWidget()
                         }
                    }

                    // --- Top widget section (above advertising) ---
                    if (topSectionWidgets.isNotEmpty()) {
                        // Within the top section, respect pinToTop/pinToBottom for ordering
                        val (topPinnedTop, topRest) = topSectionWidgets.partition { it.pinToTop }
                        val (topPinnedBottom, topNormal) = topRest.partition { it.pinToBottom }

                        if (topPinnedTop.isNotEmpty()) {
                            WidgetGrid(theme, topPinnedTop, ::asset, dispatch)
                            Spacer(Modifier.height(gap))
                        }
                        if (topNormal.isNotEmpty()) {
                            WidgetGrid(theme, topNormal, ::asset, dispatch)
                            Spacer(Modifier.height(gap))
                        }
                        if (topPinnedBottom.isNotEmpty()) {
                            WidgetGrid(theme, topPinnedBottom, ::asset, dispatch)
                            Spacer(Modifier.height(gap))
                        }
                    }

                    // Middle: advertising dynamically fills all remaining
                    // vertical space between the status bar and the
                    // bottom widget+launch block. If there is no
                    // advertising payload, we still insert a weight(1f)
                    // spacer so the bottom block stays anchored.
                    if (advertisingState != null) {
                        Box(modifier = Modifier.weight(1f)) {
                            Advertising(theme, advertisingState!!, ::asset, dispatch)
                        }
                    } else {
                        Spacer(Modifier.weight(1f))
                    }

                    // --- Bottom widget + LaunchBar section ---
                    Column(modifier = Modifier.wrapContentHeight()) {
                        if (bottomSectionWidgets.isNotEmpty()) {
                            // Within the bottom section, honour pinToTop/pinToBottom for ordering
                            val (bottomPinnedTop, bottomRest) = bottomSectionWidgets.partition { it.pinToTop }
                            val (bottomPinnedBottom, bottomNormal) = bottomRest.partition { it.pinToBottom }

                            if (bottomPinnedTop.isNotEmpty()) {
                                WidgetGrid(theme, bottomPinnedTop, ::asset, dispatch)
                                Spacer(Modifier.height(gap))
                            }
                            if (bottomNormal.isNotEmpty()) {
                                WidgetGrid(theme, bottomNormal, ::asset, dispatch)
                                Spacer(Modifier.height(gap))
                            }
                            if (bottomPinnedBottom.isNotEmpty()) {
                                WidgetGrid(theme, bottomPinnedBottom, ::asset, dispatch)
                                Spacer(Modifier.height(gap))
                            }
                        }

                        launchBarState?.let { baseLaunchBar ->

                            val themeLaunchBarStyle = theme.style.launchBar
                            val autoBuild = themeLaunchBarStyle.autoBuild ?: true

                            val merged: LaunchBarPayload =
                                if (!autoBuild)
                                {
                                // Theme-driven mode: build items from theme.style.launchBar.items
                                   val themeItems: List<LaunchBarItem> =
                                    themeLaunchBarStyle.items?.mapIndexed { index, cfg ->
                                        val idFromCfg = cfg.label ?: cfg.icon ?: "themeItem$index"

                                        // Try to resolve a module whose moduleId matches this idFromCfg.
                                        val module = modules.find { it.enginePlugin?.manifest?.moduleId == idFromCfg }
                                        val manifest = module?.enginePlugin?.manifest
                                        val screen = manifest?.findScreenByName(cfg.screenName)
                                        val action = when (cfg.action?.type) {
                                            "launchApp" -> Action(
                                                type = ActionType.LAUNCH_APP,
                                                appId = cfg.action.appId,
                                                reason = cfg.action.reason
                                            )
                                            "openLauncher" -> Action(type = ActionType.OPEN_APP_LAUNCHER)
                                            else -> null
                                        } ?: Action(type = ActionType.OPEN_APP_LAUNCHER)

                                        val launchIcon: String =  screen?.icon ?: "icons/apps.png"
                                        val label: String = cfg.label ?: screen?.label ?: "App"

                                        LaunchBarItem(
                                            id = label,
                                            appId = action.appId ,
                                            icon = launchIcon,
                                            label = label,
                                            badge = null,
                                            onClick = action
                                        )
                                    } ?: emptyList()

                                // In theme-driven mode, we use only theme items; modules can still
                                // contribute via theme if desired, but we do not auto-add pluginItems.
                                baseLaunchBar.copy(items = themeItems)
                            }
                                else
                                {

                                    // Rewrite needed.


                                    // Auto-build mode: ignore theme.items, let modules populate via callbacks.
                                    // Combine plugin-provided entries with any existing baseLaunchBar items.
                         //           val pluginItems = launchBarPluginEntries.values.toList()
                                    val combinedItems = launchBarPluginEntries + baseLaunchBar.items
                                    baseLaunchBar.copy(items = combinedItems)
                                }

                            if (merged.items.isNotEmpty()) {
                                LaunchBar(theme, merged, ::asset, dispatch)
                            }
                        }
                    }
                }

                if (isLauncherOpen) {
                    // Prefer dynamic launcherEntries from modules; fall back to launchBarState
                    val entriesList = launcherEntries.values.toList()
                    if (entriesList.isNotEmpty()) {
                        val items = entriesList.map { entry ->
                            LaunchBarItem(
                                id = entry.label,
                                appId = entry.label,
                                icon = entry.icon ?: "icons/apps.png",
                                label = entry.label,
                                badge = null,
                                onClick = Action(type = ActionType.LAUNCH_APP, appId = entry.label)
                            )
                        }
                        AppLauncher(
                            launchBar = LaunchBarPayload(
                                items = items
                            ),
                            asset = ::asset,
                            onDismiss = { isLauncherOpen = false },
                            onLaunch = { action ->
                                isLauncherOpen = false
                                dispatch(action)
                            }
                        )
                    } else if (launchBarState?.items?.isNotEmpty() == true) {
                        val nonNullLaunchBar = launchBarState!!
                        AppLauncher(
                            launchBar = nonNullLaunchBar,
                            asset = ::asset,
                            onDismiss = { isLauncherOpen = false },
                            onLaunch = { action ->
                                isLauncherOpen = false
                                dispatch(action)
                            }
                        )
                    }
                }

                // Wandering sprites over idle screen, driven by all active spriteConfigs
                RenderIdleSprites(asset = ::asset, isLauncherOpen = isLauncherOpen)
            }
            is ActiveApp.PAY -> {
                // Use the sharedTransRec as-is; it may have been populated
                // from MPOS2 or other callers.
                sharedTransRec.receiptPatch.reset()
                payAppHost.PayAppSurface(
                    transRec = sharedTransRec,
                    // payload no longer passed; PayAppHost must not require it
                    powerUpOnly = !isPowerUpComplete,
                    isPowerUpComplete = isPowerUpComplete,
                    onFinished = {
                        // After END, always return to idle
                        activeApp = ActiveApp.IDLE
                    },
                    onEventComplete = {
                        // Allow PayApp to explicitly notify completion.
                        // Keep behaviour identical to onFinished for now.
                       // activeApp = ActiveApp.IDLE

                        // remove any widget in the secondary screen that has removeonExit = tru

                        secondaryScreenController.removeOnExitScreens()

                    }
                )
            }
            is ActiveApp.MODULE -> {


                // Look up the launchable UI and render it if present; otherwise bounce back to idle.
                val launchable = remember(app.appId) { PluginManager.getLaunchableUi(app.appId) }
                if (launchable != null) {
                    launchable.Content(onExit = { activeApp = ActiveApp.IDLE })
                } else {
                    activeApp = ActiveApp.IDLE
                }
            }
        }

        // Toast overlay at top (theme-based placement can be added later)
        if (toastsEnabled && toastsState.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, start = 8.dp, end = 8.dp)
                    .align(Alignment.TopCenter),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                toastsState.forEach { toast ->
                    key(toast.id) {
                        ToastCard(toast, asset = ::asset, onClicked = { clickedId, dismissOnly ->
                            // If the click is from the main body and the toast has an onClick action, handle it.
                            if (!dismissOnly) {
                                toast.onClick?.let { action ->
                                    when (action.type) {
                                        ActionType.LAUNCH_APP -> {
                                            val targetId = action.appId?.lowercase()
                                            if (targetId != null) {
                                                val launchable = PluginManager.getLaunchableUi(targetId)
                                                if (launchable != null) {
                                                    isLauncherOpen = false
                                                    activeApp = ActiveApp.MODULE(targetId)
                                                }
                                            }
                                        }
                                        ActionType.CALL_MODULE -> {  }
                                        ActionType.OPEN_APP_LAUNCHER -> {
                                            isLauncherOpen = true
                                        }
                                    }
                                }
                            }
                            // Always clear the toast on any click (auto-dismiss, body, or X).
                            toastsState = toastsState.filterNot { it.id == clickedId }
                        }, theme = theme)
                    }
                }
            }
        }
    }
}

@Composable
private fun Background(theme: IdleScreenLayout, asset: (String?) -> String?) {
    Box(Modifier.fillMaxSize()) {
        val bgImage = theme.style.background.image
        val bgColor = theme.resolveThemeColor(bgImage)

        // Draw background image
        AsyncImage(
            model = asset(bgImage),
            contentDescription = null,
            modifier = Modifier.fillMaxSize()
        )
        val dim = theme.style.background.dimOverlay.toFloat().coerceIn(0f, 0.85f)
        if (dim > 0f) {
            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = dim)))
        }

        // Render powered-by logo from theme.style.linkly.poweredBy if configured.
        val linkly = theme.style.linkly
        val poweredBy = linkly?.poweredBy
        val poweredByImage = poweredBy?.imageName
        if (poweredByImage != null) {
            val sizeDp = (poweredBy.imageSizeDp).dp
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp),
                contentAlignment = Alignment.BottomCenter
            ) {
                AsyncImage(
                    model = asset(poweredByImage),
                    contentDescription = null,
                    modifier = Modifier.height(sizeDp),
                    contentScale = androidx.compose.ui.layout.ContentScale.Fit
                )
            }
        }
    }
}
















