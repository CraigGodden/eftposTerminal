package com.linkly.idlescreen.phone.modules.settings

import com.linkly.idlescreen.phone.PayApp.plugin.PluginEntryPoints
import com.linkly.idlescreen.phone.PayApp.plugin.PluginManifestInterface

/**
 * Manifest for the Settings module.

 */
class SettingsManifest : PluginManifestInterface {
    override val pluginId: String = "Settings"
    override val launchIcon: String = "icons/menu.png"
    override val launchName: String = "Settings"
    override val isLaunchable: Boolean = true
    override val isWidget: Boolean = false
    override val isBadge: Boolean = false
    override val mustHaveMerchantPassword: Boolean = false
    override val onlyLaunchIfStandalone: Boolean = false


    override val registeredEntryPoints: Set<PluginEntryPoints> = setOf(
        PluginEntryPoints.OnPowerUp
    )
}
