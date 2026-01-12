package com.linkly.idlescreen.phone.app

import android.util.Log
import android.widget.Toast
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.linkly.idlescreen.phone.PayApp.Mpos2ToTransRec
import com.linkly.idlescreen.phone.PayApp.PayAppScreen
import com.linkly.idlescreen.phone.PayApp.TransRec
import com.linkly.idlescreen.phone.components.AppLauncher
import com.linkly.idlescreen.phone.components.toColor
import com.linkly.idlescreen.phone.components.toCompose
import com.linkly.idlescreen.phone.idle.*
import com.linkly.idlescreen.phone.plugin.*
import kotlinx.coroutines.delay
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

private sealed class ActiveApp {
    object IDLE : ActiveApp()
    object PAY : ActiveApp()
    data class MODULE(val appId: String) : ActiveApp()
}

// New: simple data class representing a launcher entry registered by a module
data class LauncherEntry(val label: String, val icon: String?)


@Composable
fun IdleScreen(theme: IdleScreenLayout, payload: IdlePayload) {
    val ctx = LocalContext.current
    var isLauncherOpen by remember { mutableStateOf(false) }
    var activeApp by remember { mutableStateOf<ActiveApp>(ActiveApp.IDLE) }
    var hasRunPowerUp by remember { mutableStateOf(false) }
    var isPowerUpComplete by remember { mutableStateOf(false) }

    var Mpos2RequestModuleId by remember { mutableStateOf("") }

    // Reusable transaction record for PayApp; Idle owns it and can reuse it
    val sharedTransRec = remember { TransRec() }

    // Local mutable copies so they can be updated incrementally
    var widgetsState by remember { mutableStateOf(payload.widgets) }
    var launchBarState by remember { mutableStateOf(payload.launchBar) }
    var statusBarState by remember { mutableStateOf(payload.statusBar) }
    var launcherEntries by remember { mutableStateOf<Map<String, LauncherEntry>>(emptyMap()) }
    var launchBarPluginEntries by remember { mutableStateOf<Map<String, LaunchBarItem>>(emptyMap()) }
    var statusBarQuickLaunchPlugins by remember { mutableStateOf<Map<String, QuickLaunch>>(emptyMap()) }
    var advertisingState by remember { mutableStateOf(payload.advertising) }

    // list of active toasts from modules
    var toastsState by remember { mutableStateOf<List<IdleToast>>(emptyList()) }

    // list of card logos from modules
    var cardLogosState by remember { mutableStateOf<List<CardLogo>>(emptyList()) }

    // Implement how the modules will get stuff to us to put on the IdleScreen
    val moduleCallbacks = remember {
        object : ModuleCallbacks {

            override fun updateWidget(
                appId: String,
                newRender: RenderNode,
                onClick: Action?,
                spanColumns: Int,
                section: WidgetSection,
                pinToTop: Boolean,
                pinToBottom: Boolean,
                backgroundColor: String?,
                showBorder: Boolean?
            ) {
                val hasMatch = widgetsState.any { widget: WidgetPayload -> widget.appId == appId }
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
                            showBorder = showBorder ?: widget.showBorder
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
                        showBorder = showBorder
                    )
                }
            }
            override fun removeWidget(appId: String) {
                widgetsState = widgetsState.filterNot { widget: WidgetPayload -> widget.appId == appId }
            }
            override fun updateStatusBarBadge(
                key: String,
                icon: String?,
                text: String?
            ) {
                statusBarState = statusBarState?.let { sb ->
                    val current = sb.appLine
                    val existingBadges = current?.badges.orEmpty()
                    val updatedBadges = existingBadges.map { badge ->
                        if (badge.name == key) {
                            badge.copy(
                                icon = icon ?: badge.icon,
                                text = text ?: badge.text
                            )
                        } else badge
                    }

                    val hasMatch = existingBadges.any { it.name == key }
                    val finalBadges = if (!hasMatch) {
                        updatedBadges + AppLineBadge(
                            name = key,
                            icon = icon ?: "icons/apps.png",
                            text = text ?: key
                        )
                    } else {
                        updatedBadges
                    }

                    sb.copy(
                        appLine = AppLine(
                            badges = finalBadges
                        )
                    )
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
                        put("launchName", module?.enginePlugin?.manifest?.launchName ?: "")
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

            override fun setLauncherEntryEnabled(pluginId: String, label: String, icon: String?, enabled: Boolean) {
                launcherEntries = if (enabled) {
                    launcherEntries + (pluginId to LauncherEntry(label = label, icon = icon))
                } else {
                    launcherEntries - pluginId
                }
            }
            override fun setLaunchBarEntryEnabled(id: String, label: String, icon: String, enabled: Boolean) {
                launchBarPluginEntries = if (enabled) {
                    val item = LaunchBarItem(
                        id = id,
                        appId = id,
                        icon = icon,
                        label = label,
                        badge = null,
                        onClick = Action(type = ActionType.LAUNCH_APP, appId = id)
                    )
                    launchBarPluginEntries + (id to item)
                } else {
                    launchBarPluginEntries - id
                }
            }
            override fun setStatusBarQuickLaunchEnabled(id: String, label: String, icon: String, enabled: Boolean) {
                statusBarState = statusBarState?.let { sb ->
                    val baseList = sb.quickLaunch
                    val pluginEntry = QuickLaunch(
                        icon = icon,
                        label = label,
                        action = Action(type = ActionType.LAUNCH_APP, appId = id)
                    )

                    val newList = if (enabled) {
                        // Add or replace this id's entry
                        val filtered = baseList.filterNot { it.label.equals(label, ignoreCase = true) }
                        filtered + pluginEntry
                    } else {
                        baseList.filterNot { it.label.equals(label, ignoreCase = true) }
                    }

                    sb.copy(quickLaunch = newList)
                }
            }

            override fun doMpos2Request(mpos2Request: JsonObject, id: String) {
                Log.d("IdleHostCallbacks", "doMpos2Request: $mpos2Request")

                Mpos2RequestModuleId =  id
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

            // --- Toast callbacks from PluginManager ---
            override fun addToast(toast: IdleToast) {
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

            override fun updateAdvertisingItems(newItems: List<AdItem>) {
                advertisingState = advertisingState?.copy(items = newItems)
                    ?: AdvertisingPayload(onClick = payload.advertising?.onClick, items = newItems)
            }

            override fun appendAdvertisingItems(extraItems: List<AdItem>) {
                advertisingState = advertisingState?.let { adv ->
                    adv.copy(items = adv.items + extraItems)
                } ?: AdvertisingPayload(onClick = payload.advertising?.onClick, items = extraItems)
            }

            override fun setAdvertisingImage(file: String, durationMs: Long?) {
                val item = AdItem(
                    type = AdType.IMAGE,
                    file = file,
                    durationMs = durationMs
                )
                advertisingState = AdvertisingPayload(
                    onClick = payload.advertising?.onClick,
                    items = listOf(item)
                )
            }

            override fun setOrAppendAdvertisingImage(file: String, durationMs: Long?) {
                val item = AdItem(
                    type = AdType.IMAGE,
                    file = file,
                    durationMs = durationMs
                )
                advertisingState = advertisingState?.let { adv ->
                    adv.copy(items = adv.items + item)
                } ?: AdvertisingPayload(
                    onClick = payload.advertising?.onClick,
                    items = listOf(item)
                )
            }

            override fun updateCardLogos(newLogos: List<CardLogo>) {
                cardLogosState = newLogos
            }
        }
    }

    LaunchedEffect(Unit) {
        PluginManager.registerIdleHostCallbacks(moduleCallbacks)
    }

    // Create all of the Modules the app has defined.
    val modules = remember(payload) {
        PayAppModuleRegistry.getOrCreateModules(payload)
    }

    // 10-second resolution timer dispatcher for modules
    LaunchedEffect(modules) {
        while (true) {
            val now = System.currentTimeMillis()
            val due = PluginManager.pollDueTimers(now)
            if (due.isNotEmpty()) {
                due.forEach { timer ->
                    val module = PayAppModuleRegistry.getModuleById(timer.ownerModuleId)?.enginePlugin
                        ?: return@forEach
                    if (!module.moduleEnabled) return@forEach

                    // Unified callback: module figures out which timer by id
                    module.onTimedEvent(timer.logicalId)
                }
            }
            // 10 second resolution
            delay(10_000L)
        }
    }

    // After modules are created, run a one-time PayApp power-up sequence by
    // entering PAY in power-up-only mode once. PayAppScreen's POWER_UP state
    // is responsible for calling PluginManager.onPowerUp() and then exiting
    // back to Idle via its END state.
    LaunchedEffect(modules) {
        if (!hasRunPowerUp) {
            hasRunPowerUp = true
            isPowerUpComplete = false
            activeApp = ActiveApp.PAY
        }
    }


    fun asset(rel: String?): String? {
        if (rel == null) return null
        val base = payload.assets.basePath.removeSuffix("/")
        val rel2 = rel.removePrefix("/")
        return "file:///android_asset/$base/$rel2"
    }

    val dispatch: (Action?) -> Unit = { action ->
        when (action?.type) {
            ActionType.OPEN_APP_LAUNCHER -> {
                isLauncherOpen = true
            }
            ActionType.LAUNCH_APP -> {
                val targetId = action.appId?.lowercase()
                when (targetId) {
                    "pay" -> {
                        isLauncherOpen = false
                        // Explicit sale launch: go into PAY with normal
                        // flow (powerUpOnly = false, isPowerUpComplete = true)
                        isPowerUpComplete = true
                        activeApp = ActiveApp.PAY
                    }
                    else -> {
                        val launchable = targetId?.let { PluginManager.getLaunchableUi(it) }
                        if (launchable != null && targetId != null) {
                            isLauncherOpen = false
                            activeApp = ActiveApp.MODULE(targetId)
                        } else {
                            isLauncherOpen = false
                            Toast.makeText(ctx, "Launch appId=${action.appId}", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
            null -> {}
        }
    }

    // Periodically (every 60s) fire the OnHealthMessageBuild entry point for
    // all modules that register it, aggregate their health JSON keyed by
    // pluginId, and dump the composed health message to console.
    LaunchedEffect(Unit) {
        val json = Json { prettyPrint = false }
        while (true) {

            delay(60_000L)
            val modulesJson = buildJsonObject {
                modules.forEach { module ->
                    val engine = module.enginePlugin ?: return@forEach
                    if (engine.moduleEnabled) {
                        val manifest = engine.manifest
                        if (manifest.registeredEntryPoints.contains(ModuleEntryPoints.OnHealthMessageBuild)) {
                            val entry = engine.onHealthMessage()
                            if (entry != null) {
                                // Use the entry.key (pluginId) as the field name and
                                // the returned JsonObject as the value.
                                put(entry.key, entry.value)
                            }
                        }
                    }
                }
            }

            val healthMessage = buildJsonObject {
                put("type", "SystemHealthMessage")
                put("terminalId", payload.terminal.id)
                put("modules", modulesJson)
            }

            Log.d("Health", "Sending health message: ${json.encodeToString(JsonObject.serializer(), healthMessage)}")

            // Pretend we got back a HealthResponse and send it to all...
            val healthResponse = buildJsonObject {
                put("type", "HealthResponse")
                put("terminalId", payload.terminal.id)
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
    }

    Box(Modifier.fillMaxSize()) {
        when (val app = activeApp) {
            is ActiveApp.IDLE -> {
                Background(theme, ::asset)

                // Hack to allow the Launched App to start a new sale....
                if (Mpos2RequestModuleId != "")
                {
                    Log.d("IdleHostCallbacks", "Mpos2RequestModuleId: $Mpos2RequestModuleId")

                    val modId = Mpos2RequestModuleId
                    Mpos2RequestModuleId = ""
                    modules.forEach {module ->
                        val engine = module.enginePlugin ?: return@forEach
                        if (engine.moduleEnabled) {
                            val manifest = engine.manifest
                            if (manifest.moduleId == modId)
                                engine.onPayAppReturn(sharedTransRec)
                        }
                    }
                }

                Column(Modifier.fillMaxSize()) {
                    // Partition widgets once into system-bar, top, and bottom sections based on explicit section.
                    val (systemBarWidgets, nonSystemBarWidgets) = widgetsState.partition { it.section == WidgetSection.SYSTEM_BAR }
                    val (topSectionWidgets, bottomSectionWidgets) = nonSystemBarWidgets.partition { it.section == WidgetSection.TOP }
                    val gap = theme.layout.sections.widgetSection.gapDp.dp

                    // --- System-bar widget section (very top, above StatusBar) ---
                    if (systemBarWidgets.isNotEmpty()) {
                        WidgetGrid(theme, systemBarWidgets, ::asset, dispatch)
                        Spacer(Modifier.height(gap))
                    }

                    // Use statusBarState so weather updates are reflected
                    statusBarState?.let { StatusBar(theme, it, ::asset, dispatch, cardLogos = cardLogosState) }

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
                            val pluginItems = launchBarPluginEntries.values.toList()
                            val merged = if (pluginItems.isNotEmpty()) {
                                baseLaunchBar.copy(items = pluginItems + baseLaunchBar.items)
                            } else {
                                baseLaunchBar
                            }
                            LaunchBar(theme, merged, ::asset, dispatch)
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
                    } else {
                        launchBarState?.let { lb ->
                            AppLauncher(
                                launchBar = lb,
                                asset = ::asset,
                                onDismiss = { isLauncherOpen = false },
                                onLaunch = { action ->
                                    isLauncherOpen = false
                                    dispatch(action)
                                }
                            )
                        }
                    }
                }

                // Wandering sprites over idle screen, driven by all active spriteConfigs
                val spriteConfigs = PluginManager.getSpriteConfigs()
                if (spriteConfigs.isNotEmpty()) {
                    var offset = 0
                    spriteConfigs.forEach { cfg ->
                        val count = cfg.count.coerceAtLeast(0)
                        if (count > 0) {
                            IdleSpriteLayer(
                                asset = ::asset,
                                isActive = !isLauncherOpen,
                                spriteAssetPath = cfg.icon,
                                spriteSizeDp = 48f,
                                delay = 30L,
                                spriteCount = count,
                                seedOffset = offset
                            )
                            offset += count
                        }
                    }
                }
            }
            is ActiveApp.PAY -> {
                // Use the sharedTransRec as-is; it may have been populated
                // from MPOS2 or other callers.
                Log.d(
                    "IdleRenderer",
                    "Rendering PayAppScreen: amount=${sharedTransRec.tamounts.amount}, powerUpOnly=${!isPowerUpComplete}"
                )
                sharedTransRec.receiptPatch.reset();
                PayAppScreen(
                    onOk = {
                        // After END, always return to idle
                        activeApp = ActiveApp.IDLE
                    },
                    payload = payload,
                    powerUpOnly = !isPowerUpComplete,
                    isPowerUpComplete = isPowerUpComplete,
                    transRecParam = sharedTransRec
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
        if (toastsState.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, start = 8.dp, end = 8.dp)
                    .align(Alignment.TopCenter),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                toastsState.forEach { toast ->
                    key(toast.id) {
                        ToastCard(toast, asset = ::asset) { clickedId ->
                            // If the toast has an onClick action, handle it; otherwise just dismiss.
                            toast.onClick?.let { action ->
                                when (action.type) {
                                    ActionType.LAUNCH_APP -> {
                                        val targetId = action.appId?.lowercase()
                                        if (targetId == "pay") {
                                            isLauncherOpen = false
                                            isPowerUpComplete = true
                                            activeApp = ActiveApp.PAY
                                        } else if (targetId != null) {
                                            val launchable = PluginManager.getLaunchableUi(targetId)
                                            if (launchable != null) {
                                                isLauncherOpen = false
                                                activeApp = ActiveApp.MODULE(targetId)
                                            }
                                        }
                                    }
                                    ActionType.OPEN_APP_LAUNCHER -> {
                                        isLauncherOpen = true
                                    }
                                }
                            }
                            // Always clear the toast on click, regardless of whether an action ran.
                            toastsState = toastsState.filterNot { it.id == clickedId }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Background(theme: IdleScreenLayout, asset: (String?) -> String?) {
    Box(Modifier.fillMaxSize()) {
        AsyncImage(model = asset(theme.background.image), contentDescription = null, modifier = Modifier.fillMaxSize())
        val dim = theme.background.dimOverlay.toFloat().coerceIn(0f, 0.85f)
        if (dim > 0f) Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = dim)))
    }
}

@Composable
private fun StatusBar(
    theme: IdleScreenLayout,
    statusBar: StatusBarPayload,
    asset: (String?) -> String?,
    dispatch: (Action?) -> Unit,
    cardLogos: List<CardLogo>
) {
    val sb = theme.style.statusBar
    val bg = sb.background.toColor()
    val iconSize = sb.iconSizeDp.dp
    val padding = theme.layout.sections.statusBar.paddingDp.dp
    val rowGap = sb.rowGapDp.dp

    // If per-edge radii are provided, use them; otherwise fall back to uniform cornerRadiusDp
    val topRadius = (sb.topCornerRadiusDp ?: sb.cornerRadiusDp).dp
    val bottomRadius = (sb.bottomCornerRadiusDp ?: sb.cornerRadiusDp).dp
    val shape = RoundedCornerShape(
        topStart = topRadius,
        topEnd = topRadius,
        bottomStart = bottomRadius,
        bottomEnd = bottomRadius
    )

    val borderColor = sb.borderColor?.toColor()
    val borderWidth = sb.borderWidthDp.dp

    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .let { base ->
                if (borderColor != null && borderWidth > 0.dp) {
                    base.border(borderWidth, borderColor, shape)
                } else base
            }
            .background(bg)
            .padding(padding)
    ) {
        statusBar.systemLine?.let { sys ->
            // --- First line: system icons only ---
            if (sys.systemIcons.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Start,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    sys.systemIcons.forEachIndexed { idx, icon ->
                        // Render only the icon image; text is kept in the model for other uses
                        SimpleImage(asset(icon.icon), iconSize)
                        if (idx != sys.systemIcons.lastIndex) {
                            Spacer(Modifier.width(10.dp))
                        }
                    }
                }

                Spacer(Modifier.height(4.dp))
            }

            // --- Second line: time + menu button on the same row ---
            val menuStyle = sb.menuButton
            val menuIconSize = (menuStyle?.iconSizeDp ?: sb.iconSizeDp).dp
            val menuPadding = (menuStyle?.paddingDp ?: 6).dp
            val menuCornerRadius = (menuStyle?.cornerRadiusDp ?: 10).dp

            val timeAlignment = when (sb.timeDateLine.alignment) {
                IdleAlignment.START -> Arrangement.Start
                IdleAlignment.CENTER -> Arrangement.SpaceBetween
                IdleAlignment.END -> Arrangement.End
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Time (left/center/right depending on alignment)
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = when (sb.timeDateLine.alignment) {
                        IdleAlignment.START -> Alignment.CenterStart
                        IdleAlignment.CENTER -> Alignment.Center
                        IdleAlignment.END -> Alignment.CenterEnd
                    }
                ) {
                    sys.time?.takeIf { it.show }?.let { timeCfg ->
                        // Use themed time text style
                        val ts = theme.style.textStyles.timeText
                        var currentTime by remember { mutableStateOf("") }

                        LaunchedEffect(Unit) {
                            val fmtPattern = timeCfg.format ?: "HH:mm"
                            val formatter = java.text.SimpleDateFormat(fmtPattern, java.util.Locale.getDefault())
                            while (true) {
                                currentTime = formatter.format(java.util.Date())
                                delay(1000L)
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            timeCfg.icon?.let { iconPath ->
                                if (sb.timeDateLine.iconPosition == IconPosition.LEFT) {
                                    SimpleImage(asset(iconPath), iconSize)
                                    Spacer(Modifier.width(sb.timeDateLine.iconSpacingDp.dp))
                                }
                            }

                            Text(
                                currentTime,
                                fontSize = ts.fontSizeSp.sp,
                                fontWeight = ts.fontWeight.toCompose(),
                                color = ts.color.toColor().copy(alpha = ts.alpha.toFloat())
                            )
                        }
                    }
                }

                // Menu button on the same line as time
                sys.menuButton?.let {
                    Box(
                        Modifier
                            .clip(RoundedCornerShape(menuCornerRadius))
                            .clickable { dispatch(it.action) }
                            .padding(menuPadding)
                    ) {
                        SimpleImage(asset(it.icon), menuIconSize)
                    }
                }
            }

            // --- Third line: optional smaller date under the time ---
            sys.date?.takeIf { it.show }?.let { dateCfg ->
                // Use themed date text style
                val ts = theme.style.textStyles.dateText

                val formatter = remember {
                    java.text.SimpleDateFormat(
                        dateCfg.format ?: "yyyy-MM-dd",
                        java.util.Locale.getDefault()
                    )
                }
                val currentDate = remember { formatter.format(java.util.Date()) }

                Spacer(Modifier.height(2.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = when (sb.timeDateLine.alignment) {
                        IdleAlignment.START -> Arrangement.Start
                        IdleAlignment.CENTER -> Arrangement.Center
                        IdleAlignment.END -> Arrangement.End
                    }
                ) {
                    Text(
                        currentDate,
                        fontSize = ts.fontSizeSp.sp,
                        fontWeight = ts.fontWeight.toCompose(),
                        color = ts.color.toColor().copy(alpha = ts.alpha.toFloat())
                    )
                }
            }
        }

        Spacer(Modifier.height(rowGap))

        // --- Badges (from appLine) ---
        statusBar.appLine?.let { app ->
            FlowingBadgeColumn(app.badges, iconSize, asset)
        }

        // --- QuickLaunch row now comes from statusBar.quickLaunch ---
        if (statusBar.quickLaunch.isNotEmpty()) {
            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                statusBar.quickLaunch.forEachIndexed { index, ql ->
                    if (index > 0) Spacer(Modifier.width(12.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { dispatch(ql.action) }
                            .background(Color.White.copy(alpha = 0.1f))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            val iconPath = asset(ql.icon)
                            if (iconPath != null) {
                                SimpleImage(iconPath, iconSize)
                                Spacer(Modifier.width(8.dp))
                            }
                            Text(
                                ql.label,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }

        // After rendering quickLaunch/badges, show card logos row if any
        if (cardLogos.isNotEmpty()) {
            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                cardLogos.forEachIndexed { index, logo ->
                    if (index > 0) Spacer(Modifier.width(6.dp))
                    SimpleImage(asset(logo.icon), iconSize)
                }
            }
        }
    }
}

@Composable
private fun FlowingBadgeColumn(badges: List<AppLineBadge>, iconSize: Dp, asset: (String?) -> String?) {
    // Fixed grid so columns line up across rows; adjust maxPerRow if you
    // want more/fewer columns.
    val maxPerRow = 3
    Column(modifier = Modifier.fillMaxWidth()) {
        badges.chunked(maxPerRow).forEachIndexed { rowIndex, rowBadges ->
            if (rowIndex > 0) Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Each badge gets equal horizontal space for alignment.
                rowBadges.forEach { badge ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .wrapContentHeight()
                    ) {
                        IconWithText(asset(badge.icon), badge.text, iconSize)
                    }
                }
                // Pad remaining columns so the last row still aligns.
                val missing = (maxPerRow - rowBadges.size).coerceAtLeast(0)
                repeat(missing) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun LaunchBar(theme: IdleScreenLayout, launchBar: LaunchBarPayload, asset: (String?) -> String?, dispatch: (Action?) -> Unit) {
    val lb = theme.style.launchBar
    val bg = lb.background.toColor()
    val iconSize = lb.iconSizeDp.dp
    val height = theme.layout.sections.launchBar.heightDp?.dp ?: 88.dp
    val padding = theme.layout.sections.launchBar.paddingDp.dp

    val topRadius = (lb.topCornerRadiusDp ?: lb.cornerRadiusDp).dp
    val bottomRadius = (lb.bottomCornerRadiusDp ?: lb.cornerRadiusDp).dp
    val shape = RoundedCornerShape(
        topStart = topRadius,
        topEnd = topRadius,
        bottomStart = bottomRadius,
        bottomEnd = bottomRadius
    )

    val borderColor = lb.borderColor?.toColor()
    val borderWidth = lb.borderWidthDp.dp

    Row(
        Modifier
            .fillMaxWidth()
            .height(height)
            .clip(shape)
            .let { base ->
                if (borderColor != null && borderWidth > 0.dp) {
                    base.border(borderWidth, borderColor, shape)
                } else base
            }
            .background(bg)
            .padding(padding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        launchBar.items.forEachIndexed { idx, item ->
            Column(
                modifier = Modifier.weight(1f).clip(RoundedCornerShape(14.dp)).clickable { dispatch(item.onClick) }.padding(vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box {
                    SimpleImage(asset(item.icon), iconSize)
                    item.badge?.let { BadgeDot(it.toString()) }
                }
                item.label?.let {
                    val ts = theme.style.textStyles.launchBarLabel
                    Text(
                        it,
                        fontSize = ts.fontSizeSp.sp,
                        fontWeight = ts.fontWeight.toCompose(),
                        color = ts.color.toColor().copy(alpha = ts.alpha.toFloat())
                    )
                }
            }
            if (idx != launchBar.items.lastIndex) Spacer(Modifier.width(6.dp))
        }
    }
}

@Composable
private fun WidgetGrid(theme: IdleScreenLayout, widgets: List<WidgetPayload>, asset: (String?) -> String?, dispatch: (Action?) -> Unit) {
    val section = theme.layout.sections.widgetSection
    val outerPadding = section.paddingDp.dp
    val gap = section.gapDp.dp

    // Use widget card style from theme so cards stand out
    val ws = theme.style.widgets
    val defaultCardBg = ws.cardBackground.toColor()
    val cardTopRadius = (ws.topCornerRadiusDp ?: ws.cornerRadiusDp).dp
    val cardBottomRadius = (ws.bottomCornerRadiusDp ?: ws.cornerRadiusDp).dp
    val cardShape = RoundedCornerShape(
        topStart = cardTopRadius,
        topEnd = cardTopRadius,
        bottomStart = cardBottomRadius,
        bottomEnd = cardBottomRadius
    )
    val themeBorderColor = ws.borderColor?.toColor()
    val themeBorderWidth = ws.borderWidthDp.dp

    val columns = section.columnsDefault.coerceAtLeast(1)

    // Build span-aware rows so some widgets can span multiple columns
    fun buildRows(all: List<WidgetPayload>): List<List<WidgetPayload>> {
        val rows = mutableListOf<List<WidgetPayload>>()
        var current = mutableListOf<WidgetPayload>()
        var used = 0
        for (w in all) {
            val span = w.spanColumns.coerceIn(1, columns)
            if (used + span > columns && current.isNotEmpty()) {
                rows += current
                current = mutableListOf()
                used = 0
            }
            current += if (span != w.spanColumns) w.copy(spanColumns = span) else w
            used += span
        }
        if (current.isNotEmpty()) rows += current
        return rows
    }

    val rows = buildRows(widgets)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = outerPadding)
    ) {
        rows.forEachIndexed { rowIndex, rowWidgets ->
            if (rowIndex > 0) Spacer(Modifier.height(gap))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                val totalSpan = rowWidgets.sumOf { it.spanColumns.coerceIn(1, columns) }
                rowWidgets.forEach { widget ->
                    val span = widget.spanColumns.coerceIn(1, columns)
                    val cardBg = widget.backgroundColor?.toColor() ?: defaultCardBg

                    // Decide border visibility per widget:
                    // null  -> use theme default
                    // false -> force no border
                    // true  -> force border when theme defines one
                    val widgetWantsBorder = widget.showBorder
                    val effectiveBorderColor = when (widgetWantsBorder) {
                        false -> null
                        true, null -> themeBorderColor
                    }
                    val effectiveBorderWidth = when (widgetWantsBorder) {
                        false -> 0.dp
                        true, null -> themeBorderWidth
                    }

                    Box(
                        modifier = Modifier
                            .weight(span.toFloat())
                            .padding(horizontal = gap / 2)
                            .clip(cardShape)
                            .let { base ->
                                if (effectiveBorderColor != null && effectiveBorderWidth > 0.dp) {
                                    base.border(effectiveBorderWidth, effectiveBorderColor, cardShape)
                                } else base
                            }
                            .background(cardBg)
                            .clickable { dispatch(widget.onClick) }
                            .padding(8.dp)
                    ) {
                        RenderNodeView(widget.render, theme, asset)
                    }
                }
                // If total span is less than columns, pad remaining space for even spacing
                val remaining = (columns - totalSpan).coerceAtLeast(0)
                repeat(remaining) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun Advertising(
    theme: IdleScreenLayout,
    advertising: AdvertisingPayload,
    asset: (String?) -> String?,
    dispatch: (Action?) -> Unit
) {
    val style = theme.style.advertising
    val cornerRadius = style.cornerRadiusDp.dp
    val shape = RoundedCornerShape(cornerRadius)
    val borderColor = style.borderColor?.toColor()
    val borderWidth = style.borderWidthDp.dp
    val bgColor = style.background?.toColor() ?: Color.Transparent

    var index by remember { mutableStateOf(0) }

    LaunchedEffect(advertising.items) {
        while (advertising.items.isNotEmpty()) {
            val item = advertising.items[index % advertising.items.size]
            val duration = (item.durationMs ?: style.transitionMs.toLong()).coerceAtLeast(500L)
            delay(duration)
            index = (index + 1) % advertising.items.size
        }
    }

    if (advertising.items.isEmpty()) return

    val item = advertising.items[index % advertising.items.size]
    val filePath = asset(item.file)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(shape)
            .let { base ->
                if (borderColor != null && borderWidth > 0.dp) {
                    base.border(borderWidth, borderColor, shape)
                } else base
            }
            .background(bgColor)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable { dispatch(advertising.onClick) }
        ) {
            when (item.type) {
                AdType.IMAGE -> AsyncImage(
                    model = filePath,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit
                )
                AdType.VIDEO -> Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.25f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "[VIDEO] ${item.file}",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun SimpleImage(path: String?, size: Dp, contentScale: ContentScale = ContentScale.Fit, clipShape: androidx.compose.ui.graphics.Shape? = null) {
    if (path == null) return
    val base = Modifier.size(size)
    val modifier = if (clipShape != null) base.clip(clipShape) else base
    AsyncImage(
        model = path,
        contentDescription = null,
        modifier = modifier,
        contentScale = contentScale
    )
}

@Composable
private fun IconWithText(iconPath: String?, text: String?, iconSize: Dp) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (iconPath != null) {
            SimpleImage(iconPath, iconSize)
            if (!text.isNullOrBlank()) {
                Spacer(Modifier.width(4.dp))
            }
        }
        if (!text.isNullOrBlank()) {
            Text(
                text,
                color = Color.White,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
fun BadgeDot(text: String) {
    Box(
        modifier = Modifier
            .size(16.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color.Red),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text,
            color = Color.White,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun RenderNodeView(node: RenderNode, theme: IdleScreenLayout, asset: (String?) -> String?) {
    when (node.type) {
        RenderType.TEXT -> {
            Text(
                node.text.orEmpty(),
                fontSize = 14.sp,
                fontWeight = FontWeight.Normal,
                color = Color.White
            )
        }
        RenderType.IMAGE -> {
            val path = asset(node.file)
            if (path != null) {
                val shape = when (node.shape) {
                    "CIRCLE"  -> androidx.compose.foundation.shape.CircleShape
                    "ROUNDED" -> RoundedCornerShape((node.cornerRadiusDp ?: 8).dp)
                    else       -> null
                }

                val scale = when (node.contentScale) {
                    "CROP"        -> ContentScale.Crop
                    "FILL_WIDTH"  -> ContentScale.FillWidth
                    "FILL_HEIGHT" -> ContentScale.FillHeight
                    "FILL_BOUNDS" -> ContentScale.FillBounds
                    else           -> ContentScale.Fit
                }

                val widthMode = node.widthMode ?: "ICON"

                if (widthMode == "BANNER" || widthMode == "FULL_WIDTH") {
                    // Banner / non-icon image: fill width of the parent and use an explicit height.
                    val bannerHeight = (node.heightDp ?: 120).dp
                    val base = Modifier
                        .fillMaxWidth()
                        .height(bannerHeight)
                    val modifier = if (shape != null) base.clip(shape) else base
                    AsyncImage(
                        model = path,
                        contentDescription = null,
                        modifier = modifier,
                        // Default to Crop for banners when contentScale not explicitly set
                        contentScale = if (node.contentScale == "FIT" || node.contentScale == null)
                            ContentScale.Crop
                        else
                            scale
                    )
                } else {
                    // ICON-style image: use size hint and render as a square icon.
                    val size = when (node.size) {
                        "SMALL" -> 32.dp
                        "MEDIUM" -> 48.dp
                        "LARGE" -> 72.dp
                        else -> 48.dp
                    }
                    SimpleImage(path, size, contentScale = scale, clipShape = shape)
                }
            }
        }
        RenderType.KV -> {
            Column {
                node.kvItems.orEmpty().forEach { kv ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(kv.label, color = Color.White, fontSize = 12.sp)
                        Text(kv.value, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
        RenderType.ROW -> {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                node.children.orEmpty().forEachIndexed { index, child ->
                    if (index > 0) Spacer(Modifier.width(8.dp))
                    RenderNodeView(child, theme, asset)
                }
            }
        }
        RenderType.CARD -> {
            Column {
                node.header?.let { RenderNodeView(it, theme, asset) }
                node.rows.orEmpty().forEach { row ->
                    Spacer(Modifier.height(4.dp))
                    RenderNodeView(row, theme, asset)
                }
                node.footer?.let {
                    Spacer(Modifier.height(4.dp))
                    RenderNodeView(it, theme, asset)
                }
            }
        }
        RenderType.PROGRESS_BAR -> {
            val raw = node.value ?: 0.0
            val min = node.minValue ?: 0.0
            val max = node.maxValue ?: 100.0
            val fraction = if (max > min) {
                ((raw - min) / (max - min)).coerceIn(0.0, 1.0).toFloat()
            } else 0f

            Column {
                // Main label above the bar (optional)
                node.text?.takeIf { it.isNotBlank() }?.let { label ->
                    Text(
                        label,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Normal
                    )
                    Spacer(Modifier.height(4.dp))
                }

                // The bar itself
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(Color.White.copy(alpha = 0.25f))
                ) {
                    if (fraction > 0f) {
                        Box(
                            Modifier
                                .fillMaxWidth(fraction)
                                .fillMaxHeight()
                                .background(Color(0xFF81C784))
                        )
                    }
                }

                // Optional min / value / max labels below the bar.
                // Default behavior: show labels when we have a valid range (max > min).
                val wantLabels = node.showRangeLabels ?: true
                if (wantLabels && max > min) {
                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = min.toInt().toString(),
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = 10.sp
                        )
                        Text(
                            text = raw.coerceIn(min, max).toInt().toString(),
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = max.toInt().toString(),
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = 10.sp
                        )
                    }
                }
            }
        }
        RenderType.METRIC_ROW -> {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Optional icon on the left
                node.metricIcon?.let { iconPath ->
                    val resolved = asset(iconPath)
                    if (resolved != null) {
                        SimpleImage(resolved, 24.dp)
                        Spacer(Modifier.width(8.dp))
                    }
                }

                // Label on the left
                node.metricLabel?.let { label ->
                    Text(
                        text = label,
                        color = Color.White,
                        fontSize = 12.sp
                    )
                }

                Spacer(Modifier.weight(1f))

                // Value on the right
                node.metricValue?.let { v ->
                    Text(
                        text = v,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
        RenderType.SECTION_HEADER -> {
            val ws = theme.style.widgets
            val tsRef = ws.sectionHeaderTextStyleRef
            val ts = tsRef?.let { ref -> theme.style.textStyles.run {
                // Map by property name; current textStyles has fixed fields, so fall back to statusValue/muted.
                when (ref) {
                    "timeText" -> timeText
                    "dateText" -> dateText
                    "statusValue" -> statusValue
                    "muted" -> muted
                    "launchBarLabel" -> launchBarLabel
                    else -> statusValue
                }
            } } ?: theme.style.textStyles.statusValue

            Text(
                text = node.text.orEmpty(),
                fontSize = ts.fontSizeSp.sp,
                fontWeight = ts.fontWeight.toCompose(),
                color = ts.color.toColor().copy(alpha = ts.alpha.toFloat())
            )
            Spacer(Modifier.height(4.dp))
        }
    }
}

@Composable
private fun ToastCard(
    toast: IdleToast,
    asset: (String?) -> String?,
    onClicked: (String) -> Unit
) {
    val id = toast.id

    // Auto-dismiss after timeoutMs if > 0
    LaunchedEffect(id, toast.timeoutMs) {
        if (toast.timeoutMs > 0) {
            delay(toast.timeoutMs)
            onClicked(id)
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(6.dp, RoundedCornerShape(12.dp))
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClicked(id) },
        colors = CardDefaults.cardColors(containerColor = Color(0xEE222222))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Optional icon on the left
            toast.icon?.let { iconPath ->
                SimpleImage(
                    path = asset(iconPath),
                    size = 20.dp
                )
                Spacer(Modifier.width(8.dp))
            }

            Text(
                text = toast.text,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White
            )
        }
    }
}


