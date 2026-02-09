package com.linkly.idlescreen.phone.modules.configuration

import com.linkly.idlescreen.phone.app.BadgeBarPosition
import com.linkly.idlescreen.phone.app.CardLogoPosition
import com.linkly.idlescreen.phone.app.MenuIconPosition
import com.linkly.idlescreen.phone.app.PoweredByPosition
import com.linkly.idlescreen.phone.app.SupportedFontFamilies
import com.linkly.idlescreen.phone.plugin.ModuleControlType
import com.linkly.idlescreen.phone.plugin.ModuleVarSpec
import com.linkly.idlescreen.phone.plugin.ModuleVarType
import com.linkly.idlescreen.phone.plugin.StyleSection
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put


/**
 * Shared theme-backed ModuleVarSpec definitions for the configuration module.
 * These describe how theme JSON can control positions of various bars.
 */




val rootFileDir = "files/banner"

fun getThemeModuleVars(): List<ModuleVarSpec> = listOf(



    ModuleVarSpec(
        name = "bannerName",
        themePath = StyleSection.banner.name,
        type = ModuleVarType.STRING,
        defaultValue = "banner.png",
        controlType = ModuleControlType.FILE_PICKER,

        rootDir = rootFileDir,
        description = "Banner Image to display at the top of the Status Bar"
    ),

    ModuleVarSpec(
        name = "fontsSupported",
        themePath = "theme",
        type = ModuleVarType.STRING,
        defaultValue = SupportedFontFamilies.entries.map { it.name },
        controlType = ModuleControlType.SELECT,
        description = "Fonts that the terminal has built in"
    ),

    // --- Color Theme Var example
    ModuleVarSpec(
        name = "widgetBackground",
        themePath = "theme.colors",
        type = ModuleVarType.STRING,
        defaultValue = "rgba(0,96,100,0.75)",
        controlType = ModuleControlType.TEXT,
        description = "Background color for Widgets"
    ),


    // Theme Position Variables
    ModuleVarSpec(
        name ="position",
        type = ModuleVarType.STRING,
        controlType = ModuleControlType.SELECT,
        themePath = StyleSection.badgeBar.name,
        allowedValues = BadgeBarPosition.entries.map { it.name },
        defaultValue = BadgeBarPosition.ON_STATUS_BAR.name,
        description = "Position of the Badge Bar on the Idle Screen"
    ),
    ModuleVarSpec(
        name ="position",
        type = ModuleVarType.STRING,
        controlType = ModuleControlType.SELECT,
        themePath = StyleSection.cardLogoBar.name,
        allowedValues = CardLogoPosition.entries.map { it.name },
        defaultValue = CardLogoPosition.BOTTOM_OF_SCREEN.name,
        description = "Position of the CardLogo Bar on the Idle Screen"
    ),
    ModuleVarSpec(
        name ="position",
        type = ModuleVarType.STRING,
        controlType = ModuleControlType.SELECT,
        themePath = StyleSection.cardLogoBar.name,
        allowedValues = CardLogoPosition.entries.map { it.name },
        defaultValue = CardLogoPosition.BOTTOM_OF_SCREEN.name,
        description = "Position of the CardLogo Bar on the Idle Screen"
    ),
    ModuleVarSpec(
        name ="menuButtonPosition",
        type = ModuleVarType.STRING,
        controlType = ModuleControlType.SELECT,
        themePath = StyleSection.badgeBar.name,
        allowedValues = MenuIconPosition.entries.map { it.name },
        defaultValue = MenuIconPosition.RIGHT_OF_TIME.name,
        description = "Position of the MenuIcon on the Idle Screen"
    ),

    ModuleVarSpec(
        name = "position",
        themePath = StyleSection.linkly.name + ".poweredBy",
        allowedValues = PoweredByPosition.entries.map { it.name },
        defaultValue = PoweredByPosition.BOTTOM_CENTER.name,
        type = ModuleVarType.STRING,
        controlType = ModuleControlType.SELECT,
        description = "Position of the Powered By Logo on the Idle Screen"
    ),

    ModuleVarSpec(
        name = "imageSizeDp",
        themePath = StyleSection.linkly.name + ".poweredBy",
        allowedValues = listOf("BOTTOM_CENTER", "NONE"),
        defaultValue = 24,
        type = ModuleVarType.STRING,
        controlType = ModuleControlType.SELECT,
        description = "Position of the Linkly Powered By Logo on the Idle Screen"
    ),

    // LaunchBar in the theme
    ModuleVarSpec(
        name = "launchBarSettings",
        group = "Launch Bar",
        themePath = StyleSection.launchBar.name + ".items",
        type = ModuleVarType.JSON,
        defaultValue = buildJsonObject {
            put("autoCreateLaunchBar", false)
//            put("items", buildJsonArray {
//                add(
//                    buildJsonObject {
//                        put("id", JsonPrimitive("purchase"))
//                        put("icon", JsonPrimitive("icons/pay.png"))
//                        put("label", JsonPrimitive("Purchase"))
//                        put("onClick", buildJsonObject {
//                            put("type", JsonPrimitive("LAUNCH_APP"))
//                            put("appId", JsonPrimitive("purchase"))
//                        })
//                    }
//                )
//                add(
//                    buildJsonObject {
//                        put("id", JsonPrimitive("apps"))
//                        put("icon", JsonPrimitive("icons/apps.png"))
//                        put("label", JsonPrimitive("Apps"))
//                        put("onClick", buildJsonObject {
//                            put("type", JsonPrimitive("OPEN_APP_LAUNCHER"))
//                        })
//                    }
//                )
//            })
        },
        controlType = ModuleControlType.LAUNCH_BAR_SETTINGS,
        description = "Settings for the Launch Bar"
    )



)
