package com.linkly.idlescreen.phone.PayApp.plugin

import android.util.Log
import com.linkly.idlescreen.phone.idle.IdlePayload
import com.linkly.idlescreen.phone.idle.ModuleConfig

/**
 * Simple registry/factory for PayApp modules.
 * Each module name from IdlePayload.modules is mapped to a concrete implementation
 * under the com.linkly.idlescreen.phone.modules package.
 *
 * Modules are now always driven directly from the idle_payload `modules` section.
 */
object PayAppModuleRegistry {

    @Volatile
    private var cachedModules: List<PayAppModule> = emptyList()

    /** Return the most recently constructed module list. */
    val modules: List<PayAppModule>
        get() = cachedModules

    fun getOrCreateModules(payload: IdlePayload): List<PayAppModule> {
        val configs: List<ModuleConfig> = payload.modules
        val key = configs.joinToString(separator = "|") { it.name }
        Log.d("PayAppModuleRegistry", "Requested modules from payload.modules: $key")

        // Build modules from the current payload modules list. For each
        // ModuleConfig, we both instantiate the implementation and allow it
        // to pull flags from ModuleConfig.config.
        val modules = configs.mapNotNull { cfg ->
            val module = createModule(cfg.name)
            if (module is PayAppModuleWithConfig) {
                module.applyModuleConfig(cfg.config)
            }
            module
        }

        Log.d("PayAppModuleRegistry", "Instantiated ${modules.size} module(s) for key=$key")

        cachedModules = modules

        // Register engine plugins for all modules. PluginManager will
        // manage entry point dispatch (including OnPowerUp) using these
        // exact instances so currentVars are consistent.
        modules.forEach { module ->
            module.enginePlugin?.let { engine ->
                PluginManager.registerPlugin(engine)
            }
        }

        return modules
    }

    private fun createModule(name: String): PayAppModule? {
        // Try as a fully-qualified name first (in case JSON already provides it).
        tryInstantiate(name)?.let { return it }

        val simple = name.substringAfterLast('.')
        val slug = simple.removeSuffix("Impl").lowercase()
        val conventionalFqcn = "com.linkly.idlescreen.phone.modules.$slug.$simple"

        val instance = tryInstantiate(conventionalFqcn)
        if (instance == null) {
            Log.e(
                "PayAppModuleRegistry",
                "Unable to resolve module '$name' as either '$name' or '$conventionalFqcn'"
            )
        }
        return instance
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
