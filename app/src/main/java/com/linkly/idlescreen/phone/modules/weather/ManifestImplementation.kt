package com.linkly.idlescreen.phone.modules.weather

import com.linkly.idlescreen.phone.plugin.ModuleControlType
import com.linkly.idlescreen.phone.plugin.ModuleVarSpec
import com.linkly.idlescreen.phone.plugin.ModuleVarType
import com.linkly.idlescreen.phone.plugin.PluginEntryPoints
import com.linkly.idlescreen.phone.plugin.PluginManifestInterface

/**
 * Manifest for the Weather module.
 */
class WeatherManifest : PluginManifestInterface {
    override val pluginId: String = "weather"
    override val launchIcon: String = "icons/sunny.png"
    override val launchName: String = "Weather"
    override val supportLaunch: Boolean = true
    override val supportWidgets: Boolean = false
    override val supportBadges: Boolean = false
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

    override val registeredEntryPoints: Set<PluginEntryPoints> = setOf(
        PluginEntryPoints.OnPowerUp,
        PluginEntryPoints.OnHealthMessageBuild
    )
}
