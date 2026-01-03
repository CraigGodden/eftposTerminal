package com.linkly.idlescreen.phone.plugin

import com.linkly.idlescreen.phone.idle.RenderNode
import com.linkly.idlescreen.phone.idle.Action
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

    // Host callbacks are set once by IdleScreen so plugins can request
    // updates to idle payload parts such as widgets.
    @Volatile
    private var idleHostCallbacks: ModuleCallbacks? = null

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


//    @JvmStatic
//    fun onTxnStart(currentTrans: TransRec): ModuleResult {
//        return runPlugins(ModuleEntryPoints.OnTxnStart) { plugin ->
//            plugin.onTxnStart(currentTrans)
//        }
//    }
//
//
//
//    @JvmStatic
//    fun onPosMessageRequest(message: Any) {
//        runPlugins(ModuleEntryPoints.OnPosMessageRequest) { plugin ->
//            plugin.onPosMessageRequest(message)
//        }
//    }
//
//
//    @JvmStatic
//    fun onPosMessageResponse(message: Any) {
//        runPlugins(ModuleEntryPoints.OnPosMessageResponse) { plugin ->
//            plugin.onPosMessageRequest(message)
//        }
//    }

    fun registerIdleHostCallbacks(callbacks: ModuleCallbacks) {
        idleHostCallbacks = callbacks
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

    fun doMpos2Request(mpos2Request: Any) {
        idleHostCallbacks?.doMpos2Request(mpos2Request)
    }

    fun loadModuleVars(pluginId: String): JsonObject? =
        idleHostCallbacks?.loadModuleVars(pluginId)

    fun storeModuleVars(pluginId: String, vars: JsonObject) {
        idleHostCallbacks?.storeModuleVars(pluginId, vars)
    }

    fun updateWidget(appId: String, newRender: RenderNode, onClick: Action?) {
        idleHostCallbacks?.updateWidget(appId, newRender, onClick)
    }

    fun removeWidget(appId: String) {
        idleHostCallbacks?.removeWidget(appId)
    }

//    fun updateIdleBadge(appId: String, badge: Int?) {
//        idleHostCallbacks?.updateBadge(appId, badge)
//    }

    /**
     * Generic appLine update: key is the appLine entry name (e.g. "weather",
     * "quickLaunch"), icon/text are the new values to apply.
     */
    fun updateStatusBarBadge(key: String, icon: String?, text: String?) {
        idleHostCallbacks?.updateStatusBarBadge(key, icon, text)
    }

    /**
     * Remove a named appLine badge via the IdleHost callbacks.
     */
    fun removeStatusBarBadge(key: String) {
        idleHostCallbacks?.removeStatusBarBadge(key)
    }

    // New: plugin-driven app launcher registration
    fun setLauncherEntryEnabled(pluginId: String, label: String, icon: String?, enabled: Boolean) {
        idleHostCallbacks?.setLauncherEntryEnabled(pluginId, label, icon, enabled)
    }

    // New: plugin-driven launch bar registration
    fun setLaunchBarEntryEnabled(id: String, label: String, icon: String, enabled: Boolean) {
        idleHostCallbacks?.setLaunchBarEntryEnabled(id, label, icon, enabled)
    }

    /**
     * Return the launchable UI for a given appId (pluginId), if one
     * has been registered by a module.
     */
    fun getLaunchableUi(appId: String): PluginUiLaunchable? =
        uiLaunchable[appId.lowercase()]

    /**
     * Request that the IdleScreen add or remove this plugin from the
     * status-bar quickLaunch strip.
     */
    fun setStatusBarQuickLaunchEnabled(pluginId: String, label: String, icon: String, enabled: Boolean) {
        idleHostCallbacks?.setStatusBarQuickLaunchEnabled(pluginId, label, icon, enabled)
    }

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
}