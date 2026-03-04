package com.linkly.idlescreen.phone.app

import android.content.Context
import android.util.Log
import androidx.compose.runtime.Composable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonPrimitive
import java.io.IOException
import kotlin.collections.component1
import kotlin.collections.component2
import kotlin.collections.iterator
import kotlin.collections.set
import kotlin.collections.toMutableMap

@Composable
fun asset(rel: String?): String? {
    val context = androidx.compose.ui.platform.LocalContext.current
    val raw = rel?.trim().orEmpty()
    if (raw.isBlank()) return null

    val rel2 = raw.removePrefix("/")
    val localFile = java.io.File(context.filesDir, "idle/$rel2")

    return localFile.absolutePath
}

fun copyAssetsToFilesDir(context: Context, assetPath: String = "") {
    try {
        val assets = context.assets.list(assetPath) ?: return

        if (assets.isEmpty()) {
            // This is a file, check if it exists before copying
            val destFile = if (assetPath.isEmpty()) {
                context.filesDir
            } else {
                java.io.File(context.filesDir, assetPath)
            }

            // Only copy if the file doesn't exist
            if (!destFile.exists()) {
                destFile.parentFile?.mkdirs()

                context.assets.open(assetPath).use { inputStream ->
                    destFile.outputStream().use { outputStream ->
                        inputStream.copyTo(outputStream)
                    }
                }
            }
        } else {
            // This is a directory, create it and recurse
            if (assetPath.isNotEmpty()) {
                val destDir = java.io.File(context.filesDir, assetPath)
                destDir.mkdirs()
            }

            for (file in assets) {
                val subPath = if (assetPath.isEmpty()) file else "$assetPath/$file"
                copyAssetsToFilesDir(context, subPath)
            }
        }
    } catch (e: IOException) {
        e.printStackTrace()
    }
}

/*    Create a usable Theme for this terminal

    1. Load the base theme (orbitTheme.json or defaultTheme.json)
    2. Load the typography (orbitTypography.json or defaultTypography.json) and merge it into the theme if not already present
    3. If there is a orbitThemeModelPatch.json, apply it to the theme
    4. Read the model version from the theme (e.g. "P20")

    5. If there is a orbitThemeAcquirerPatch.json, apply it to the theme
    6. If there is a orbitThemeAcquirerModelPatch.<modelVersion>.json, apply it to the theme


    7. If there is a orbitThemeMerchantModelPatch.<modelVersion>.json, apply it to the theme
    8. If there is a orbitThemeMerchantPatch.json, apply it to the theme

    9. Iterate the end theme and adjust any resources to use Model versions if they exist
        - eg. "wallpaper": "files/wallpaper" --> replace by "files/wallpaper_<modelVersion>" if it exists




 */
