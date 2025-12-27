package com.linkly.idlescreen.phone.PayApp.plugin

interface PluginManifestInterface {
    val pluginId: String

    val launchIcon: String
        get() = "icons/apps.png"
    val launchName: String
        get() = pluginId
    val isLaunchable: Boolean
        get() = false
    val isWidget: Boolean
        get() = false
    val isBadge: Boolean
        get() = false
    val mustHaveMerchantPassword: Boolean
        get() = false
    val onlyLaunchIfStandalone: Boolean
        get() = false

    val registeredEntryPoints: Set<PluginEntryPoints>
}