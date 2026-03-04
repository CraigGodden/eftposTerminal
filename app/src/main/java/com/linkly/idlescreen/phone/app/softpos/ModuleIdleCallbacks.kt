package com.linkly.idlescreen.phone.app.softpos

import android.content.Context
import android.util.Log
import com.linkly.companion.api.CommonRequestProperties
import com.linkly.companion.api.TransactionRequest
import com.linkly.idlescreen.phone.PayApp.PayAppController
import com.linkly.idlescreen.phone.PayApp.TransRec
import com.linkly.idlescreen.phone.app.Action
import com.linkly.idlescreen.phone.app.ActionType
import com.linkly.idlescreen.phone.app.AdItem
import com.linkly.idlescreen.phone.app.AdType
import com.linkly.idlescreen.phone.app.AdvertisingPayload
import com.linkly.idlescreen.phone.app.AppLine
import com.linkly.idlescreen.phone.app.AppLineBadge
import com.linkly.idlescreen.phone.app.BadgeDotStyle
import com.linkly.idlescreen.phone.app.IdleToast
import com.linkly.idlescreen.phone.app.LaunchBarItem
import com.linkly.idlescreen.phone.app.LaunchBarPayload
import com.linkly.idlescreen.phone.app.LauncherItem
import com.linkly.idlescreen.phone.app.RenderNode
import com.linkly.idlescreen.phone.app.SecondaryScreenController
import com.linkly.idlescreen.phone.app.StatusBarCardLogos
import com.linkly.idlescreen.phone.app.StatusBarPayload
import com.linkly.idlescreen.phone.app.SystemIcon
import com.linkly.idlescreen.phone.app.SystemLine
import com.linkly.idlescreen.phone.app.WidgetPayload
import com.linkly.idlescreen.phone.app.WidgetSection
import com.linkly.idlescreen.phone.plugin.CardLogo
import com.linkly.idlescreen.phone.plugin.LaunchableScreen
import com.linkly.idlescreen.phone.plugin.ModuleCallbacks
import com.linkly.idlescreen.phone.plugin.PluginManager
import com.linkly.idlescreen.phone.plugin.PluginUiLaunchable
import com.linkly.idlescreen.phone.plugin.PluginUiShowScreen
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlin.math.max

class ModuleIdleState(
    val widgetsState: androidx.compose.runtime.MutableState<List<WidgetPayload>>,
    val widgetAutoDismissDeadlines: androidx.compose.runtime.MutableState<Map<String, Long>>,
    val widgetsEnabled: androidx.compose.runtime.MutableState<Boolean>,
    val statusBarState: androidx.compose.runtime.MutableState<StatusBarPayload?>,
    val launcherEntries: androidx.compose.runtime.MutableState<List<LauncherItem>>,
    val launchBarState: androidx.compose.runtime.MutableState<LaunchBarPayload?>,
    val launchBarPluginEntries: androidx.compose.runtime.MutableState<List<LaunchBarItem>>,
    val advertisingState: androidx.compose.runtime.MutableState<AdvertisingPayload?>,
    val toastsState: androidx.compose.runtime.MutableState<List<IdleToast>>,
    val toastsEnabled: androidx.compose.runtime.MutableState<Boolean>,
    val widgetGridAutoColumns: androidx.compose.runtime.MutableState<Int>,
    val secondaryScreenController: SecondaryScreenController
)

