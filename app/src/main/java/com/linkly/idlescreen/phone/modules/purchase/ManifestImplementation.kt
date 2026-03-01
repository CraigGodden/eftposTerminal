package com.linkly.idlescreen.phone.modules.purchase


import com.linkly.idlescreen.phone.plugin.LaunchableScreen
import com.linkly.idlescreen.phone.plugin.ModuleControlType
import com.linkly.idlescreen.phone.plugin.ModuleEntryPoints
import com.linkly.idlescreen.phone.plugin.ModuleManifestInterface
import com.linkly.idlescreen.phone.plugin.ModuleVarSpec
import com.linkly.idlescreen.phone.plugin.ModuleVarType
import kotlinx.serialization.json.JsonPrimitive


class PurchaseManifest : ModuleManifestInterface {
    override val moduleId: String = "Purchase"
    override val launchableScreens  = listOf(
        LaunchableScreen(
            onLaunchBar = true, // on LaunchBar if autoBuild is true
            onLauncher = true,  // will be on the launcher unless supportLaunch from TMS is false
            moduleId = moduleId,

            label = "Purchase", // Name that will show on the LaunchBar / Launcher
            icon = "💰️",   // Emoji or icon path
            id = "PurchaseScreen"  // info for module to know how to launch
        ),

        LaunchableScreen(
            onLaunchBar = false, // on LaunchBar if autoBuild is true
            onLauncher = true,  // will be on the launcher unless supportLaunch from TMS is false
            moduleId = moduleId,
            label  = "Sales", // Name that will show on the LaunchBar / Launcher
            icon = "💰️",   // Emoji or icon path
            id ="SalesSelection"  // info for module to know how to launch
        ),
    )
    override val supportWidgets: Boolean = false
    override val supportBadges: Boolean = false
    override val supportToasts: Boolean = false
    override val mustHaveMerchantPassword: Boolean = false
    override val onlyLaunchIfStandalone: Boolean = false


    override var moduleVars: List<ModuleVarSpec> = listOf(
        ModuleVarSpec(
            name = "maxAmountCents",
            type = ModuleVarType.INT,
            defaultValue = JsonPrimitive(100_00),
            description = "Maximum allowed purchase amount in cents",
            minInt = 0,
            controlType = ModuleControlType.SLIDER
        ),
        ModuleVarSpec(
            name = "returnToIdleTimeout",
            type = ModuleVarType.INT,
            defaultValue = JsonPrimitive(0),
            description = "How long in seconds before returning to idle screen after a transaction (0 to disable)",
            minInt = 0,
            controlType = ModuleControlType.SLIDER
        )


    )

    override val registeredEntryPoints: Set<ModuleEntryPoints> = setOf(
        ModuleEntryPoints.OnPowerUp,
        ModuleEntryPoints.OnMpos2Response
    )
}
