package com.linkly.idlescreen.phone.plugin

import kotlin.String


enum class ModuleVarType {
    STRING, INT, BOOLEAN, DOUBLE, JSON
}

// Optional: strongly-typed control hints for UIs that care about them.
enum class ModuleControlType {
    SWITCH,
    CHECKBOX,
    SLIDER,
    SELECT,
    TEXT
}

// Extended with optional constraints for TMS/config UIs
// - For INT: use minInt/maxInt
// - For DOUBLE: use minDouble/maxDouble
// - For STRING: use regex and/or allowedValues
// - controlType: UI hint (e.g. "switch", "slider", "select", "text")
// - placeholder: UI hint text for empty input fields
// - validationMessage: friendly error message when validation fails
// All are optional and default to null so existing specs keep working.
data class ModuleVarSpec(
    val name: String,
    val type: ModuleVarType,
    val defaultValue: Any? = null,
    val required: Boolean = false,
    val description: String? = null,
    val minInt: Long? = null,
    val maxInt: Long? = null,
    val minDouble: Double? = null,
    val maxDouble: Double? = null,
    val regex: String? = null,
    val allowedValues: List<String>? = null,
    val controlType: ModuleControlType? = null,
    val placeholder: String? = null,
    val validationMessage: String? = null
)

interface PluginManifestInterface {
    val pluginId: String

    //--- All of these define what the module can do.
    val launchIcon: String
        get() = "icons/apps.png"
    val launchName: String
        get() = pluginId
    val supportLaunch: Boolean
        get() = false
    val supportWidgets: Boolean
        get() = false
    val supportBadges: Boolean
        get() = false
    val supportToasts: Boolean
        get() = false
    val mustHaveMerchantPassword: Boolean
        get() = false
    val onlyLaunchIfStandalone: Boolean
        get() = false

    // Definition of the Vars from TMS that are specific to this module
    // - Not used inside the code.
    // - Hopefully we can convince Gradle to build the JSON manifest from this.
    val moduleVars: List<ModuleVarSpec>
        get() = emptyList()

    // OnEvents that this Module registers for.
    val registeredEntryPoints: Set<PluginEntryPoints>
}