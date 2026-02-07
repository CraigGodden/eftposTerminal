package com.linkly.idlescreen.phone.modules.weather

import com.linkly.idlescreen.phone.plugin.LaunchableScreen
import com.linkly.idlescreen.phone.plugin.ModuleControlType
import com.linkly.idlescreen.phone.plugin.ModuleVarSpec
import com.linkly.idlescreen.phone.plugin.ModuleVarType
import com.linkly.idlescreen.phone.plugin.ModuleEntryPoints
import com.linkly.idlescreen.phone.plugin.ModuleManifestInterface

/**
 * Manifest for the Weather module.
 */
class WeatherManifest : ModuleManifestInterface {
    override val moduleId: String = "weather"
 //   override val supportLaunch: Boolean = true
    override val launchableScreens  = listOf<LaunchableScreen>(
        LaunchableScreen(
            onLaunchBarForAutoBuild = true, // on LaunchBar if autoBuild is true
            onLauncher = true,  // will be on the launcher unless supportLaunch from TMS is false
            moduleId = moduleId,
            label  = "Weather", // Name that will show on the LaunchBar / Launcher
            icon = "☀️️󠁳󠁣󠁴󠁿",   // Emoji or icon path
            id ="showWeather"  // info for module to know how to launch
        ),
    )

    override val supportWidgets: Boolean = true
    override val supportBadges: Boolean = true
    override val supportToasts: Boolean = true
    override val mustHaveMerchantPassword: Boolean = false
    override val onlyLaunchIfStandalone: Boolean = false

    // Definition of variables that can be set by the merchant
    override val moduleVars: List<ModuleVarSpec> = listOf(
        ModuleVarSpec(
            name = "useCelsius",
            type = ModuleVarType.BOOLEAN,
            defaultValue = true,
            controlType = ModuleControlType.SWITCH,
            description = "Display temperatures in Celsius when true; Fahrenheit when false"
        )
    )

    override val registeredEntryPoints: Set<ModuleEntryPoints> = setOf(
        ModuleEntryPoints.OnPowerUp,
        ModuleEntryPoints.OnHealthMessageBuild
    )
}
