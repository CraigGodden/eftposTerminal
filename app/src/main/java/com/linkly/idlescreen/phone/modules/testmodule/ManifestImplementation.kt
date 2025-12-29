package com.linkly.idlescreen.phone.modules.testmodule

import com.linkly.idlescreen.phone.plugin.ModuleVarSpec
import com.linkly.idlescreen.phone.plugin.PluginEntryPoints
import com.linkly.idlescreen.phone.plugin.PluginManifestInterface

/**
 * Minimal manifest for the TestModule so it can be treated like a plugin.
 */
class TestModuleManifest : PluginManifestInterface {
    override val pluginId: String = "TestModule"
    override val launchIcon: String = "icons/pay.png"
    override val launchName: String = "TestModule"
    override val isLaunchable: Boolean = true
    override val isWidget: Boolean = false
    override val isBadge: Boolean = true

    override var moduleVars: List<ModuleVarSpec> = listOf()

    override val registeredEntryPoints: Set<PluginEntryPoints> = setOf(
        PluginEntryPoints.OnPowerUp,
        PluginEntryPoints.OnTxnStart,
        PluginEntryPoints.OnCardRead,
        PluginEntryPoints.OnSelectAccount,
        PluginEntryPoints.OnPinEntry,
        PluginEntryPoints.OnProcessing,
        PluginEntryPoints.OnTxnComplete,
        PluginEntryPoints.OnHealthMessageBuild,
        PluginEntryPoints.OnHealthMessageResponse
    )
}
