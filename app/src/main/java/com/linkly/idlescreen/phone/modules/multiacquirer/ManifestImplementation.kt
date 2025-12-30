package com.linkly.idlescreen.phone.modules.multiacquirer

import com.linkly.idlescreen.phone.plugin.ModuleVarSpec
import com.linkly.idlescreen.phone.plugin.PluginEntryPoints
import com.linkly.idlescreen.phone.plugin.PluginManifestInterface

class MultiAcquirerManifest : PluginManifestInterface {
    override val pluginId: String = "MultiAcquirer"
    override val launchIcon: String = "icons/pay.png"
    override val launchName: String = "Multi Acquirer"
    override val supportLaunch: Boolean = true
    override val supportWidgets: Boolean = false
    override val supportBadges: Boolean = true
    override val mustHaveMerchantPassword: Boolean = false

    override var moduleVars: List<ModuleVarSpec> = listOf()

    override val registeredEntryPoints: Set<PluginEntryPoints> = setOf(
        PluginEntryPoints.OnPowerUp,
        PluginEntryPoints.OnTxnStart,
        PluginEntryPoints.OnHealthMessageBuild
    )
}