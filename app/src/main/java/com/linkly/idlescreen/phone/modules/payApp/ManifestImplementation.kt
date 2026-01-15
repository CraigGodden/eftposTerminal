package com.linkly.idlescreen.phone.modules.payApp

import com.linkly.idlescreen.phone.plugin.ModuleControlType
import com.linkly.idlescreen.phone.plugin.ModuleVarSpec
import com.linkly.idlescreen.phone.plugin.ModuleEntryPoints
import com.linkly.idlescreen.phone.plugin.ModuleManifestInterface
import com.linkly.idlescreen.phone.plugin.ModuleVarType

class PayAppManifest : ModuleManifestInterface {
    override val moduleId: String = "PayApp"
    override val launchIcon: String = "icons/menu.png"
    override val launchName: String = "PayApp"
    override val supportLaunch: Boolean = false
    override val supportWidgets: Boolean = true
    override val supportBadges: Boolean = true
    override val mustHaveMerchantPassword: Boolean = false
    override val onlyLaunchIfStandalone: Boolean = false

    override var moduleVars: List<ModuleVarSpec> = listOf(
        ModuleVarSpec(
            name = "defaultLaunchModule",
            type = ModuleVarType.STRING,
            defaultValue = "Eftpos",
            controlType = ModuleControlType.TEXT,
            description = "Default App that launches on background click"
        ),
        ModuleVarSpec(
            name = "disableAllToasts",
            type = ModuleVarType.BOOLEAN,
            defaultValue = false,
            controlType = ModuleControlType.SWITCH,
            description = "Disable all toasts from Idle Screen"
        ),
        ModuleVarSpec(
            name = "disableAllWidgets",
            type = ModuleVarType.BOOLEAN,
            defaultValue = false,
            controlType = ModuleControlType.SWITCH,
            description = "Disable all Widgets from Idle Screen"
        ),
        ModuleVarSpec(
            name = "disableAllBadges",
            type = ModuleVarType.BOOLEAN,
            defaultValue = false,
            controlType = ModuleControlType.SWITCH,
            description = "Disable all Badges from Idle Screen"
        ),
        ModuleVarSpec(
            name = "disableQuickLaunch",
            type = ModuleVarType.BOOLEAN,
            defaultValue = false,
            controlType = ModuleControlType.SWITCH,
            description = "Disable all Modules from being on the QuickLaunchBar"
        ),
        ModuleVarSpec(
            name = "launchBarSettings",
            type = ModuleVarType.JSON,
            defaultValue = { },
            controlType = ModuleControlType.LAUNCH_BAR_SETTINGS,
            description = "Items for the Launch Bar"
        ),
        ModuleVarSpec(
            name = "StatusBarTimeFormat",
            type = ModuleVarType.STRING,
            defaultValue = "HH:mm",
            controlType = ModuleControlType.TEXT,
            description = "Time Format for the IdleScreen"
        ),
        ModuleVarSpec(
            name = "StatusBarDateFormat",
            type = ModuleVarType.STRING,
            defaultValue = "dd MMM yyyy",
            controlType = ModuleControlType.TEXT,
            description = "Date Format For the IdleScreen"
        ),
        ModuleVarSpec(
            name = "StatusBarBanner",
            type = ModuleVarType.STRING,
            defaultValue = "",
            controlType = ModuleControlType.TEXT,
            description = "Banner Image to display at the top of the Status Bar"
        ),
        ModuleVarSpec(
            name = "StatusBarBannerHeight",
            type = ModuleVarType.INT,
            defaultValue = 0,
            controlType = ModuleControlType.SLIDER,
            description = "Banner Image Height (0 = auto)",
        ),
        ModuleVarSpec(
            name = "CardLogoSize",
            type = ModuleVarType.INT,
            defaultValue = 40,  // 0 = auto
            controlType = ModuleControlType.SLIDER,
            description = "Card Logo Size in the Status Bar",
        ),
        ModuleVarSpec(
            name = "CardLogoPosition",
            type = ModuleVarType.STRING,
            defaultValue = "AFTER_BADGES",
            allowedValues = listOf(
                "NONE",
                "BEFORE_BANNER",
                "AFTER_BANNER",
                "AFTER_DATE",
                "AFTER_BADGES",
                "BOTTOM_OF_SCREEN"),
            controlType = ModuleControlType.SELECT,
            description = "Position of the Card Logos in the Status Bar",
        ),

        )

    override val registeredEntryPoints: Set<ModuleEntryPoints> = setOf(
        ModuleEntryPoints.OnPowerUp,
        ModuleEntryPoints.OnSystemReady
    )
}
