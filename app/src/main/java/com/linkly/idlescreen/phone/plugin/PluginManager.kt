package com.linkly.idlescreen.phone.plugin

import com.linkly.idlescreen.phone.PayApp.PayCfg
import com.linkly.idlescreen.phone.app.RenderNode
import com.linkly.idlescreen.phone.app.Action
import com.linkly.idlescreen.phone.app.AdItem
import com.linkly.idlescreen.phone.app.AppLineBadge
import com.linkly.idlescreen.phone.app.BadgeDotStyle
import com.linkly.idlescreen.phone.app.IconText
import com.linkly.idlescreen.phone.app.IdleScreenLayout
import com.linkly.idlescreen.phone.app.StatusBarBanner
import com.linkly.idlescreen.phone.app.StatusBarCardLogos
import com.linkly.idlescreen.phone.app.WidgetSection
import com.linkly.idlescreen.phone.app.Action as IdleAction
import kotlinx.serialization.json.JsonObject
import java.util.UUID

// Simple toast model usable by modules
data class IdleToast(
    val id: String = UUID.randomUUID().toString(),
    val ownerModuleId: String? = null,
    val icon: String? = null,
    val text: String,
    val onClick: Action? = null,
    /** Timeout in ms; 0 means persist until clicked */
    val timeoutMs: Long = 3000L
)

// Controls our plugin management. Only should be ever one.
object PluginManager {
    val entryPointToPluginsMap: MutableMap<ModuleEntryPoints, MutableList<ModuleContract>> = mutableMapOf()
    // Do we like this?
    val uiEntries: MutableMap<String, PluginUi> = mutableMapOf()
    // Launchable app UIs keyed by pluginId/appId
    val uiLaunchable: MutableMap<String, PluginUiLaunchable> = mutableMapOf()
    // Extra buttons that modules can add to the GetCard screen.
    private val getCardButtons: MutableList<GetCardButton> = mutableListOf()

    private val inUseLogos: MutableList<IconText> = mutableListOf()
    fun getInUseLogos(): List<IconText> = inUseLogos.toList()
    fun setInUseLogos(logos: List<IconText>) { inUseLogos.clear(); inUseLogos.addAll(logos) }
    fun clearInUseLogos() { inUseLogos.clear() }
    fun addInUseLogo(logo: IconText) {
        // ensure the logo is not already in there.
        if (!inUseLogos.contains(logo))
            inUseLogos += logo
    }

    // test for getting an enum from config
    inline fun <reified T : Enum<T>> enumFromConfig(
        getConfigVar: (String, String) -> String,
        key: String,
        default: T
    ): T {
        val value = getConfigVar(key, default.name)
        return enumValues<T>().firstOrNull { it.name.equals(value, ignoreCase = true) } ?: default
    }


    lateinit var payCfg: PayCfg;

    fun getTheme(): IdleScreenLayout? =
        PayCfg.theme

    // Host callbacks are set once by IdleScreen so plugins can request
    // updates to idle payload parts such as widgets.
    @Volatile
    var idleHostCallbacks: ModuleCallbacks? = null
        private set

    // Timestamp (epoch millis) of the last update/remove of any status-bar badge.
    // Starts at 0L until a badge is first changed.
    @Volatile
    private var lastBadgeUpdateMs: Long = 0L

    private fun runPlugins(entryPoint: ModuleEntryPoints, callback: (ModuleContract) -> ModuleResult): ModuleResult {
        val plugins = entryPointToPluginsMap[entryPoint] ?: return ModuleResult.Continue
        for (plugin in plugins) {
            val result = callback(plugin)
            if (result.interrupt) return result
        }
        return ModuleResult.Continue
    }

    @JvmStatic
    fun registerPlugin(
        plugin: ModuleContract,
    ) {
        // Register the plugin for its entry points
        for (entryPoint in plugin.manifest.registeredEntryPoints) {
            val pluginsForEntryPoint = entryPointToPluginsMap.getOrPut(entryPoint) { mutableListOf() }
            pluginsForEntryPoint.add(plugin)
        }

        // Register any inline UI (If available)
        plugin.pluginUi?.let { ui ->
            uiEntries[plugin.manifest.moduleId] = ui
        }

        // Register any launchable UI (app-level) if available
        plugin.pluginUiLaunchable?.let { ui ->
            uiLaunchable[plugin.manifest.moduleId.lowercase()] = ui
        }
    }


