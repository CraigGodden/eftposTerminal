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
import com.linkly.idlescreen.phone.plugin.StyleSection
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.put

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
            name = "bannerName",
            themePath = StyleSection.banner.name,
            type = ModuleVarType.STRING,
            defaultValue = "icons/anzwl_header3.png",
            controlType = ModuleControlType.TEXT,
            description = "Banner Image to display at the top of the Status Bar"
        ),
        ModuleVarSpec(
            name = "launchBarSettings",
            group = "Launch Bar",
            themePath = "style.launchBar.items",
            type = ModuleVarType.JSON,
            defaultValue = buildJsonObject {
                put("allowModules", false)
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
        ModuleVarSpec(
            name = "position",
            themePath = "style.badgeBar",
            type = ModuleVarType.THEME,
            allowedValues = BadgeBarPosition.entries.map { it.name },
            defaultValue = BadgeBarPosition.ON_STATUS_BAR.name,
            controlType = ModuleControlType.SELECT,
            description = "Position of the Badge Bar on the Idle Screen"
        ),
        ModuleVarSpec(
            name = "position",
            themePath = "style.quickLaunchBar",
            type = ModuleVarType.STRING,
            allowedValues = QuickLaunchBarPosition.entries.map { it.name },
            defaultValue = QuickLaunchBarPosition.ON_STATUS_BAR.name,
            controlType = ModuleControlType.SELECT,
            description = "Position of the QuickLaunch Bar on the Idle Screen"
        ),
        ModuleVarSpec(
            name = "position",
            themePath = "style.cardLogoBar",
            type = ModuleVarType.STRING,
            allowedValues = CardLogoPosition.entries.map { it.name },
            defaultValue = CardLogoPosition.BOTTOM_OF_SCREEN.name,
            controlType = ModuleControlType.SELECT,
            description = "Position of the CardLogo Bar on the Idle Screen"
        ),
    )

    override val registeredEntryPoints: Set<ModuleEntryPoints> = setOf(
        ModuleEntryPoints.OnPowerUp,
        ModuleEntryPoints.OnHealthMessageBuild,
        ModuleEntryPoints.OnSystemReady
    )
}
