package com.linkly.idlescreen.phone.app
import android.content.Context
import android.util.Log
import androidx.compose.runtime.Composable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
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
    val modelPatched = applyPatchIfPresent(themeElem, orbitThemeModelPatchRaw)


  //  val modelVersion = modelPatched.jsonObject["model"]?.jsonObject["version"]?.jsonPrimitive?.content ?: ""
    // See if there is a merchant Model Patch for this terminal
    val nowTheme = json.decodeFromJsonElement(IdleScreenLayout.serializer(), modelPatched)
    val modelVersion = nowTheme.model.model + nowTheme.model.version
    val patchName = "orbitThemeMerchantModelPatch.$modelVersion.json"
    Log.d("IdleScreenHelpers", "patchName: $patchName")

    val orbitThemeMerchantModelPatchRaw = readFileByPath(
        themePath +patchName,
    )
    // Apply merchant Model Patch
    val mmPatch = applyPatchIfPresent(modelPatched, orbitThemeMerchantModelPatchRaw)

    // Apply the Merchant Patch
    val patchedElem = applyPatchIfPresent(mmPatch, orbitThemeMerchantPatchRaw)

    val finalThemeString = json.encodeToString(JsonElement.serializer(), patchedElem)
    val decodedTheme = json.decodeFromJsonElement(IdleScreenLayout.serializer(), patchedElem)

    return decodedTheme to finalThemeString
}