    @JvmStatic
    fun sendPowerUpToModules() {
        runPlugins(ModuleEntryPoints.OnPowerUp) { plugin ->
            (plugin as? BaseModule)?.PowerUpEvent() ?: plugin.onPowerUp()
        }
    }

    fun registerIdleHostCallbacks(callbacks: ModuleCallbacks) {
        idleHostCallbacks = callbacks
    }

    /** Allow modules to add/remove a secondary screen via the idle host, per owner module. */
    fun addSecondaryScreen(ownerModuleId: String,node: RenderNode, removeOnExit: Boolean = true, screenName: String? = null, width:Int ) {
        idleHostCallbacks?.addSecondaryScreen(
            ownerModuleId = ownerModuleId,
            node = node, removeOnExit = removeOnExit,
            screenName = screenName,
            width = width
        )
    }
     fun updateSecondaryScreen(ownerModuleId: String, node: RenderNode, screenName: String? = null) {
         idleHostCallbacks?.updateSecondaryScreen(ownerModuleId, node, screenName)
     }


    fun removeSecondaryScreen(ownerModuleId: String, screenName: String? = null) {
        idleHostCallbacks?.removeSecondaryScreen(ownerModuleId, screenName)
    }

    /** Remove all secondary screens for a module that were registered with removeOnExit=true. */
//    fun removeSecondaryScreensOnExit(ownerModuleId: String) {
//        // Delegate to the idle host; host decides what to remove.
//        idleHostCallbacks?.removeSecondaryScreensOnExit(ownerModuleId)
//    }

    /** Globally enable or disable all module-driven widgets on the idle screen. */
    fun setWidgetsEnabled(enabled: Boolean) {
        idleHostCallbacks?.setWidgetsEnabled(enabled)
    }

    // --- Toast helpers forwarded to idle host ---
    fun addToast(toast: IdleToast) {
        idleHostCallbacks?.addToast(toast)
    }

    fun removeToast(id: String) {
        idleHostCallbacks?.removeToast(id)
    }

    /** Remove all toasts that belong to a given moduleId. */
    fun removeAllToastsForModule(moduleId: String) {
        idleHostCallbacks?.removeToastsByOwner(moduleId)
    }

    /** Get the current number of active toasts for a given moduleId. */
    fun getToastCountForModule(moduleId: String): Int =
        idleHostCallbacks?.getToastCountForOwner(moduleId) ?: 0

    /** Globally enable or disable all module-driven toasts on the idle screen. */
    fun setToastsEnabled(enabled: Boolean) {
        idleHostCallbacks?.setToastsEnabled(enabled)
    }

    fun doMpos2Request(mpos2Request: JsonObject, id: String ) {
        idleHostCallbacks?.doMpos2Request(mpos2Request, id)
    }

    fun loadModuleVars(pluginId: String): JsonObject? =
        idleHostCallbacks?.loadModuleVars(pluginId)

    fun storeModuleVars(pluginId: String, vars: JsonObject) {
        idleHostCallbacks?.storeModuleVars(pluginId, vars)
    }

    fun updateWidget(
        appId: String,
        newRender: RenderNode,
        onClick: Action?,
        spanColumns: Int = 1,
        section: WidgetSection = WidgetSection.BOTTOM,
        pinToTop: Boolean = false,
        pinToBottom: Boolean = false,
        backgroundColor: String? = null,
        showBorder: Boolean? = null,
        autoDismissAfterMs: Long? = null,
    ) {
        idleHostCallbacks?.updateWidget(
            appId,
            newRender,
            onClick,
            spanColumns,
            section,
            pinToTop,
            pinToBottom,
            backgroundColor,
            showBorder,
            autoDismissAfterMs,
        )
    }

    fun removeWidget(appId: String) {
        idleHostCallbacks?.removeWidget(appId)
    }
    /**
     * Generic appLine update: key is the appLine entry name (e.g. "weather",
     * ), icon/text are the new values to apply.
     */
    fun updateStatusBarBadge(key: String, icon: String?, text: String?, onClick: IdleAction? = null, badgeValue: Int? = null, badgeDotStyleOverride: BadgeDotStyle? = null) {
        lastBadgeUpdateMs = System.currentTimeMillis()
        idleHostCallbacks?.updateStatusBarBadge(key, icon, text, onClick, badgeValue, badgeDotStyleOverride)
    }
    /**
     * Remove a named appLine badge via the IdleHost callbacks.
     */
    fun removeStatusBarBadge(key: String) {
        lastBadgeUpdateMs = System.currentTimeMillis()
        idleHostCallbacks?.removeStatusBarBadge(key)
    }