class ModuleIdleCallbacks(
    private val context: Context,
    private val payController: PayAppController,
    private val state: ModuleIdleState,
    private val onOpenAppLauncher: () -> Unit = {},
    private val onCloseAppLauncher: () -> Unit = {},
    private val onReRenderIdle: () -> Unit = {},
) : ModuleCallbacks {

    override fun reRenderIdleScreen(){
        onReRenderIdle()
    }

    override fun openAppLauncher(){
        onOpenAppLauncher()
    }

    override fun callModule(action: Action) {
        payController.handleModuleAction(action)
    }

    override fun launchApp(action: Action) {
        val rawAppId = action.appId?.trim().orEmpty()
        if (rawAppId.isNotBlank() && payController.launchModuleScreen(action, rawAppId)) {
            onCloseAppLauncher()
        }
    }

    override fun stopCardReader() {
        payController.setIdleCardReader(false, false)
    }

    override fun startIdleCardRead(msr: Boolean, contactless: Boolean) {
        payController.setIdleCardReader(msr, contactless)
    }

    override fun doTxRx(
        msgType: String,
        transRec: TransRec,
        timeoutSeconds: Long,
        onInterimUiUpdate: (String) -> Unit
    ): Boolean {
        TODO("Not yet implemented")
    }

    override fun doRestTxRx(
        method: String,
        url: String,
        headers: Map<String, String>,
        body: String?,
        timeoutSeconds: Long
    ): Pair<Int, String?> {
        TODO("Not yet implemented")
    }

    override fun setUiScreenRequest(uiRequest: PluginUiShowScreen) {
        ModuleUI.setUiShowScreen(uiRequest)
    }

    override fun setUiScreenRequestIdle(uiRequest: PluginUiLaunchable) {
        ModuleUI.uiLaunchable = uiRequest
    }

    override fun setWidgetsEnabled(enabled: Boolean) {
        state.widgetsEnabled.value = enabled
        if (!enabled) {
            state.widgetsState.value = emptyList()
        }
    }

    override fun updateWidget(
        appId: String,
        newRender: RenderNode,
        onClick: Action?,
        spanColumns: Int,
        section: WidgetSection?,
        pinToTop: Boolean,
        pinToBottom: Boolean,
        backgroundColor: String?,
        showBorder: Boolean?,
        autoDismissAfterMs: Long?
    ) {
        if (!state.widgetsEnabled.value) return

        val now = System.currentTimeMillis()
        val hasMatch = state.widgetsState.value.any { it.appId == appId }

        // Theme default is stored as a String; map it to WidgetSection (case-insensitive)
        val themeDefaultSection: com.linkly.idlescreen.phone.app.WidgetSection? = PluginManager.getTheme()
            ?.style
            ?.widgets
            ?.defaultSection
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
            ?.let { raw ->
                com.linkly.idlescreen.phone.app.WidgetSection.entries
                    .firstOrNull { it.name.equals(raw, ignoreCase = true) }
            }

        val widgetSection: com.linkly.idlescreen.phone.app.WidgetSection =
            section ?: themeDefaultSection ?: com.linkly.idlescreen.phone.app.WidgetSection.BOTTOM

        state.widgetsState.value = if (hasMatch) {
            state.widgetsState.value.map { widget ->
                if (widget.appId == appId) widget.copy(
                    render = newRender,
                    onClick = onClick ?: widget.onClick,
                    spanColumns = spanColumns,
                    section = widgetSection,
                    pinToTop = pinToTop,
                    pinToBottom = pinToBottom,
                    backgroundColor = backgroundColor ?: widget.backgroundColor,
                //    showBorder = showBorder ?: widget.showBorder,
                    autoDismissAfterMs = autoDismissAfterMs ?: widget.autoDismissAfterMs
                ) else widget
            }
        } else {
            state.widgetsState.value + WidgetPayload(
                appId = appId,
                render = newRender,
                onClick = onClick,
                spanColumns = spanColumns,
                section = widgetSection,
                pinToTop = pinToTop,
                pinToBottom = pinToBottom,
                backgroundColor = backgroundColor,
             //   showBorder = showBorder,
                autoDismissAfterMs = autoDismissAfterMs
            )
        }

        state.widgetAutoDismissDeadlines.value = state.widgetAutoDismissDeadlines.value.toMutableMap().apply {
            when (val timeout = autoDismissAfterMs ?: state.widgetsState.value.firstOrNull { it.appId == appId }?.autoDismissAfterMs) {
                null -> remove(appId)
                else -> put(appId, now + max(0L, timeout))
            }
        }
    }

    override fun removeWidget(appId: String) {
        state.widgetsState.value = state.widgetsState.value.filterNot { it.appId == appId }
        state.widgetAutoDismissDeadlines.value = state.widgetAutoDismissDeadlines.value - appId
    }

    override fun removeAllWidgets() {
        state.widgetsState.value = emptyList()
        state.widgetAutoDismissDeadlines.value = emptyMap()
    }

    override fun updateStatusBarBadge(
        key: String,
        icon: String?,
        text: String?,
        onClick: Action?,
        badgeValue: Int?,
        badgeDotStyleOverride: BadgeDotStyle?,
        iconGreyedOut: Boolean?,
        iconRotation: Float?,
        iconAlpha: Float?,
        iconOverlay: String?
    ) {
        state.statusBarState.value = state.statusBarState.value?.let { sb ->
            val current = sb.appLine
            val existingBadges = current?.badges.orEmpty()

            val normalizedIcon = icon?.takeIf { it.isNotBlank() } ?: ""

            val updatedBadges = existingBadges.map { badge ->
                if (badge.name == key) {
                    badge.copy(
                        icon = normalizedIcon.ifBlank { badge.icon },
                        text = text ?: badge.text,
                        onClick = onClick ?: badge.onClick,
                        badgeDotValue = badgeValue ?: badge.badgeDotValue,
                        badgeDotStyleOverride = badgeDotStyleOverride ?: badge.badgeDotStyleOverride,
                        iconGreyedOut = iconGreyedOut ?: badge.iconGreyedOut,
                        iconRotation = iconRotation ?: badge.iconRotation,
                        iconAlpha = iconAlpha ?: badge.iconAlpha,
                        iconOverlay = iconOverlay ?: badge.iconOverlay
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
                    iconGreyedOut = iconGreyedOut,
                    iconRotation = iconRotation,
                    iconAlpha = iconAlpha,
                    iconOverlay = iconOverlay
                )
            } else {
                updatedBadges
            }

            sb.copy(appLine = AppLine(badges = finalBadges))
        }
    }

    override fun removeStatusBarBadge(key: String) {
        state.statusBarState.value = state.statusBarState.value?.let { sb ->
            val current = sb.appLine ?: return@let sb
            val filteredBadges = current.badges.filterNot { it.name == key }
            sb.copy(appLine = AppLine(badges = filteredBadges))
        }
    }

    override fun setStatusBarBadgesEnabled(enabled: Boolean) {
        state.statusBarState.value = state.statusBarState.value?.copy(showBadges = enabled)
            ?: StatusBarPayload(showBadges = enabled)
    }

    override fun getStatusBarBadges(): List<AppLineBadge> {
        return state.statusBarState.value?.appLine?.badges ?: emptyList()
    }

    override fun clearStatusBarBadges() {
        state.statusBarState.value = state.statusBarState.value?.copy(appLine = AppLine(badges = emptyList()))
    }

    override fun addSystemIcon(name: String, icon: String, text: String?) {
        state.statusBarState.value = state.statusBarState.value?.let { sb ->
            val sys = sb.systemLine ?: SystemLine()
            val icons = sys.systemIcons
            val updated = icons.filterNot { it.name == name } + SystemIcon(
                name = name,
                icon = icon,
                text = text
            )
            sb.copy(systemLine = sys.copy(systemIcons = updated))
        }
    }

    override fun removeSystemIcon(name: String) {
        state.statusBarState.value = state.statusBarState.value?.let { sb ->
            val sys = sb.systemLine ?: return@let sb
            val updated = sys.systemIcons.filterNot { it.name == name }
            sb.copy(systemLine = sys.copy(systemIcons = updated))
        }
    }

    override fun setStatusBarCardLogos(cfg: StatusBarCardLogos) {
        state.statusBarState.value = state.statusBarState.value?.copy(cardLogos = cfg)
            ?: StatusBarPayload(cardLogos = cfg)
    }

    private val prefs = context.getSharedPreferences("plugin_vars", Context.MODE_PRIVATE)
    private val json = Json { ignoreUnknownKeys = true }

    override fun loadModuleVars(pluginId: String): JsonObject? {
        val raw = prefs.getString(pluginId, null) ?: return null
        val base = try {
            json.decodeFromString(JsonObject.serializer(), raw)
        } catch (e: Exception) {
            Log.w("IdleHostCallbacks", "Failed to decode plugin vars for $pluginId", e)
            return null
        }

        if (!base.containsKey("firstTimeRun")) {
            val module = PluginManager.getModuleById(pluginId)
            return buildJsonObject {
                put("firstTimeRun", false)
                put("requiresMerchantPassword", module?.manifest?.mustHaveMerchantPassword ?: false)
                put("onlyLaunchIfStandalone", module?.manifest?.onlyLaunchIfStandalone ?: false)
                put("widgetNodeName", "")
                put("widgetFileName", "")
                put("allowWidget", module?.manifest?.supportWidgets ?: false)
                put("allowBadge", module?.manifest?.supportBadges ?: false)
                put("allowToasts", module?.manifest?.supportToasts ?: false)
                put("moduleEnabled", true)
            }
        }

        if (base.containsKey("mustHaveMerchantPassword")) {
            return base
        }

        val manifestFlag = try {
            val module = PluginManager.getModuleById(pluginId)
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
        state.launcherEntries.value = state.launcherEntries.value + newLaunchEntry
    }

    override fun removeLauncherEntry(screen: LaunchableScreen) {
        state.launcherEntries.value = state.launcherEntries.value.filterNot { entry ->
            entry.id == screen.id && entry.moduleId == screen.moduleId
        }
    }

    override fun setLaunchBarEntry(id: String, screen: LaunchableScreen) {
        val moduleId = screen.moduleId
        val screenId = screen.id
        val key = listOfNotNull(moduleId, screenId).joinToString(":")

        state.launchBarPluginEntries.value = state.launchBarPluginEntries.value.filterNot { it.id == key }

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
        state.launchBarPluginEntries.value = state.launchBarPluginEntries.value + item
    }

    override fun removeLaunchBarEntry(screen: LaunchableScreen) {
        val moduleId = screen.moduleId
        val screenId = screen.id
        val key = listOfNotNull(moduleId, screenId).joinToString(":")

        state.launchBarPluginEntries.value = state.launchBarPluginEntries.value.filterNot { it.id == key }
    }

    override fun updateLaunchBarDotValue(id: String, screen: LaunchableScreen, dotValue: Int?, dotStyle: BadgeDotStyle?) {
        val moduleId = screen.moduleId
        val screenId = screen.id
        val key = listOfNotNull(moduleId, screenId).joinToString(":")

        state.launchBarPluginEntries.value = state.launchBarPluginEntries.value.map { item ->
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
        state.launchBarPluginEntries.value = emptyList()
    }

    override fun doMpos2Request(mpos2Request: CommonRequestProperties, id: String) {
        val tr = TransRec()
        tr.tamounts.amount = when (mpos2Request) {
            is TransactionRequest -> mpos2Request.amount
            else -> 0
        }!!

        payController.startSale2(tr, reason = id)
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
        Log.d("IdleHostCallbacks", "updatePosDialog: $line1 | $line2")
    }

    override fun setToastsEnabled(enabled: Boolean) {
        state.toastsEnabled.value = enabled
        if (!enabled) {
            state.toastsState.value = emptyList()
        }
    }

    override fun addToast(toast: IdleToast) {
        if (!state.toastsEnabled.value) return
        state.toastsState.value = state.toastsState.value + toast
    }

    override fun removeToast(id: String) {
        state.toastsState.value = state.toastsState.value.filterNot { it.id == id }
    }

    override fun removeToastsByOwner(ownerModuleId: String) {
        state.toastsState.value = state.toastsState.value.filterNot { it.ownerModuleId == ownerModuleId }
    }

    override fun getToastCountForOwner(ownerModuleId: String): Int {
        return state.toastsState.value.count { it.ownerModuleId == ownerModuleId }
    }

    override fun updateAdvertisingItems(newItems: List<AdItem>, onClick: Action?) {
        state.advertisingState.value = state.advertisingState.value?.copy(
            items = newItems,
            onClick = onClick ?: state.advertisingState.value?.onClick
        ) ?: AdvertisingPayload(onClick = onClick, items = newItems)
    }

    override fun appendAdvertisingItems(extraItems: List<AdItem>) {
        state.advertisingState.value = state.advertisingState.value?.let { adv ->
            adv.copy(items = adv.items + extraItems)
        } ?: AdvertisingPayload(onClick = state.advertisingState.value?.onClick, items = extraItems)
    }

    override fun setAdvertisingImage(file: String, durationMs: Long?, onClick: Action?) {
        val item = AdItem(
            type = AdType.IMAGE,
            file = file,
            durationMs = durationMs
        )
        state.advertisingState.value = AdvertisingPayload(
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
        state.advertisingState.value = state.advertisingState.value?.let { adv ->
            adv.copy(items = adv.items + item)
        } ?: AdvertisingPayload(
            onClick = onClick,
            items = listOf(item)
        )
    }

    override fun setAdvertisingImageClick(onClick: Action?) {
        state.advertisingState.value = state.advertisingState.value?.copy(onClick = onClick)
            ?: state.advertisingState.value
    }

    override fun updateCardLogos(newLogos: List<CardLogo>) {
        // No-op; status bar logos are driven via setStatusBarCardLogos.
    }

    override fun addSecondaryScreen(
        ownerModuleId: String,
        node: RenderNode,
        removeOnExit: Boolean,
        screenName: String?,
        width: Int
    ) {
        state.secondaryScreenController.addSecondaryScreen(
            ownerId = ownerModuleId,
            node = node,
            removeOnExit = removeOnExit,
            screenName = screenName,
            width = width
        )
    }

    override fun removeSecondaryScreen(ownerModuleId: String, screenName: String?) {
        state.secondaryScreenController.removeSecondaryScreen(ownerId = ownerModuleId, screenName = screenName)
    }

    override fun removeSecondaryScreen(screenName: String?) {
        state.secondaryScreenController.removeSecondaryScreen(ownerId = "", screenName = screenName)
    }

    override fun updateSecondaryScreen(ownerModuleId: String, node: RenderNode, screenName: String?) {
        state.secondaryScreenController.updateSecondaryScreen(ownerId = ownerModuleId, node = node, screenName)
    }

    override fun getWidgetGridAutoColumns(): Int = state.widgetGridAutoColumns.value
}
