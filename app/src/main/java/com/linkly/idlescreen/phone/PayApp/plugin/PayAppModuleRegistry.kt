package com.linkly.idlescreen.phone.PayApp.plugin

import android.util.Log
import com.linkly.idlescreen.phone.idle.IdlePayload
import com.linkly.idlescreen.phone.idle.ModuleConfig

/**
 * Simple registry/factory for PayApp modules.
 */
object PayAppModuleRegistry {

    @Volatile
    private var cachedModules: List<PayAppModule> = emptyList()

    /** Return the most recently constructed module list. */
    val modules: List<PayAppModule>
        get() = cachedModules

    /**
     * Build or return a static set of modules defined in code, independent of
     * the payload's modules list. The payload is used only to provide optional
     * per-module config (by name) when present.
     */
    fun getOrCreateModules(payload: IdlePayload): List<PayAppModule> {
        if (cachedModules.isNotEmpty()) return cachedModules

        // Define the modules that exist on this terminal in code. These names
        // should match the concrete implementation class names under
        // com.linkly.idlescreen.phone.modules.
        val staticModuleNames = listOf(
            "com.linkly.idlescreen.phone.modules.testmodule.TestModule",
            "com.linkly.idlescreen.phone.modules.weather.Weather",
            "com.linkly.idlescreen.phone.modules.settings.Settings",
            "com.linkly.idlescreen.phone.modules.multiacquirer.MultiAcquirer"
        )

        // Optional: build a lookup from payload modules by simple name so we
        // can still apply per-module config when available, without using the
        // payload to decide whether the module exists.
        val configBySimpleName: Map<String, ModuleConfig> = payload.modules.associateBy { cfg ->
            cfg.name.substringAfterLast('.')
        }

        val modules = staticModuleNames.mapNotNull { fqcn ->
            val module = tryInstantiate(fqcn)
            if (module is PayAppModuleWithConfig) {
                val simple = fqcn.substringAfterLast('.')
                configBySimpleName[simple]?.let { cfg ->
                    module.applyModuleConfig(cfg.config)
                }
            }
            module
        }

        Log.d("PayAppModuleRegistry", "Instantiated ${modules.size} static module(s)")

        // Mark each engine plugin as enabled; this now reflects that the
        // module exists in code, independent of the payload.modules list.
//        modules.forEach { module ->
//            val engine = module.enginePlugin
//            if (engine is BasePlugin) {
//                engine.moduleEnabled = true
//            }
//        }

        cachedModules = modules

        // Register engine plugins for all modules.
        modules.forEach { module ->
            module.enginePlugin?.let { engine ->
                PluginManager.registerPlugin(engine)
            }
        }

        return modules
    }


    private fun tryInstantiate(fqcn: String): PayAppModule? = try {
        val clazz = Class.forName(fqcn)
        val instance = clazz.getDeclaredConstructor().newInstance()
        Log.d("PayAppModuleRegistry", "Created module instance of $fqcn")
        instance as? PayAppModule
    } catch (_: Throwable) {
        null
    }
}
