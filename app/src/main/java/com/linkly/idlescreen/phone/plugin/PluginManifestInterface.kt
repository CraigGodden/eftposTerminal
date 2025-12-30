package com.linkly.idlescreen.phone.plugin

import kotlin.String


enum class ModuleVarType {
    STRING, INT, BOOLEAN, DOUBLE, JSON
}

data class ModuleVarSpec(
    val name: String,
    val type: ModuleVarType,
    val defaultValue: Any? = null,
    val required: Boolean = false,
    val description: String? = null
)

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
    val isToasts: Boolean
        get() = false

    val mustHaveMerchantPassword: Boolean
        get() = false
    val onlyLaunchIfStandalone: Boolean
        get() = false

    // Vars from TMS that are specific to this module
    val moduleVars: List<ModuleVarSpec>
        get() = emptyList()


    val registeredEntryPoints: Set<PluginEntryPoints>
}