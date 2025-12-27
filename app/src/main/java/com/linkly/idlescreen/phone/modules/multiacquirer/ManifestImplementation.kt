package com.linkly.idlescreen.phone.modules.multiacquirer

import com.linkly.idlescreen.phone.PayApp.plugin.PluginEntryPoints
import com.linkly.idlescreen.phone.PayApp.plugin.PluginManifestInterface

class MultiAcquirerManifest : PluginManifestInterface {
    override val pluginId: String = "MultiAcquirer"
    override val launchIcon: String = "icons/pay.png"
    override val launchName: String = "Multi Acquirer"
    override val isLaunchable: Boolean = true
    override val isWidget: Boolean = false
    override val isBadge: Boolean = true
    override val mustHaveMerchantPassword: Boolean = false

    override val registeredEntryPoints: Set<PluginEntryPoints> = setOf(
        PluginEntryPoints.OnPowerUp,
        PluginEntryPoints.OnTxnStart,
        PluginEntryPoints.OnHealthMessageBuild
    )
}