package com.linkly.idlescreen.phone.PayApp.plugin

import com.linkly.idlescreen.phone.PayApp.TransRec
import com.linkly.idlescreen.phone.idle.RenderNode
import com.linkly.idlescreen.phone.idle.Action
import com.linkly.idlescreen.phone.ui.IdleHostCallbacks
import kotlinx.serialization.json.JsonObject

// Controls our plugin management. Only should be ever one.
object PluginManager {
    val entryPointToPluginsMap: MutableMap<PluginEntryPoints, MutableList<PluginContract>> = mutableMapOf()
    // Do we like this?
    val uiEntries: MutableMap<String, PluginUi> = mutableMapOf()
    // Launchable app UIs keyed by pluginId/appId
    val uiLaunchable: MutableMap<String, PluginUiLaunchable> = mutableMapOf()
    // Extra buttons that modules can add to the GetCard screen.
    private val getCardButtons: MutableList<GetCardButton> = mutableListOf()

    // Host callbacks are set once by IdleScreen so plugins can request
    // updates to idle payload parts such as widgets.
    @Volatile
    private var idleHostCallbacks: IdleHostCallbacks? = null

    private fun runPlugins(entryPoint: PluginEntryPoints, callback: (PluginContract) -> PluginResult): PluginResult {
        val plugins = entryPointToPluginsMap[entryPoint] ?: return PluginResult.Continue
        for (plugin in plugins) {
            val result = callback(plugin)
            if (result.interrupt) return result
        }
        return PluginResult.Continue
    }

    @JvmStatic
    fun registerPlugin(
        plugin: PluginContract,
    ) {
        // Register the plugin for its entry points
        for (entryPoint in plugin.pluginManifest.registeredEntryPoints) {
            val pluginsForEntryPoint = entryPointToPluginsMap.getOrPut(entryPoint) { mutableListOf() }
            pluginsForEntryPoint.add(plugin)
        }

        // Register any inline UI (If available)
        plugin.pluginUi?.let { ui ->
            uiEntries[plugin.pluginManifest.pluginId] = ui
        }

        // Register any launchable UI (app-level) if available
        plugin.pluginUiLaunchable?.let { ui ->
            uiLaunchable[plugin.pluginManifest.pluginId.lowercase()] = ui
        }
    }


    @JvmStatic
    fun onPowerUp() {
        runPlugins(PluginEntryPoints.OnPowerUp) { plugin ->
            (plugin as? BasePlugin)?.onPowerUp() ?: plugin.onAfterPowerUp()
        }
    }


    @JvmStatic
    fun onTxnStart(currentTrans: TransRec): PluginResult {
        return runPlugins(PluginEntryPoints.OnTxnStart) { plugin ->
            plugin.onTxnStart(currentTrans)
        }
    }

    @JvmStatic
    fun onTmsLogonResponse() {
        runPlugins(PluginEntryPoints.OnTmsLogonResponse) { plugin ->
            plugin.onTmsLogonResponse()
        }
    }

    @JvmStatic
    fun onPosMessageRequest(message: Any) {
        runPlugins(PluginEntryPoints.OnPosMessageRequest) { plugin ->
            plugin.onPosMessageRequest(message)
        }
    }


    @JvmStatic
    fun onPosMessageResponse(message: Any) {
        runPlugins(PluginEntryPoints.OnPosMessageResponse) { plugin ->
            plugin.onPosMessageRequest(message)
        }
    }

    @JvmStatic
    fun onIdle() {
        runPlugins(PluginEntryPoints.OnIdle) { plugin ->
            plugin.onIdle()
            // Always return no action. On Idle we should not stop other plugins from running.
            PluginResult.Continue
        }
    }

    @JvmStatic
    fun onHealthMessageBuild(): Map<String, JsonObject>? {
        val healthData = mutableMapOf<String, JsonObject>()
        runPlugins(PluginEntryPoints.OnHealthMessageBuild) { plugin ->
            plugin.onHealthMessageBuild()?.let {
                healthData[it.key] = it.value
            }
            // Always return no action. We want all plugins to contribute to health data.
            PluginResult.Continue
        }
        return healthData.ifEmpty { null }
    }

    @JvmStatic
    fun onEftClientDisconnect() {
        runPlugins(PluginEntryPoints.OnEftClientDisconnect) { plugin ->
            plugin.onEftClientDisconnect()
        }
    }

    @JvmStatic
    fun onCloudV1Disconnect() {
        runPlugins(PluginEntryPoints.OnCloudV1Disconnect) { plugin ->
            plugin.onCloudV1Disconnect()
        }
    }

    fun registerIdleHostCallbacks(callbacks: IdleHostCallbacks) {
        idleHostCallbacks = callbacks
    }

    fun loadPluginVars(pluginId: String): JsonObject? =
        idleHostCallbacks?.loadPluginVars(pluginId)

    fun storePluginVars(pluginId: String, vars: JsonObject) {
        idleHostCallbacks?.storePluginVars(pluginId, vars)
    }

    fun updateWidget(appId: String, newRender: RenderNode, onClick: Action?) {
        idleHostCallbacks?.updateWidgetWithAction(appId, newRender, onClick)
    }

    fun removeWidget(appId: String) {
        idleHostCallbacks?.removeWidget(appId)
    }

    fun updateIdleBadge(appId: String, badge: Int?) {
        idleHostCallbacks?.updateBadge(appId, badge)
    }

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
    fun addSystemIcon(appId: String, icon: String, text: String?) {
        idleHostCallbacks?.addSystemIcon(appId, icon, text)
    }

    /**
     * Remove a system-line icon previously added for this appId.
     */
    fun removeSystemIcon(appId: String) {
        idleHostCallbacks?.removeSystemIcon(appId)
    }

    /**
     * Convenience wrapper used by PluginContract.addToSystemBar: builds the
     * display text from label+hint and forwards to addSystemIcon.
     */
    fun addSystemBarEntry(appId: String, label: String, icon: String?, hint: String?) {
        val text = if (!hint.isNullOrBlank()) "$label — $hint" else label
        val iconPath = icon ?: "icons/apps.png"
        addSystemIcon(appId, iconPath, text)
    }

    /**
     * Convenience wrapper used by PluginContract.removeFromSystemBar.
     */
    fun removeSystemBarEntry(appId: String) {
        removeSystemIcon(appId)
    }

    /** Allow plugins to register extra buttons for the Get Card screen. */
    fun addGetCardButton(button: GetCardButton) {
        synchronized(getCardButtons) {
            getCardButtons += button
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