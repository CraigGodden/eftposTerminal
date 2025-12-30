package com.linkly.idlescreen.phone.modules.settings

import com.linkly.idlescreen.phone.plugin.ModuleVarSpec
import com.linkly.idlescreen.phone.plugin.PluginEntryPoints
import com.linkly.idlescreen.phone.plugin.PluginManifestInterface

/**
 * Manifest for the Settings module.

 */
class SettingsManifest : PluginManifestInterface {
    override val pluginId: String = "Settings"
    override val launchIcon: String = "icons/menu.png"
    override val launchName: String = "Settings"
    override val supportLaunch: Boolean = true
    override val supportWidgets: Boolean = false
    override val supportBadges: Boolean = false
    override val mustHaveMerchantPassword: Boolean = false
    override val onlyLaunchIfStandalone: Boolean = false

    override var moduleVars: List<ModuleVarSpec> = listOf()

    override val registeredEntryPoints: Set<PluginEntryPoints> = setOf(
        PluginEntryPoints.OnPowerUp
    )
}
