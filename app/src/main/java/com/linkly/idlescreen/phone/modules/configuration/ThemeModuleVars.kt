package com.linkly.idlescreen.phone.modules.configuration

import com.linkly.idlescreen.phone.app.BadgeBarPosition
import com.linkly.idlescreen.phone.app.CardLogoPosition
import com.linkly.idlescreen.phone.app.QuickLaunchBarPosition
import com.linkly.idlescreen.phone.plugin.ModuleControlType
import com.linkly.idlescreen.phone.plugin.ModuleVarSpec
import com.linkly.idlescreen.phone.plugin.ModuleVarType
import com.linkly.idlescreen.phone.plugin.StyleSection
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.JsonPrimitive


/**
 * Shared theme-backed ModuleVarSpec definitions for the configuration module.
 * These describe how theme JSON can control positions of various bars.
 */

// Standard ModuleVar for a theme.position Var.
private fun baseThemePosition(themePath: String,
                              allowedVals: List<String> = emptyList(),
                              defaultVal: String? = null,
                              description: String? = null,): ModuleVarSpec =
    ModuleVarSpec(
        "position",
        type = ModuleVarType.STRING,
        controlType = ModuleControlType.SELECT,
        themePath = themePath,
        allowedValues = allowedVals,
        defaultValue = defaultVal,
        description = description
    )


//private fun baseTheme(name: String,
//                      type: ModuleVarType,
//                      controlType: ModuleControlType,
//                      themePath: String,allowedValues: List<String> = emptyList(),
//                      defaultValue: Any? = null,description: String? = null,): ModuleVarSpec =
//    ModuleVarSpec(
//        name = name,
//        description = description,
//        type = type,
//        allowedValues = allowedValues,
//        defaultValue = defaultVal,
//        themePath = themePath,
//        controlType = controlType
//    )




fun getThemeModuleVars(): List<ModuleVarSpec> = listOf(

    ModuleVarSpec(
        name = "bannerName",
        themePath = StyleSection.banner.name,
        type = ModuleVarType.STRING,
        defaultValue = "icons/anzwl_header3.png",
        controlType = ModuleControlType.TEXT,
        description = "Banner Image to display at the top of the Status Bar"
    ),

    // Theme Position Variables
    baseThemePosition(
        themePath = StyleSection.badgeBar.name,
        allowedVals = BadgeBarPosition.entries.map { it.name },
        defaultVal = BadgeBarPosition.ON_STATUS_BAR.name,
        description = "Position of the Badge Bar on the Idle Screen"
    ),
    baseThemePosition(
        themePath = StyleSection.quickLaunchBar.name,
        allowedVals = QuickLaunchBarPosition.entries.map { it.name },
        defaultVal = QuickLaunchBarPosition.ON_STATUS_BAR.name,
        description = "Position of the QuickLaunch Bar on the Idle Screen"
    ),
    baseThemePosition(
        themePath = StyleSection.cardLogoBar.name,
        allowedVals = CardLogoPosition.entries.map { it.name },
        defaultVal = CardLogoPosition.BOTTOM_OF_SCREEN.name,
        description = "Position of the CardLogo Bar on the Idle Screen"
    ),
    baseThemePosition(
        themePath = StyleSection.cardLogoBar.name,
        allowedVals = CardLogoPosition.entries.map { it.name },
        defaultVal = CardLogoPosition.BOTTOM_OF_SCREEN.name,
        description = "Position of the CardLogo Bar on the Idle Screen"
    ),


    // "imageSizeDp": 24,
    //        "imageName": "icons/poweredbylinkly2.png"


    ModuleVarSpec(
        name = "position",
        themePath = StyleSection.linkly.name + ".poweredBy",
        allowedValues = listOf("BOTTOM_CENTER", "NONE"),
        defaultValue = "BOTTOM_CENTER",
        type = ModuleVarType.STRING,
        controlType = ModuleControlType.SELECT,
        description = "Position of the Linkly Powered By Logo on the Idle Screen"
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
    )



)
