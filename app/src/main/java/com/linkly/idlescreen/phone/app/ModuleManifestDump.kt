package com.linkly.idlescreen.phone.app

import android.util.Log
import com.linkly.idlescreen.phone.plugin.ModuleEntryPoints
import com.linkly.idlescreen.phone.plugin.ModuleManifestInterface
import com.linkly.idlescreen.phone.plugin.PluginManager
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.*
import java.io.File

/** Build SystemSettings JSON for any ModuleManifestInterface. */
private fun buildSystemSettingsJsonGeneric(manifest: ModuleManifestInterface): JsonArray = buildJsonArray {
    fun addSetting(name: String, value: Any?, description: String) {
        if (value == null) return
        if (value is Boolean && !value) return
        add(
            buildJsonObject {
                put("name", name)
                put("description", description)
                when (value) {
                    is String -> {
                        put("type", "string")
                        put("controlType", "TEXT")
                        put("defaultValue", value)
                    }
                    is Number -> {
                        put("type", "string")
                        put("controlType", "TEXT")
                        put("defaultValue", value.toString())
                    }
                    is Boolean -> {
                        put("type", "boolean")
                        put("controlType", "BOOLEAN")
                        put("defaultValue", value)
                    }
                    else -> {
                        put("type", "string")
                        put("controlType", "TEXT")
                        put("defaultValue", value.toString())
                    }
                }
            }
        )
    }
    addSetting("allowWidget", manifest.allowWidget, "Whether this module can provide widgets")
    addSetting("allowBadge", manifest.allowBadge, "Whether this module can provide status bar badges")
    addSetting("allowToast", manifest.allowToast, "Whether this module can show toasts on the idle screen")
    addSetting("mustHaveMerchantPassword", manifest.mustHaveMerchantPassword, "Whether this module requires a merchant password before use")
    addSetting("onlyLaunchIfStandalone", manifest.onlyLaunchIfStandalone, "Whether this module can only be launched in standalone mode")

    if (manifest.launchableScreens.isNotEmpty()) {
        val screensJson = buildJsonArray {
            manifest.launchableScreens.forEach { s ->
                add(buildJsonObject {
                    put("id", s.id)
                    s.label?.let { put("label", it) }
                    s.icon?.let { put("icon", it) }
                    s.moduleId?.let { put("moduleId", it) }
                    s.onLaunchBar?.let { put("onLaunchBar", it) }
                    s.onLauncher?.let { put("onLauncher", it) }
                })
            }
        }
        add(
            buildJsonObject {
                put("name", "launchableScreens")
                put("description", "Launchable screens exposed by this module")
                put("type", "JSON")
                put("controlType", "JSON")
                put("elementName", "LaunchableScreen")
                put("defaultValue", screensJson)
            }
        )
    }

}

private fun JsonObjectBuilder.putStringArray(
    key: String,
    values: List<String>
) {
    put(
        key,
        buildJsonArray {
            values.forEach { v -> add(JsonPrimitive(v)) }
        }
    )
}

/**
 * Build a full manifest JsonObject for a single module manifest, including
 * core fields, SystemSettings, moduleVars, and registeredEntryPoints.
 */
