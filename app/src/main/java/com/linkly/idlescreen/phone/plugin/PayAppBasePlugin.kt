package com.linkly.idlescreen.phone.plugin

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.linkly.idlescreen.phone.PayApp.TransRec

/**
 * Convenience base class for PayApp modules that are also engine plugins.
 *
 * - Inherits all engine behaviour and shared state from [BasePlugin]
 * - Implements [PayAppModule] and wires [enginePlugin] back to this instance
 *
 * Use this for modules that participate in the PayApp transaction flow and
 * also register as engine plugins:
 *
 *   class TestModule : PayAppBasePlugin() {
 *       override val pluginManifest: PluginManifestInterface = TestModuleManifest()
 *       override val name: String = pluginManifest.pluginId
 *       // ...overrides...
 *   }
 */
abstract class PayAppBasePlugin : BasePlugin(), PayAppModule {

    /**
     * By default, the engine plugin for a PayApp module *is* the module itself.
     */
    override val enginePlugin: BasePlugin
        get() = this


}
