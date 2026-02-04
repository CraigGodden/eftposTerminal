package com.linkly.idlescreen.phone.modules.purchase

import com.linkly.idlescreen.phone.plugin.LaunchableScreen
import com.linkly.idlescreen.phone.plugin.ModuleControlType
import com.linkly.idlescreen.phone.plugin.ModuleEntryPoints
import com.linkly.idlescreen.phone.plugin.ModuleManifestInterface
import com.linkly.idlescreen.phone.plugin.ModuleVarSpec
import com.linkly.idlescreen.phone.plugin.ModuleVarType

class PurchaseManifest : ModuleManifestInterface {
    override val moduleId: String = "Purchase"
    override val launchableScreens  = listOf<LaunchableScreen>(
        LaunchableScreen(
            onLaunchBarForAutoBuild = true, // on LaunchBar if autoBuild is true
            onLauncher = true,  // will be on the launcher unless supportLaunch from TMS is false
            moduleId = moduleId,
            label  = "Eftpos", // Name that will show on the LaunchBar / Launcher
            icon = "💰️󠁳󠁣󠁴󠁿",   // Emoji or icon path
            reason ="PurchaseScreen"  // info for module to know how to launch
        ),
    )
    override val supportLaunch: Boolean = true
    override val supportWidgets: Boolean = false
    override val supportBadges: Boolean = false
    override val supportToasts: Boolean = false
    override val mustHaveMerchantPassword: Boolean = false
    override val onlyLaunchIfStandalone: Boolean = false

    override var moduleVars: List<ModuleVarSpec> = listOf(
        ModuleVarSpec(
            name = "maxAmountCents",
            type = ModuleVarType.INT,
            defaultValue = 100_00,
            description = "Maximum allowed purchase amount in cents",
            minInt = 0,
            controlType = ModuleControlType.SLIDER
        )
    )

    override val registeredEntryPoints: Set<ModuleEntryPoints> = setOf(
        ModuleEntryPoints.OnPowerUp,
        ModuleEntryPoints.OnMpos2Response
    )
}
