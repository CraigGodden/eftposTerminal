package com.linkly.idlescreen.phone.modules.help

import com.linkly.idlescreen.phone.plugin.ModuleVarSpec
import com.linkly.idlescreen.phone.plugin.ModuleEntryPoints
import com.linkly.idlescreen.phone.plugin.ModuleManifestInterface

/**
 * Manifest for the Help module.

 */
class HelpManifest : ModuleManifestInterface {
    override val moduleId: String = "Help"
    override val launchIcon: String = "icons/menu.png"
    override val launchName: String = "Help"
    override val supportLaunch: Boolean = true
    override val supportWidgets: Boolean = false
    override val supportBadges: Boolean = false
    override val mustHaveMerchantPassword: Boolean = false
    override val onlyLaunchIfStandalone: Boolean = false

    override var moduleVars: List<ModuleVarSpec> = listOf()

    override val registeredEntryPoints: Set<ModuleEntryPoints> = setOf(
        ModuleEntryPoints.OnPowerUp
    )
}