    // New: status bar time/date/banner controls
    fun updateStatusBarTime(show: Boolean? = null, format: String? = null, icon: String? = null) {
        idleHostCallbacks?.updateStatusBarTime(show, format, icon)
    }

    fun updateStatusBarDate(show: Boolean? = null, format: String? = null, icon: String? = null) {
        idleHostCallbacks?.updateStatusBarDate(show, format, icon)
    }

    fun setStatusBarBanner(banner: StatusBarBanner?) {
        idleHostCallbacks?.setStatusBarBanner(banner)
    }

    fun setStatusBarCardLogos(cfg: StatusBarCardLogos) {
        idleHostCallbacks?.setStatusBarCardLogos(cfg)
    }

//    fun setLauncherEntryEnabled(pluginId: String, label: String, icon: String?, enabled: Boolean) {
//        idleHostCallbacks?.setLauncherEntryEnabled(pluginId, label, icon, enabled)
//    }
    fun setLauncherEntryEnabled(pluginId: String, screen: LaunchableScreen) {
        idleHostCallbacks?.setLauncherEntryEnabled(pluginId, screen)
    }

    fun setLaunchBarEntryEnabled(id: String, screen: LaunchableScreen) {
        idleHostCallbacks?.setLaunchBarEntryEnabled(id, screen)
    }
    fun removeLaunchBarEntry(screen: LaunchableScreen) {
        idleHostCallbacks?.removeLaunchBarEntry(screen)
    }

    fun updateLaunchBarDotValue(id: String,  screen: LaunchableScreen, dotValue: Int? = null, dotStyle: BadgeDotStyle? = null, ) {
        idleHostCallbacks?.updateLaunchBarDotValue(id, screen, dotValue, dotStyle)
    }


    // New: plugin-driven launch bar registration
//    fun setLaunchBarEntryEnabled(
//        id: String,
//        label: String,
//        icon: String,
//        onClick: IdleAction?,
//        enabled: Boolean,
//        dotValue: Int? = null,
//        dotStyle: BadgeDotStyle? = null,
//    ) {
//        idleHostCallbacks?.setLaunchBarEntryEnabled(id, label, icon, onClick, enabled, dotValue, dotStyle)
//    }

    /** Clear all plugin-driven entries from the launch bar. */
    fun clearLaunchBarEntries() {
        idleHostCallbacks?.clearLaunchBarEntries()
    }

    /**
     * Return the launchable UI for a given appId (pluginId), if one
     * has been registered by a module.
     */
    fun getLaunchableUi(appId: String): PluginUiLaunchable? =
        uiLaunchable[appId.lowercase()]

    /**
     * Add or update a system-line icon (systemLine.systemIcons) for this appId.
     */
    fun addSystemIcon(id: String, icon: String, text: String?) {
        idleHostCallbacks?.addSystemIcon(id, icon, text)
    }

    /**
     * Remove a system-line icon previously added for this appId.
     */
    fun removeSystemIcon(id: String) {
        idleHostCallbacks?.removeSystemIcon(id)
    }

    /**
     * Convenience wrapper used by PluginContract.addToSystemBar: builds the
     * display text from label+hint and forwards to addSystemIcon.
     */
    fun addSystemBarEntry(id: String, label: String?, icon: String?, hint: String?) {
        val text = if (!hint.isNullOrBlank()) "$label — $hint" else label
        val iconPath = icon ?: "icons/apps.png"
        addSystemIcon(id, iconPath, text)
    }

    /**
     * Convenience wrapper used by PluginContract.removeFromSystemBar.
     */
    fun removeSystemBarEntry(id: String) {
        removeSystemIcon(id)
    }

    /** Allow plugins to register extra buttons for the Get Card screen. */
    fun addGetCardButton(button: GetCardButton) {
        synchronized(getCardButtons) {
            // Avoid duplicates: same label & cardType means it's already registered.
            val exists = getCardButtons.any {
                it.label == button.label && it.cardType == button.cardType
            }
            if (!exists) {
                getCardButtons += button
            }
        }
    }

