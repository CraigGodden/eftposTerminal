package com.linkly.idlescreen.phone.plugin

import com.linkly.idlescreen.phone.idle.Action
import com.linkly.idlescreen.phone.idle.AdItem
import com.linkly.idlescreen.phone.idle.RenderNode
import kotlinx.serialization.json.JsonObject

/**
 * Callbacks exposed by the Idle host so modules/plugins can update
 * widgets, badges, system icons, and persist their own JSON vars.
 */
interface ModuleCallbacks {
    fun updateWidget(appId: String, newRender: RenderNode)
    fun updateWidgetWithAction(appId: String, newRender: RenderNode, onClick: Action?)
    fun removeWidget(appId: String)

    fun updateBadge(appId: String, badge: Int?)
    fun updateStatusBarBadge(key: String, icon: String?, text: String?)
    fun removeStatusBarBadge(key: String)

    fun addSystemIcon(name: String, icon: String, text: String?)
    fun removeSystemIcon(name: String)

    fun loadPluginVars(pluginId: String): JsonObject?
    fun storePluginVars(pluginId: String, vars: JsonObject)

    fun setLauncherEntryEnabled(pluginId: String, label: String, icon: String?, enabled: Boolean)
    fun setLaunchBarEntryEnabled(id: String, label: String, icon: String, enabled: Boolean)
    fun setStatusBarQuickLaunchEnabled(id: String, label: String, icon: String, enabled: Boolean)

    fun doMpos2Request(mpos2Request: Any)

    fun updatePosDialog(
        line1: String,
        line2: String = "",
        okButton: Boolean = false,
        cancelButton: Boolean = false,
        noButton: Boolean = false,
        yesButton: Boolean = false,
        inputButton: Boolean = false
    )

    fun updateAdvertisingItems(newItems: List<AdItem>)
    fun appendAdvertisingItems(extraItems: List<AdItem>)

    // Convenience helpers for a single image ad
    fun setAdvertisingImage(file: String, durationMs: Long? = null)
    fun setOrAppendAdvertisingImage(file: String, durationMs: Long? = null)
}