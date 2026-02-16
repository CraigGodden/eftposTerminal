package com.linkly.idlescreen.phone.plugin

import com.linkly.companion.api.CommonRequestProperties
import com.linkly.idlescreen.phone.PayApp.PayAppModuleRegistry
import com.linkly.idlescreen.phone.PayApp.PayCfg
import com.linkly.idlescreen.phone.app.RenderNode
import com.linkly.idlescreen.phone.app.Action
import com.linkly.idlescreen.phone.app.AdItem
import com.linkly.idlescreen.phone.app.AppLineBadge
import com.linkly.idlescreen.phone.app.BadgeDotStyle
import com.linkly.idlescreen.phone.app.IconText
import com.linkly.idlescreen.phone.app.IdleScreenLayout
import com.linkly.idlescreen.phone.app.StatusBarCardLogos
import com.linkly.idlescreen.phone.app.WidgetSection
import com.linkly.idlescreen.phone.app.Action as IdleAction
import kotlinx.serialization.json.JsonObject
import com.linkly.idlescreen.phone.app.IdleToast

// Controls our plugin management. Only should be ever one.
object PluginManager {
    val entryPointToPluginsMap: MutableMap<ModuleEntryPoints, MutableList<ModuleContract>> = mutableMapOf()
    @Volatile
    var appCallbacks: ModuleCallbacks? = null
        private set
    fun registerIdleHostCallbacks(callbacks: ModuleCallbacks) {
        appCallbacks = callbacks
    }
    val payCfg =  PayCfg() ;

    fun getTheme(): IdleScreenLayout? =
        PayCfg.theme
    @JvmStatic
    fun registerPlugin(plugin: ModuleContract,) {
        // Register the plugin for its entry points
        for (entryPoint in plugin.manifest.registeredEntryPoints) {
            val pluginsForEntryPoint = entryPointToPluginsMap.getOrPut(entryPoint) { mutableListOf() }
            pluginsForEntryPoint.add(plugin)
        }
    }
    fun getLanguageStringsFromModules(): Map<String, String>
    {
        val modules = PayAppModuleRegistry.getOrCreateModules()
        return modules .map { it.getModuleLanguageMap() }
            .fold(emptyMap()) { acc, map -> acc + map }

    }

}