    /** Allow plugins to remove buttons previously registered for the Get Card screen. */
    fun removeGetCardButton(predicate: (GetCardButton) -> Boolean) {
        synchronized(getCardButtons) {
            getCardButtons.removeAll(predicate)
        }
    }

    // --- GetCard extra buttons exposed for PayAppScreen ---
    @JvmStatic
    fun getGetCardButtons(): List<GetCardButton> = synchronized(getCardButtons) {
        getCardButtons.toList()
    }

    fun updatePosDialog(
        line1: String,
        line2: String = "",
        okButton: Boolean = false,
        cancelButton: Boolean = false,
        noButton: Boolean = false,
        yesButton: Boolean = false,
        inputButton: Boolean = false
    ) {
        idleHostCallbacks?.updatePosDialog(
            line1 = line1,
            line2 = line2,
            okButton = okButton,
            cancelButton = cancelButton,
            noButton = noButton,
            yesButton = yesButton,
            inputButton = inputButton
        )
    }

    // ---- Simple in-memory timer scheduler (10s resolution) ----
    data class ScheduledTimer(
        val timerId: String,
        val ownerModuleId: String,
        val logicalId: String,
        val intervalMs: Long?,      // non-null = repeating
        val atEpochMillis: Long?,   // non-null = one-shot
        var nextFireAt: Long
    )

    private val timers = mutableListOf<ScheduledTimer>()

    private fun removeExistingTimer(ownerModuleId: String, logicalId: String) {
        timers.removeAll { it.ownerModuleId == ownerModuleId && it.logicalId == logicalId }
    }

    fun scheduleIntervalTimer(ownerModuleId: String, id: String, intervalMs: Long): String {
        val now = System.currentTimeMillis()
        // Ensure uniqueness per module+logicalId by removing any existing timer with same id
        removeExistingTimer(ownerModuleId, id)
        val timerId = java.util.UUID.randomUUID().toString()
        timers += ScheduledTimer(
            timerId = timerId,
            ownerModuleId = ownerModuleId,
            logicalId = id,
            intervalMs = intervalMs,
            atEpochMillis = null,
            nextFireAt = now + intervalMs
        )
        return timerId
    }

    fun scheduleOneShotTimer(ownerModuleId: String, id: String, atEpochMillis: Long): String {
        // Ensure uniqueness per module+logicalId by removing any existing timer with same id
        removeExistingTimer(ownerModuleId, id)
        val timerId = java.util.UUID.randomUUID().toString()
        timers += ScheduledTimer(
            timerId = timerId,
            ownerModuleId = ownerModuleId,
            logicalId = id,
            intervalMs = null,
            atEpochMillis = atEpochMillis,
            nextFireAt = atEpochMillis
        )
        return timerId
    }

    fun cancelTimer(timerId: String) {
        timers.removeAll { it.timerId == timerId }
    }

    fun cancelTimersForModule(ownerModuleId: String) {
        timers.removeAll { it.ownerModuleId == ownerModuleId }
    }

    /**
     * Return timers due at or before [now] and update their nextFireAt/removal.
     *
     * Semantics:
     * - Interval timers (intervalMs != null): will fire once per poll cycle after
     *   their scheduled nextFireAt has passed; nextFireAt is advanced by
     *   intervalMs and they remain scheduled.
     * - One-shot timers (intervalMs == null): will fire once after their
     *   atEpochMillis/nextFireAt has passed and are then removed. If a module
     *   wants another firing, it must re-schedule explicitly.
     */
    fun pollDueTimers(now: Long): List<ScheduledTimer> {
        val due = timers.filter { it.nextFireAt <= now }
        due.forEach { timer ->
            if (timer.intervalMs != null) {
                // Repeating: schedule the next occurrence.
                timer.nextFireAt += timer.intervalMs
            } else {
                // One-shot: remove after first firing.
                timers.remove(timer)
            }
        }
        return due
    }

    // Card logos registered by modules for the idle screen.
    private val cardLogos: MutableList<CardLogo> = mutableListOf()

    fun addCardLogo(ownerModuleId: String, icon: String, hint: String? = null) {
        val exists = cardLogos.any { it.ownerModuleId == ownerModuleId && it.icon == icon && it.hint == hint }
        if (!exists) {
            cardLogos += CardLogo(ownerModuleId = ownerModuleId, icon = icon, hint = hint)
            idleHostCallbacks?.updateCardLogos(cardLogos.toList())
        }
    }

