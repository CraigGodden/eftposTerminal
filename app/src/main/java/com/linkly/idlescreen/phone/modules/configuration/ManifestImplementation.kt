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



    private val globalGroup = "Global Module Settings"


    override var moduleVars: List<ModuleVarSpec> =
        getGlobalModuleSettingVars() +
        getThemeModuleVars()


    override val registeredEntryPoints: Set<ModuleEntryPoints> = setOf(
        ModuleEntryPoints.OnPowerUp,
        ModuleEntryPoints.OnHealthMessageBuild,
        ModuleEntryPoints.OnSystemReady
    )

    fun getGlobalModuleSettingVars(): List<ModuleVarSpec> {
        return listOf(
            ModuleVarSpec(
                name = "defaultLaunchModule",
                group = globalGroup,
                type = ModuleVarType.STRING,
                defaultValue = "purchase",
                controlType = ModuleControlType.TEXT,
                description = "Default App that launches on background click"
            ),
            ModuleVarSpec(
                name = "defaultSecondaryScreen",
                group = globalGroup,
                type = ModuleVarType.JSON,
                defaultValue = "",
                controlType = ModuleControlType.TEXT,
                description = "Default Widget for Secondary Screen. Banner is the built in default if this is empty"
            ),
            ModuleVarSpec(
                name = "disableAllToasts",
                group = globalGroup,
                type = ModuleVarType.BOOLEAN,
                defaultValue = false,
                controlType = ModuleControlType.SWITCH,
                description = "Disable all toasts from Idle Screen"
            ),
            ModuleVarSpec(
                name = "disableAllWidgets",
                group = globalGroup,
                type = ModuleVarType.BOOLEAN,
                defaultValue = false,
                controlType = ModuleControlType.SWITCH,
                description = "Disable all Widgets from Idle Screen"
            ),
            ModuleVarSpec(
                name = "disableAllBadges",
                group = globalGroup,
                type = ModuleVarType.BOOLEAN,
                defaultValue = false,
                controlType = ModuleControlType.SWITCH,
                description = "Disable all Badges from Idle Screen"
            ),
            ModuleVarSpec(
                name = "disableQuickLaunch",
                group = globalGroup,
                type = ModuleVarType.BOOLEAN,
                defaultValue = false,
                controlType = ModuleControlType.SWITCH,
                description = "Disable all Modules from being on the QuickLaunchBar"
            ),


        )
    }


}