private fun buildManifestJson(manifest: ModuleManifestInterface): JsonObject = buildJsonObject {
    // New high-level metadata fields
    put("moduleId", manifest.moduleId)
    put("name", manifest.name)
    put("mandatory", manifest.mandatory)
    put("category", manifest.category.name)
    put("version", manifest.version)
    put("preview", manifest.preview)
    put("description", manifest.description)

    putStringArray("tags", manifest.tags)
    putStringArray("allowedCompanies", manifest.allowedCompanies)
    putStringArray("collidesWithModules", manifest.collidesWithModules)
    putStringArray("collidesWithTags", manifest.collidesWithTags)
    putStringArray("dependsUponModules", manifest.dependsUponModules)



    // Existing core capability fields
    put("supportWidgets", manifest.supportWidgets)
    put("supportBadges", manifest.supportBadges)
    put("supportToasts", manifest.supportToasts)

    put("mustHaveMerchantPassword", manifest.mustHaveMerchantPassword)
    put("onlyLaunchIfStandalone", manifest.onlyLaunchIfStandalone)

    // SystemSettings for this module
    put("SystemSettings", buildSystemSettingsJsonGeneric(manifest))

    // Generic moduleVars: use manifest.moduleVars if not empty
    if (manifest.moduleVars.isNotEmpty()) {
        val varsArray = buildJsonArray {
            manifest.moduleVars.forEach { spec ->
                add(
                    buildJsonObject {
                        put("name", spec.name)
                        spec.group?.let { put("group", it) }
                        put("type", spec.type.name)
                        put("controlType", spec.controlType?.name ?: "UNKNOWN")
                        put("description", spec.description)
                        put("themePath", spec.themePath ?: "")

                        when (val dv = spec.defaultValue) {
                            null -> { /* omit defaultValue */ }
                            is String -> put("defaultValue", dv)
                            is Number -> put("defaultValue", dv.toString())
                            is Boolean -> put("defaultValue", dv)
                            else -> put("defaultValue", dv.toString())
                        }

                        spec.minInt?.let { put("minInt", it) }
                        spec.maxInt?.let { put("maxInt", it) }


                        if (!spec.allowedValues.isNullOrEmpty()) {
                            val allowed = buildJsonArray {
                                spec.allowedValues.forEach { v -> add(JsonPrimitive(v.toString())) }
                            }
                            put("allowedValues", allowed)
                        }
                        // elementName is used by some modules to describe the JSON element type.
                        // Only emit when it's non-blank so empty strings don't clutter output.
                        spec.elementName
                            ?.takeIf { it.isNotBlank() }
                            ?.let { put("elementName", it) }

                        // If the module provides structured JSON options, include them too
                        spec.allowedValuesJson?.let { put("allowedValuesJson", it) }
                    }
                )
            }
        }
        put("moduleVars", varsArray)
    }

    val entryPoints = buildJsonArray {
        manifest.registeredEntryPoints.forEach { ep: ModuleEntryPoints ->
            add(JsonPrimitive(ep.name))
        }
    }
    put("registeredEntryPoints", entryPoints)

    // Language strings exported by the module. Each entry includes id + per-language values.
    val languageStrings = buildJsonArray {
        manifest.languageStrings.forEach { s ->
            add(
                buildJsonObject {
                    put("id", s.id)
                    put("en", s.en)
                    s.es?.let { put("es", it) }
                    s.fr?.let { put("fr", it) }
                }
            )
        }
    }
    put("languageStrings", languageStrings)
}

/**
 * Generic helper: build manifest JSON for a module by moduleId.
 * Returns null if the module cannot be found.
 */
fun buildModuleManifestJsonById(moduleId: String): JsonObject? {
    val modules = PluginManager.getOrCreateModules()
    val wrapper = modules.firstOrNull { it.manifest.moduleId == moduleId } ?: return null
    val manifest = wrapper.manifest
    return buildManifestJson(manifest)
}

/**
 * Build JsonObjects for all modules' manifests, keyed by moduleId, using the
 * generic manifest->Json builder above.
 */
fun buildAllModuleManifestsJsonDebug(): Map<String, JsonObject> {
    val modules = PluginManager.getOrCreateModules()
    val result = mutableMapOf<String, JsonObject>()

    modules.forEach { wrapper ->
        val manifest = wrapper.manifest ?: return@forEach
        result[manifest.moduleId] = buildManifestJson(manifest)
    }

    return result
}

/**
 * Debug-only: dump all module manifests to logcat under AllModuleManifestsDebug.
 */
fun dumpAllModuleManifestsToLogDebug() {
    val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }
    val all = buildAllModuleManifestsJsonDebug()
    val dto = buildJsonObject {
        all.forEach { (id, obj) -> put(id, obj) }
    }
    Log.d("AllModuleManifestsDebug", json.encodeToString(dto))
}

/**
 * Debug-only: dump all module manifests to a file under the given directory.
 */
fun dumpAllModuleManifestsToFileDebug(outputDir: File, fileName: String = "AllModulesDebug.manifests.json") {
    val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }
    val all = buildAllModuleManifestsJsonDebug()
    if (!outputDir.exists()) {
        outputDir.mkdirs()
    }
    val dto = buildJsonObject {
        all.forEach { (id, obj) -> put(id, obj) }
    }
    val outFile = File(outputDir, fileName)
    outFile.writeText(json.encodeToString(dto))
}

/**
 * Debug-only generic helper to dump a single module's manifest.
 * Uses the generic builder so it works for any moduleId.
 */
fun dumpModuleManifestDebug(
    moduleId: String,
    toLogcat: Boolean = true,
    toFile: Boolean = false,
    outputDir: File? = null,
    fileName: String? = null
) {
    val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }

    val obj: JsonObject = buildModuleManifestJsonById(moduleId) ?: return

    if (toLogcat) {
        Log.d("ModuleManifestDebug-$moduleId", json.encodeToString(obj))
    }

    if (toFile) {
        val dir = outputDir ?: return
        if (!dir.exists()) {
            dir.mkdirs()
        }
        // Default the filename to `<moduleId>.manifest.json` if none is provided
        val effectiveName = fileName ?: "$moduleId.manifest.json"
        val outFile = File(dir, effectiveName)
        outFile.writeText(json.encodeToString(obj))
    }
}
