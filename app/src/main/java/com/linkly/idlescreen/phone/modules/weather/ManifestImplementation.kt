package com.linkly.idlescreen.phone.modules.weather

import com.linkly.idlescreen.phone.PayApp.plugin.PluginEntryPoints
import com.linkly.idlescreen.phone.PayApp.plugin.PluginManifestInterface

/**
 * Manifest for the Weather module.
 */
class WeatherManifest : PluginManifestInterface {
    override val pluginId: String = "Weather"
    override val launchIcon: String = "icons/sunny.png"
    override val launchName: String = "Weather"
    override val isLaunchable: Boolean = true
    override val isWidget: Boolean = false
    override val isBadge: Boolean = false
    override val mustHaveMerchantPassword: Boolean = false
    override val onlyLaunchIfStandalone: Boolean = false

    override val registeredEntryPoints: Set<PluginEntryPoints> = setOf(
        PluginEntryPoints.OnPowerUp,
        PluginEntryPoints.OnHealthMessageBuild
    )
}

