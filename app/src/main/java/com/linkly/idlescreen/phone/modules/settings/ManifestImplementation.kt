package com.linkly.idlescreen.phone.modules.settings

import com.linkly.idlescreen.phone.plugin.LaunchableScreen
import com.linkly.idlescreen.phone.plugin.ModuleVarSpec
import com.linkly.idlescreen.phone.plugin.ModuleEntryPoints
import com.linkly.idlescreen.phone.plugin.ModuleManifestInterface

/**
 * Manifest for the Settings module.

 */
class SettingsManifest : ModuleManifestInterface {
    override val moduleId: String = "Settings"
    override val supportLaunch: Boolean = true
    override val launchableScreens  = listOf<LaunchableScreen>(
        LaunchableScreen(
            onLaunchBarForAutoBuild = true, // on LaunchBar if autoBuild is true
            onLauncher = true,  // will be on the launcher unless supportLaunch from TMS is false
            moduleId = moduleId,
            label  = "Settings", // Name that will show on the LaunchBar / Launcher
            icon = "☰󠁳󠁣󠁴󠁿",   // Emoji or icon path
            reason ="showPurchase"  // info for module to know how to launch
        ),
    )

    override val supportWidgets: Boolean = false
    override val supportBadges: Boolean = false
    override val mustHaveMerchantPassword: Boolean = false
    override val onlyLaunchIfStandalone: Boolean = false

    override var moduleVars: List<ModuleVarSpec> = listOf()

    override val registeredEntryPoints: Set<ModuleEntryPoints> = setOf(
        ModuleEntryPoints.OnPowerUp
    )
}
