package com.linkly.idlescreen.phone.plugin

import kotlin.String


enum class ModuleVarType {
    STRING,
    INT,
    BOOLEAN,
    DOUBLE,
    JSON,
    // New: a file-type configuration var, whose value is a file path or handle
    FILE
}

// Optional: strongly-typed control hints for UIs that care about them.
enum class ModuleControlType {
    SWITCH,
    CHECKBOX,
    SLIDER,
    NUMBER_PICKER,
    SELECT,
    TEXT,
    // New: file-picker style control for FILE module vars
    FILE_PICKER,

    // Special control type for configuring Launch Bar items
    LAUNCH_BAR_SETTINGS

}

// Extended with optional constraints for TMS/config UIs
// - For INT: use minInt/maxInt
// - For DOUBLE: use minDouble/maxDouble
// - For STRING: use regex and/or allowedValues
// - For FILE: use allowedFileExtensions / allowAllFileTypes / filePrivate
// - controlType: UI hint (e.g. "switch", "slider", "select", "text", "file-picker")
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
    val validationMessage: String? = null,
    val group: String? = null,
    // --- FILE-specific hints ---
    /**
     * List of allowed file extensions (e.g. ["png", "jpg"]).
     * Applies when [type] == FILE and [allowAllFileTypes] is false.
     * If null, TMS can treat it as "no extra restriction" beyond global policy.
     */
    val allowedFileExtensions: List<String>? = null,
    /**
     * If true, TMS may allow any file type for this FILE var (subject to system policy).
     * If false or null, TMS should restrict selection to [allowedFileExtensions] if provided.
     */
    val allowAllFileTypes: Boolean? = null,
    /**
     * If true, the file is considered private to the module/terminal and should not
     * be exposed in public listings or shared with other modules. If false or null,
     * TMS may treat the file as public/tenant-visible.
     */
    val filePrivate: Boolean? = null
)

interface ModuleManifestInterface {
    val moduleId: String

    //--- All of these define what the module can do.
    val launchIcon: String
        get() = "icons/apps.png"
    val launchName: String
        get() = moduleId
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
    val registeredEntryPoints: Set<ModuleEntryPoints>
}