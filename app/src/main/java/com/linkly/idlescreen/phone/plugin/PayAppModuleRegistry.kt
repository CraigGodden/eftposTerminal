package com.linkly.idlescreen.phone.plugin

import android.util.Log
import com.linkly.idlescreen.phone.idle.IdlePayload
import com.linkly.idlescreen.phone.modules.staticModuleNames

/**
 * Simple registry/factory for PayApp modules.
 */
object PayAppModuleRegistry {

    @Volatile
    private var cachedModules: List<PayAppInterface> = emptyList()

    /** Return the most recently constructed module list. */
    val modules: List<PayAppInterface>
        get() = cachedModules

    /**
     * Look up a module by its manifest.moduleId. Returns null if no
     * matching module has been constructed yet.
     */
    fun getModuleById(moduleId: String): PayAppInterface? =
        cachedModules.firstOrNull { it.enginePlugin?.manifest?.moduleId == moduleId }

    /**
     * Build or return a static set of modules defined in code, independent of
     * the payload's modules list. The payload is used only to provide optional
     * per-module config (by name) when present.
     */
    fun getOrCreateModules(payload: IdlePayload): List<PayAppInterface> {
        if (cachedModules.isNotEmpty()) return cachedModules

        // Define the modules that exist on this terminal in code. These names
        // should match the concrete implementation class names under
        // com.linkly.idlescreen.phone.modules.
//        val staticModuleNames = listOf(
//            "com.linkly.idlescreen.phone.modules.testmodule.TestModule",
//            "com.linkly.idlescreen.phone.modules.weather.Weather",
//            "com.linkly.idlescreen.phone.modules.settings.Settings",
//            "com.linkly.idlescreen.phone.modules.multiacquirer.MultiAcquirer"
//        )



        val modules = staticModuleNames.mapNotNull { fqcn ->
            val module = tryInstantiate(fqcn)
            module
        }

        Log.d("PayAppModuleRegistry", "Instantiated ${modules.size} static module(s)")
        cachedModules = modules

        // Register engine plugins for all modules.
        modules.forEach { module ->
            module.enginePlugin?.let { engine ->
                PluginManager.registerPlugin(engine)
            }
        }

        return modules
    }


    private fun tryInstantiate(fqcn: String): PayAppInterface? = try {
        val clazz = Class.forName(fqcn)
        val instance = clazz.getDeclaredConstructor().newInstance()
        Log.d("PayAppModuleRegistry", "Created module instance of $fqcn")
        instance as? PayAppInterface
    } catch (_: Throwable) {
        null
    }
}