fun loadThemeFromAssets(context: Context): Pair<IdleScreenLayout?, String?> {

    val json = Json { ignoreUnknownKeys = true }

    fun mergeJsonPatch(base: JsonElement, patch: JsonElement): JsonElement {
        if (patch !is JsonObject) return patch
        if (base !is JsonObject) return patch

        val merged = base.toMutableMap()
        for ((key, patchValue) in patch) {
            val baseValue = merged[key]
            merged[key] = if (baseValue != null) {
                mergeJsonPatch(baseValue, patchValue)
            } else {
                patchValue
            }
        }
        return JsonObject(merged)
    }

    fun parsePatchOrNull(raw: String?): JsonElement? {
        if (raw.isNullOrBlank()) return null
        return try {
            Json.parseToJsonElement(raw)
        } catch (_: Exception) {
            null
        }
    }

    fun applyPatchIfPresent(base: JsonElement, patchRaw: String?): JsonElement {
        val patch = parsePatchOrNull(patchRaw)
        return if (patch != null) mergeJsonPatch(base, patch) else base
    }


    fun readFileByPath(vararg paths: String): String? {
        for (path in paths) {
            try {
                val file = java.io.File(context.filesDir, path)
                if (file.exists()) {
                    return file.readText()
                }
            } catch (_: IOException) {
                // try next
            }
        }
        return null
    }

    val themePath = "idle/themes/orbit/"

    val orbitTypography = readFileByPath(themePath + "orbitTypography.json")
        ?: readFileByPath(themePath + "defaultTypography.json")
        ?: error("defaultTypography.json must always exist")


    val orbitThemeRaw = readFileByPath(themePath +"orbitTheme.json")
        ?: readFileByPath(themePath +"defaultTheme.json")
        ?: error("defaultTheme.json must always exist")


    val orbitThemeModelPatchRaw = readFileByPath(
        themePath +"orbitThemeModelPatch.json",
    )

    // (5) Acquirer patch (non-model-specific)
    val orbitThemeAcquirerPatchRaw = readFileByPath(
        themePath +"orbitThemeAcquirerPatch.json",
    )

    val orbitThemeMerchantPatchRaw = readFileByPath(
        themePath +"orbitThemeMerchantPatch.json",
    )
    // add orbitTypography as a node in orbitTheme when available
    val orbitTheme = if (orbitThemeRaw.contains("\"typography\":")) {
        orbitThemeRaw.replace("\"typography\":", "\"typography\":$orbitTypography,")
    } else {
        orbitThemeRaw
    }

    val themeElem = Json.parseToJsonElement(orbitTheme)

    // (3) Apply base model patch
    val modelPatched = applyPatchIfPresent(themeElem, orbitThemeModelPatchRaw)

    // (4) Read model version from theme (after base model patch)
    val nowTheme = json.decodeFromJsonElement(IdleScreenLayout.serializer(), modelPatched)
    val modelVersion = (nowTheme.model.model + nowTheme.model.version).trim()

    // (5) Apply acquirer patch
    val acquirerPatched = applyPatchIfPresent(modelPatched, orbitThemeAcquirerPatchRaw)

    // (6) Apply acquirer model patch for this terminal model
    val acquirerModelPatchName = "orbitThemeAcquirerModelPatch.$modelVersion.json"
    val orbitThemeAcquirerModelPatchRaw = readFileByPath(
        themePath + acquirerModelPatchName,
    )
    val acquirerModelPatched = applyPatchIfPresent(acquirerPatched, orbitThemeAcquirerModelPatchRaw)

    // (7) Merchant model patch for this terminal model
    val patchName = "orbitThemeMerchantModelPatch.$modelVersion.json"
    Log.d("IdleScreenHelpers", "patchName: $patchName")

    val orbitThemeMerchantModelPatchRaw = readFileByPath(
        themePath + patchName,
    )

    // Apply merchant Model Patch
    val mmPatch = applyPatchIfPresent(acquirerModelPatched, orbitThemeMerchantModelPatchRaw)

    // Apply the Merchant Patch
    var patchedElem = applyPatchIfPresent(mmPatch, orbitThemeMerchantPatchRaw)

    /**
     * Replace a path `/some/dir/file.ext` with `/some/dir/file_<modelVersion>.ext` if that
     * model-specific file exists on disk.
     */
    fun resolveModelSpecificPathIfExists(rawPath: String): String {
        val p = rawPath.trim()
        if (p.isBlank()) return rawPath

        // Accept both:
        //  - absolute-ish theme paths: "/idle/icons/banner.png" or "/icons/banner.png"
        //  - relative theme paths:     "icons/banner.png"
        val hasSlash = p.contains('/')
        val looksLikeFile = hasSlash && p.substringAfterLast('/').contains('.')
        if (!looksLikeFile) return rawPath

        Log.d("IdleScreenHelpers", "Checking for model-specific asset: $p")

        // Keep whether the caller used a leading slash so we can preserve style on output.
        val hadLeadingSlash = p.startsWith('/')

        // Normalize to an idle-relative path we can check on disk.
        // The app copies assets under filesDir/idle/..., so ensure we check inside that.
        val normalizedRel: String = run {
            val noLeading = p.removePrefix("/")
            when {
                noLeading.startsWith("idle/") -> noLeading
                else -> "idle/$noLeading"
            }
        }

        val lastSlash = normalizedRel.lastIndexOf('/')
        val lastDot = normalizedRel.lastIndexOf('.')
        if (lastDot <= lastSlash) return rawPath

        val dir = normalizedRel.substring(0, lastSlash + 1)          // e.g. "idle/icons/"
        val filename = normalizedRel.substring(lastSlash + 1, lastDot) // e.g. "banner"
        val ext = normalizedRel.substring(lastDot)                   // e.g. ".png"

        // Try <file>_<modelVersion>.<ext>
        val candidateRel = "$dir${filename}_${modelVersion.lowercase()}$ext"

        Log.d("IdleScreenHelpers", "candidateRel: $candidateRel")

        val candidateFile = java.io.File(context.filesDir, candidateRel)
        if (!candidateFile.exists()) return rawPath

        // Convert back to the same style as the input string.
        // If the input included "idle/" prefix, keep it; otherwise drop it.
        val candidateOut = run {
            val withoutIdlePrefix = candidateRel.removePrefix("idle/")
            val base = if (p.removePrefix("/").startsWith("idle/")) candidateRel else withoutIdlePrefix
            if (hadLeadingSlash) "/$base" else base
        }

        Log.d("IdleScreenHelpers", "Using model-specific asset: $candidateOut (was $p)")
        return candidateOut
    }
    fun rewritePaths(elem: JsonElement): JsonElement {
        return when (elem) {
            is JsonObject -> {
                val out = elem.toMutableMap()
                for ((k, v) in elem) {
                    out[k] = rewritePaths(v)
                }
                JsonObject(out)
            }

            is JsonArray -> {
                JsonArray(elem.map { child -> rewritePaths(child) })
            }

            is JsonPrimitive -> {
                if (elem.isString) {
                    val raw = elem.content
                    // Treat values like "icons/banner.png" or "/idle/icons/banner.png" as asset paths.
                    if (raw.contains('/') && raw.substringAfterLast('/').contains('.')) {
                        JsonPrimitive(resolveModelSpecificPathIfExists(raw))
                    } else {
                        elem
                    }
                } else {
                    elem
                }
            }

            JsonNull -> JsonNull
        }
    }


    /**----- Rename Files in the theme with there Model Dependant version if there is one.
     *
     * Recursively walk the theme and:
     * - look for any strings on the RHS that look like file paths.
     * - Get the file from the theme and check if the file with ModelVersion added exists.
     * - If the modelVersion of the file exists, then replace it in the theme
     *
     *  This allows the theme to have a standard file name 'wallpaper.jpg'
     *  and the models wallpaper would be on the terminal called wallpaper_p20.jpg.
     *  The P20 would use wallpaper_p20.jpg and other terminals would use wallpaper.jpg
     */
    patchedElem = rewritePaths(patchedElem)

    val finalThemeString = json.encodeToString(JsonElement.serializer(), patchedElem)
    val decodedTheme = json.decodeFromJsonElement(IdleScreenLayout.serializer(), patchedElem)

    return decodedTheme to finalThemeString
}
