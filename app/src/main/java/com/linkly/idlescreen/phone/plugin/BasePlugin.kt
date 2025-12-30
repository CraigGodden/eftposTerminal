package com.linkly.idlescreen.phone.plugin

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.linkly.idlescreen.phone.PayApp.TransRec
import com.linkly.idlescreen.phone.idle.Action
import com.linkly.idlescreen.phone.idle.RenderNode
import kotlinx.serialization.json.*
import java.util.AbstractMap



abstract class BasePlugin : PluginContract {

    // holds all vars we get from TMS as well as any we create locally that we want to store
    final override var currentVars: JsonObject? = null


    // These are extracted form currentVars into these.
    final override var moduleEnabled: Boolean = false
    final override var allowLaunch: Boolean = false
    final override var allowWidget: Boolean = false
    final override var allowBadge: Boolean = false
    final override var allowQuickLaunch: Boolean = false
    final override var allowToasts: Boolean = false
    final override var requiresMerchantPassword: Boolean = false
    final override var onlyLaunchIfStandalone: Boolean = false
    final override var widgetNodeName: String = ""
    final override var widgetFileName: String = ""

    /**
     * Typed helper to read a value from currentVars with a default.
     * Usage: val foo: Int = getConfigVar("foo", 0)
     */
    @Suppress("UNCHECKED_CAST")
    protected fun <T> getConfigVar(key: String, default: T): T {
        val vars = currentVars ?: return default
        val elem = vars[key] ?: return default
        return try {
            when (default) {
                is Int -> elem.jsonPrimitive.intOrNull as T? ?: default
                is Long -> elem.jsonPrimitive.longOrNull as T? ?: default
                is Boolean -> elem.jsonPrimitive.booleanOrNull as T? ?: default
                is Double -> elem.jsonPrimitive.doubleOrNull as T? ?: default
                is Float -> elem.jsonPrimitive.doubleOrNull?.toFloat() as T? ?: default
                is String -> elem.jsonPrimitive.contentOrNull as T? ?: default
                else -> default
            }
        } catch (_: Exception) {
            default
        }
    }
    fun setConfigVar(key: String, value: Any) {
        val newVars = buildJsonObject {
            currentVars?.forEach { (k, v) -> put(k, v) }
            when (value) {
                is String -> put(key, value)
                is Boolean -> put(key, value)
                is Int -> put(key, value)
                is Long -> put(key, value)
                is Float -> put(key, value)
                is Double -> put(key, value)
                is JsonObject -> put(key, value)
                is JsonPrimitive -> put(key, value)
                else -> put(key, value.toString())
            }
        }
        // saveVars will persist and update currentVars without re-extracting
        saveVars(newVars)
    }

    fun debug(msg: String) =
        Log.d(
            pluginManifest.pluginId.takeIf { it.isNotBlank() }
                ?: this::class.simpleName
                ?: "Plugin",
            msg
        )

    fun updatePosDialog(
        line1: String,
        line2: String = "",
        okButton: Boolean = false,
        cancelButton: Boolean = false,
        noButton: Boolean = false,
        yesButton: Boolean = false,
        inputButton: Boolean = false
    ) {
        PluginManager.updatePosDialog(
            line1 = line1,
            line2 = line2,
            okButton = okButton,
            cancelButton = cancelButton,
            noButton = noButton,
            yesButton = yesButton,
            inputButton = inputButton
        )
    }

    //--------- TODO.... Replace with a proper UI system--------------
    // --- UI vars for the Demo.
    // - Need to replace with a proper UI system
    final override var wantsFullScreenUi: Boolean = false
    final override var wantsPopupUi: Boolean = false

    var pendingFullScreen: (@Composable (TransRec, Modifier, (PluginResult) -> Unit) -> Unit)? = null
    var pendingPopup: (@Composable (TransRec, Modifier, () -> Unit) -> Unit)? = null


    protected fun showScreen(
        fullScreen: Boolean = true,
        screen: @Composable (TransRec, Modifier, (PluginResult) -> Unit) -> Unit
    ): PluginResult {
        if (fullScreen) {
            pendingFullScreen = screen
            useFullScreenUi()   // same behaviour as manual flag
        }
        else
        {
            pendingPopup = { transRec, modifier, onDismissed ->
                screen(transRec, modifier) { _ -> onDismissed() }
            }
            usePopupUi()
        }
        return PluginResult.Continue
    }

    // ---- UI intent helpers
    fun useFullScreenUi() {
        wantsPopupUi = false
        wantsFullScreenUi = true
    }

    fun usePopupUi() {
        wantsPopupUi = true
        wantsFullScreenUi = false
    }

    fun useNoUi() {
        wantsPopupUi = false
        wantsFullScreenUi = false
    }
//-------------------------------------------------------------------



    // ---- Built-in handlers (kept from your interface)
    fun onPowerUp(): PluginResult {
        loadVars()
        Log.d(pluginManifest.pluginId, "onPowerUp: currentVars=$currentVars")
        return onAfterPowerUp()
    }

    fun onNewConfiguration(config: JsonObject): PluginResult {
        updateConfig(config)
        onAfterNewConfig(config)
        return PluginResult.Continue
    }

    /**
     * Merge incoming cfg into currentVars, then extract idle + module vars, then persist.
     */
    fun updateConfig(cfg: JsonObject) {
        val merged = buildJsonObject {
            currentVars?.forEach { (k, v) -> put(k, v) }
            cfg.forEach { (k, v) -> put(k, v) }
        }
        currentVars = merged

        Log.d(pluginManifest.pluginId, "onNewConfig: currentVars=$currentVars")

        extractIdleScreenVars()
        saveVars(merged)
    }

