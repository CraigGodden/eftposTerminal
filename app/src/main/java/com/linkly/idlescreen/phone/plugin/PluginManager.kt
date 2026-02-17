package com.linkly.idlescreen.phone.plugin

import android.util.Log
import com.linkly.companion.api.CommonRequestProperties
import com.linkly.idlescreen.phone.PayApp.PayCfg
import com.linkly.idlescreen.phone.app.RenderNode
import com.linkly.idlescreen.phone.app.Action
import com.linkly.idlescreen.phone.app.ActionType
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
import com.linkly.idlescreen.phone.app.dumpAllModuleManifestsToFileDebug
import com.linkly.idlescreen.phone.modules.staticModuleNames
import java.io.File

// Controls our plugin management. Only should be ever one.
object PluginManager {
    val entryPointToPluginsMap: MutableMap<ModuleEntryPoints, MutableList<ModuleContract>> = mutableMapOf()
    @Volatile
    var appCallbacks: ModuleCallbacks? = null
        private set
    fun registerIdleHostCallbacks(callbacks: ModuleCallbacks) {
        appCallbacks = callbacks
    }
    @Volatile
    private var cachedModules: List<BaseModule> = emptyList()

    /** Return the most recently constructed module list. */
    val modules: List<BaseModule>
        get() = cachedModules


    val dispatch: (Action?) -> Unit = { action ->
        when (action?.type) {
            ActionType.OPEN_APP_LAUNCHER -> {   appCallbacks?.openAppLauncher()  }
            ActionType.LAUNCH_APP -> {   appCallbacks?.launchApp(action)   }
            ActionType.CALL_MODULE -> {  appCallbacks?.callModule(action)  }
            null -> {}
        }
    }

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
        val modules = getOrCreateModules()
        return modules .map { it.getModuleLanguageMap() }
            .fold(emptyMap()) { acc, map -> acc + map }
    }

    /**
     * Look up a module by its manifest.moduleId. Returns null if no
     * matching module has been constructed yet.
     */
    fun getModuleById(moduleId: String): BaseModule? =
        cachedModules.firstOrNull { it.manifest.moduleId == moduleId }

    fun getOrCreateModules(): List<BaseModule> {
        if (cachedModules.isNotEmpty()) return cachedModules

        // --------- Differ from the Terminal App here....

        val modules = staticModuleNames.mapNotNull { fqcn ->
            val module = tryInstantiate(fqcn)
            module
        }
        Log.d("PayAppModuleRegistry", "Instantiated ${modules.size} static module(s)")
        cachedModules = modules

        // Register engine plugins for all modules.
        modules.forEach { module ->
            module.let { engine ->
                registerPlugin(module)
            }
        }



        return modules
    }


    private fun tryInstantiate(fqcn: String): BaseModule? = try {
        val clazz = Class.forName(fqcn)
        val instance = clazz.getDeclaredConstructor().newInstance()
        Log.d("PayAppModuleRegistry", "Created module instance of $fqcn")
        instance as? BaseModule
    } catch (_: Throwable) {
        null
    }


    val payCfg =  PayCfg() ;

    fun getTheme(): IdleScreenLayout? =
        PayCfg.theme

}