    fun removeCardLogosForModule(ownerModuleId: String) {
        val changed = cardLogos.removeAll { it.ownerModuleId == ownerModuleId }
        if (changed) {
            idleHostCallbacks?.updateCardLogos(cardLogos.toList())
        }
    }
    fun getCardLogoList(): List<CardLogo> = cardLogos.toList()

    // --- Advertising helpers forwarded to idle host ---
    fun updateAdvertisingItems(
        newItems: List<AdItem>,
        onClick: IdleAction? = null
    ) {
        idleHostCallbacks?.updateAdvertisingItems(newItems, onClick)
    }

    fun appendAdvertisingItems(extraItems: List<AdItem>) {
        idleHostCallbacks?.appendAdvertisingItems(extraItems)
    }

    fun setAdvertisingImage(
        file: String,
        durationMs: Long? = null,
        onClick: IdleAction? = null
    ) {
        idleHostCallbacks?.setAdvertisingImage(file, durationMs, onClick)
    }

    fun setOrAppendAdvertisingImage(
        file: String,
        durationMs: Long? = null,
        onClick: IdleAction? = null
    ) {
        idleHostCallbacks?.setOrAppendAdvertisingImage(file, durationMs, onClick)
    }

    /**
     * Update only the onClick handler for the current advertising content,
     * leaving the existing images/items unchanged.
     */
    fun setAdvertisingImageClick(onClick: IdleAction?) {
        idleHostCallbacks?.setAdvertisingImageClick(onClick)
    }

    fun clearAdvertising() {
        idleHostCallbacks?.updateAdvertisingItems(emptyList(), null)
    }

    // Global idle sprite configurations, controllable by modules.
    data class SpriteConfig(
        val ownerModuleId: String,
        val spriteSetId: String,
        val icon: String,
        val count: Int
    )

    // Keyed by (ownerModuleId, spriteSetId) so each module can manage multiple sets.
    private val spriteConfigs: MutableMap<Pair<String, String>, SpriteConfig> = mutableMapOf()

    /**
     * Update or remove a sprite set for a given module.
     * - If count > 0, the set is added/updated.
     * - If count <= 0, the set is removed.
     */
    fun updateSprites(ownerModuleId: String, spriteSetId: String, icon: String, count: Int) {
        val key = ownerModuleId to spriteSetId
        if (count > 0) {
            spriteConfigs[key] = SpriteConfig(
                ownerModuleId = ownerModuleId,
                spriteSetId = spriteSetId,
                icon = icon,
                count = count
            )
        } else {
            spriteConfigs.remove(key)
        }
    }

    /** Return a snapshot of all active sprite configs. */
    fun getSpriteConfigs(): List<SpriteConfig> = spriteConfigs.values.toList()

    fun setStatusBarBadgesEnabled(enabled: Boolean) {
        idleHostCallbacks?.setStatusBarBadgesEnabled(enabled)
    }

    fun getStatusBarBadges(): List<AppLineBadge> {
        return idleHostCallbacks?.getStatusBarBadges() ?: emptyList()
    }

    /** Return the epoch millis when any status-bar badge was last updated or removed. */
    fun getLastBadgeUpdateMs(): Long = lastBadgeUpdateMs

    fun getWidgetGridAutoColumns(): Int =
        idleHostCallbacks?.getWidgetGridAutoColumns() ?: 1

    /**
     * Look up the defaultValue for a module-level var by [varName] across all
     * registered modules. Returns the first matching defaultValue, or null if
     * no such var is defined.
     */
    fun getModuleVarDefault(varName: String): Any? {
        val modules = PayAppModuleRegistry.getOrCreateModules()
        modules.forEach { wrapper ->
            val manifest = wrapper.enginePlugin?.manifest ?: return@forEach
            val spec = manifest.moduleVars.firstOrNull { it.name.equals(varName, ignoreCase = true) }
            if (spec != null && spec.defaultValue != null) {
                return spec.defaultValue
            }
        }
        return null
    }

//    fun updateSecondaryScreen(ownerModuleId: String, node: RenderNode) {
//        idleHostCallbacks?.updateSecondaryScreen(ownerModuleId, node)
//    }
}