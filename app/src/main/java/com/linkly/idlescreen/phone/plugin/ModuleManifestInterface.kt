package com.linkly.idlescreen.phone.plugin

import android.annotation.SuppressLint
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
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

// Predefined high-level categories that each module can belong to.
// This keeps categories consistent across modules and TMS.
enum class ModuleCategory {
    PAYMENTS,
    CONFIGURATION,
    REPORTING,
    INTEGRATION,
    UTILITIES,
    DIAGNOSTICS,
    DEMO,
    OTHER
}
enum class ModuleTags {
    posInterface,
    cloud,
    demo,
    other,
    testModule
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
    val themePath: String? = null,
    val defaultValue: Any? = null,
    val required: Boolean = false,
    val description: String? = null,
    val minInt: Long? = null,
    val maxInt: Long? = null,
    val minDouble: Double? = null,
    val maxDouble: Double? = null,
    val regex: String? = null,
    val allowedValues: List<String>? = null,
    val allowedValuesJson: JsonElement? = null,
    val elementName: String? = null,
    val controlType: ModuleControlType? = null,
    val placeholder: String? = null,
    val validationMessage: String? = null,
    val group: String? = null,
    val rootDir: String? = null,
    val deviceLevel: Boolean = false,
    val delegationEnd: String = "",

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

enum class StyleSection {
    background, textStyles,statusBar,timeLine,dateLine,systemLine,banner,
    badgeBar,toast,cardLogoBar,launchBar,
    widgetSectionContainer,widgets,advertising,linkly

}

// Details on the Launchable Screen
@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class LaunchableScreen(
    val id: String = "",
    val onLaunchBar: Boolean? = null,
    val onLauncher: Boolean? = null,
    val moduleId: String? = null,
    val label: String?= null ,
    val icon: String? = null
)


interface ModuleManifestInterface {
    val moduleId: String

    val mandatory: Boolean
        get() = false

    val enabled: Boolean
        get() = false

    val launchableScreens: List<LaunchableScreen>
        get() = emptyList<LaunchableScreen>()

    fun findIconForScreen(screenName: String?): String? {
        return launchableScreens.find { it.id == screenName }?.icon
    }
    fun findScreenByName(screenName: String?): LaunchableScreen? {
        return launchableScreens.find { it.id == screenName }
    }

    // Human-readable name for the module. Defaults to moduleId to keep
    // existing manifests working without change.
    val name: String
        get() = moduleId

    // High-level category for this module; default OTHER so existing manifests don’t break.
    val category: ModuleCategory
        get() = ModuleCategory.OTHER

    // --- Version of this module manifest/config.
    // Semantic-ish version as a string; default 1.00 for legacy modules.
    val version: String
        get() = "1.00"

    // --- Arbitrary tags that can be used for search/filtering/grouping in tools.
    val tags: List<String>
        get() = emptyList()

    // --- Optional preview string (name of image file or URL) to demo this module
    val preview: String
        get() = ""

    // --- Optional longer description of the module for UIs/docs.
    val description: String
        get() = ""

    // New Manifest Vars for TMS
    val allowedCompanies: List<String>
        get() = emptyList()
    val collidesWithModules: List<String>
        get() = emptyList()
    val collidesWithTags: List<String>
        get() = emptyList()

    // Allows the Front App to enable this module via MPOS2 request
    val allowFrontAppToEnable: Boolean
        get() = false

    // Tell TMS which modules will need to be added to the terminal if this is there.
    val dependsUponModules: List<String>
        get() = emptyList()

    fun moduleStyleThemePath(moduleId: String = this.moduleId): String =
        "style.modules.$moduleId"

    fun styleSection(section: String): String =
        "style.$section"
    fun styleSection(section: StyleSection): String =
        "style.$section.name"


    val allowBadge: Boolean
        get() = false
    val allowToast: Boolean
        get() = false
    val allowWidget: Boolean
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


    val languageStrings: List<Languages.LanguageStrings>
        get() = emptyList()


    fun moduleString(id: String, en: String, es: String? = null, fr: String? = null): Languages.LanguageStrings {
        return Languages.LanguageStrings("${moduleId}.$id", en, es, fr)
    }

    fun sharedString(id: String, en: String, es: String? = null, fr: String? = null): Languages.LanguageStrings {
        return Languages.LanguageStrings("@$id", en, es, fr)

    }


}