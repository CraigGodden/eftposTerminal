package com.linkly.idlescreen.phone.PayApp

import android.util.Log
import com.linkly.idlescreen.phone.modules.staticModuleNames
import com.linkly.idlescreen.phone.plugin.BaseModule
import com.linkly.idlescreen.phone.plugin.PluginManager

/**
 * Simple registry/factory for PayApp modules.
 */
object PayAppModuleRegistry {

    @Volatile
    private var cachedModules: List<BaseModule> = emptyList()

    /** Return the most recently constructed module list. */
    val modules: List<BaseModule>
        get() = cachedModules

    /**
     * Look up a module by its manifest.moduleId. Returns null if no
     * matching module has been constructed yet.
     */
    fun getModuleById(moduleId: String): BaseModule? =
        cachedModules.firstOrNull { it.manifest.moduleId == moduleId }

    /**
     * Build or return a static set of modules defined in code, independent of
     * the payload's modules list. The payload is used only to provide optional
     * per-module config (by name) when present.
     */
    fun getOrCreateModules(): List<BaseModule> {
        if (cachedModules.isNotEmpty()) return cachedModules

        val modules = staticModuleNames.mapNotNull { fqcn ->
            val module = tryInstantiate(fqcn)
            module
        }

        Log.d("PayAppModuleRegistry", "Instantiated ${modules.size} static module(s)")
        cachedModules = modules

        // Register engine plugins for all modules.
        modules.forEach { module ->
            module.let { engine ->
                PluginManager.registerPlugin(module)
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
}