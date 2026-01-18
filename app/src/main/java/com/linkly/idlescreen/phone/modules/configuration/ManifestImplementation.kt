package com.linkly.idlescreen.phone.modules.configuration

import com.linkly.idlescreen.phone.app.BadgeBarPosition
import com.linkly.idlescreen.phone.app.CardLogoPosition
import com.linkly.idlescreen.phone.app.QuickLaunchBarPosition
import com.linkly.idlescreen.phone.plugin.ModuleCategory
import com.linkly.idlescreen.phone.plugin.ModuleControlType
import com.linkly.idlescreen.phone.plugin.ModuleVarSpec
import com.linkly.idlescreen.phone.plugin.ModuleEntryPoints
import com.linkly.idlescreen.phone.plugin.ModuleManifestInterface
import com.linkly.idlescreen.phone.plugin.ModuleVarType
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.JsonPrimitive

class ConfigurationManifest : ModuleManifestInterface {
    override val moduleId: String = "Configuration"

    override val launchIcon: String = "icons/menu.png"
    override val launchName: String = "Configuration"
    override val supportLaunch: Boolean = false
    override val supportWidgets: Boolean = true
    override val supportBadges: Boolean = true
    override val mustHaveMerchantPassword: Boolean = false
    override val onlyLaunchIfStandalone: Boolean = false

    override val version: String = "1.0"
    override val tags: List<String> = listOf("configuration", "settings", "global")
    override val category = ModuleCategory.CONFIGURATION
    override val description: String = "Module to configure global settings for the Idle Screen"

    override var moduleVars: List<ModuleVarSpec> = listOf(
        ModuleVarSpec(
            name = "defaultLaunchModule",
            group = "Global Module Settings",
            type = ModuleVarType.STRING,
            defaultValue = "purchase",
            controlType = ModuleControlType.TEXT,
            description = "Default App that launches on background click"
        ),
        ModuleVarSpec(
            name = "disableAllToasts",
            group = "Global Module Settings",
            type = ModuleVarType.BOOLEAN,
            defaultValue = false,
            controlType = ModuleControlType.SWITCH,
            description = "Disable all toasts from Idle Screen"
        ),
        ModuleVarSpec(
            name = "disableAllWidgets",
            group = "Global Module Settings",
            type = ModuleVarType.BOOLEAN,
            defaultValue = false,
            controlType = ModuleControlType.SWITCH,
            description = "Disable all Widgets from Idle Screen"
        ),
        ModuleVarSpec(
            name = "disableAllBadges",
            group = "Global Module Settings",
            type = ModuleVarType.BOOLEAN,
            defaultValue = false,
            controlType = ModuleControlType.SWITCH,
            description = "Disable all Badges from Idle Screen"
        ),
        ModuleVarSpec(
            name = "disableQuickLaunch",
            group = "Global Module Settings",
            type = ModuleVarType.BOOLEAN,
            defaultValue = false,
            controlType = ModuleControlType.SWITCH,
            description = "Disable all Modules from being on the QuickLaunchBar"
        ),

        ModuleVarSpec(
            name = "TimeFormat",
            type = ModuleVarType.STRING,
            defaultValue = "HH:mm a",
            controlType = ModuleControlType.TEXT,
            description = "Time Format for the IdleScreen"
        ),
        ModuleVarSpec(
            name = "DateFormat",
            type = ModuleVarType.STRING,
            defaultValue = "dd MMM yyyy",
            controlType = ModuleControlType.TEXT,
            description = "Date Format For the IdleScreen"
        ),
        ModuleVarSpec(
            name = "BannerName",
            group = "Banner",
            type = ModuleVarType.STRING,
            defaultValue = "icons/anzwl_header3.png",
            controlType = ModuleControlType.TEXT,
            description = "Banner Image to display at the top of the Status Bar"
        ),
        ModuleVarSpec(
            name = "BannerHeight",
            group = "Banner",
            type = ModuleVarType.INT,
            defaultValue = 0,
            controlType = ModuleControlType.SLIDER,
            description = "Banner Image Height (0 = auto)",
        ),
        ModuleVarSpec(
            name = "CardLogoSize",
            group = "Card Logo",
            type = ModuleVarType.INT,
            defaultValue = 64,  // 0 = auto
            controlType = ModuleControlType.SLIDER,
            description = "Card Logo Size in the Status Bar ( 0 = fit on one line)",
        ),
        ModuleVarSpec(
            name = "CardLogoScrollSpeed",
            group = "Card Logo",
            type = ModuleVarType.INT,
            defaultValue = 30000,
            minInt = 5000,
            maxInt = 100000,
            controlType = ModuleControlType.SLIDER,
            description = "Scroll Speed of the Card Logos if they exceed the screen width (in milliseconds)",
        ),
        ModuleVarSpec(
            name = "CardLogoPosition",
            group = "Card Logo",
            type = ModuleVarType.STRING,
            defaultValue = CardLogoPosition.BOTTOM_OF_SCREEN,
            allowedValues = CardLogoPosition.entries
                .map { it.name },
            controlType = ModuleControlType.SELECT,
            description = "Position of the Card Logos on the IdleScreen",
        ),
        ModuleVarSpec(
            name = "BadgeBarPosition",
            group = "Badge",
            type = ModuleVarType.STRING,
            defaultValue = BadgeBarPosition.ON_STATUS_BAR,
            allowedValues = BadgeBarPosition.entries
                .map { it.name },
            controlType = ModuleControlType.SELECT,
            description = "Position of the Badges on the IdleScreen",
        ),
        ModuleVarSpec(
            name = "QuickLaunchBarPosition",
            group = "Badge",
            type = ModuleVarType.STRING,
            defaultValue = QuickLaunchBarPosition.NONE,
            allowedValues = QuickLaunchBarPosition.entries
                .map { it.name },
            controlType = ModuleControlType.SELECT,
            description = "Position of the Quick Launch Bar on the IdleScreen",
        ),
        ModuleVarSpec(
            name = "launchBarSettings",
            group = "Launch Bar",
            type = ModuleVarType.JSON,
            defaultValue = buildJsonObject {
                put("items", buildJsonArray {
                    add(
                        buildJsonObject {
                            put("id", JsonPrimitive("purchase"))
                            put("icon", JsonPrimitive("icons/pay.png"))
                            put("label", JsonPrimitive("Purchase"))
                            put("onClick", buildJsonObject {
                                put("type", JsonPrimitive("LAUNCH_APP"))
                                put("appId", JsonPrimitive("purchase"))
                            })
                        }
                    )
                    add(
                        buildJsonObject {
                            put("id", JsonPrimitive("apps"))
                            put("icon", JsonPrimitive("icons/apps.png"))
                            put("label", JsonPrimitive("Apps"))
                            put("onClick", buildJsonObject {
                                put("type", JsonPrimitive("OPEN_APP_LAUNCHER"))
                            })
                        }
                    )
                })
            },
            controlType = ModuleControlType.LAUNCH_BAR_SETTINGS,
            description = "Settings for the Launch Bar"
        ),
        )

    override val registeredEntryPoints: Set<ModuleEntryPoints> = setOf(
        ModuleEntryPoints.OnPowerUp,
        ModuleEntryPoints.OnSystemReady
    )
}