    /**
     * Extract common IdleScreen vars from currentVars,
     * then apply policy and call extractVarsFromConfig().
     */
    fun extractIdleScreenVars() {
        // Keep moduleEnabled in sync with persisted vars; default to true if absent
        moduleEnabled = currentVars?.get("moduleEnabled")?.jsonPrimitive?.booleanOrNull ?: true
        allowLaunch = currentVars?.get("allowLaunch")?.jsonPrimitive?.boolean ?: false
        allowWidget = currentVars?.get("allowWidget")?.jsonPrimitive?.boolean ?: false
        allowBadge = currentVars?.get("allowBadge")?.jsonPrimitive?.boolean ?: false
        allowQuickLaunch = currentVars?.get("allowQuickLaunch")?.jsonPrimitive?.boolean ?: false
        requiresMerchantPassword = currentVars?.get("requiresMerchantPassword")?.jsonPrimitive?.boolean ?: false
        onlyLaunchIfStandalone = currentVars?.get("onlyLaunchIfStandalone")?.jsonPrimitive?.boolean ?: false
        widgetNodeName = currentVars?.get("widgetNodeName")?.jsonPrimitive?.content ?: ""
        widgetFileName = currentVars?.get("widgetFileName")?.jsonPrimitive?.content ?: ""

        updateIdleScreenSettings()

        if (moduleEnabled)  onModuleEnabled() else onModuleDisabled()


       // extractVarsFromConfig()
    }

    /**
     * Enforce pluginManifest capabilities vs TMS desires.
     */
    fun updateIdleScreenSettings() {
        // App launcher
        if (allowLaunch && !pluginManifest.isLaunchable) {
            allowLaunch = false
        }
        addToLauncher(allowLaunch)

        // Status-bar quickLaunch
        if (allowQuickLaunch && !pluginManifest.isLaunchable) {
            allowQuickLaunch = false
        }
        addToStatusBarQuickLaunch(allowQuickLaunch)

        // Widgets
        if (allowWidget && !pluginManifest.isWidget) {
            allowWidget = false
        }

        // Badges
        if (allowBadge && !pluginManifest.isBadge) {
            allowBadge = false
        }

    }

    // ---- Persistence helpers

    fun loadVars(): JsonObject? {
        val loaded = PluginManager.loadPluginVars(pluginManifest.pluginId)
        if (loaded != null) {
            // keep in-memory + derived flags in sync
            currentVars = loaded
            extractIdleScreenVars()
        }
        return loaded
    }

    fun saveVars(vars: JsonObject? = null) {
        // Prefer explicitly-passed vars when provided and non-empty; otherwise
        // fall back to the current in-memory vars, and finally to an empty object.
        val effective = when {
            vars != null && vars.isNotEmpty() -> vars
            currentVars != null && currentVars!!.isNotEmpty() -> currentVars!!
            else -> buildJsonObject { }
        }
        currentVars = effective
        // Do not call extractIdleScreenVars() here; extraction happens on load/updateConfig.
        PluginManager.storePluginVars(pluginManifest.pluginId, effective)
    }



    fun buildHealthEntry(value: JsonObject): Map.Entry<String, JsonObject> =
        AbstractMap.SimpleEntry(pluginManifest.pluginId, value)

    fun addToLaunchBar(enabled: Boolean) {
        if (!pluginManifest.isLaunchable && enabled) return;

        val id = pluginManifest.pluginId
        val label = pluginManifest.launchName
        val icon = pluginManifest.launchIcon.ifBlank { "icons/apps.png" }
        PluginManager.setLaunchBarEntryEnabled(id, label, icon, enabled)
    }

    fun addToLauncher(enabled: Boolean) {
        if (!pluginManifest.isLaunchable && enabled) return;

        val label = pluginManifest.pluginId
        val icon = pluginManifest.launchIcon.ifBlank { "icons/apps.png" }
        PluginManager.setLauncherEntryEnabled(pluginManifest.pluginId, label, icon, enabled)
    }

    /** Add or remove this plugin from the status-bar quickLaunch strip. */
    fun addToStatusBarQuickLaunch(enabled: Boolean) {
        if (!pluginManifest.isLaunchable && enabled) return

        val id = pluginManifest.pluginId
        val label = pluginManifest.launchName
        val icon = pluginManifest.launchIcon.ifBlank { "icons/apps.png" }
        PluginManager.setStatusBarQuickLaunchEnabled(id, label, icon, enabled)
    }

    /** Convenience helper: explicitly remove this plugin from the status-bar quickLaunch strip. */
    fun removeFromStatusBarQuickLaunch() {
        val id = pluginManifest.pluginId
        // Passing enabled = false removes the quickLaunch entry for this plugin.
        PluginManager.setStatusBarQuickLaunchEnabled(id, pluginManifest.launchName, pluginManifest.launchIcon.ifBlank { "icons/apps.png" }, false)
    }

    /**
     * Update or create an idle widget for this plugin and attach an optional
     * click Action. If onClick is null, the existing onClick (if any) is
     * preserved.
     */
    fun updateWidget(appId: String, render: RenderNode, onClick: Action? = null) {
        PluginManager.updateWidget(appId, render, onClick)
    }

}