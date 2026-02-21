package com.linkly.idlescreen.phone.app
import android.content.Context
import androidx.compose.runtime.Composable
import com.linkly.idlescreen.phone.plugin.BaseModule
import com.linkly.idlescreen.phone.plugin.PluginManager
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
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
fun drawCardLogoAsWidget(theme: IdleScreenLayout) {
    val logoSize = theme.style.cardLogoBar?.iconSizeDp ?: 0
    val iconRowSizeDp = if (logoSize > 0) logoSize else null

    val cardLogoRender = RenderNode(
        type = RenderType.CARD_LOGO_SECTION,
        cardLogo = RenderCardLogoConfig(
            icons = BaseModule.getInUseLogos(),
            iconSizeDp = iconRowSizeDp,
        ),
    )
    var pinToBottom = false
    var pinToTop = false

    val ws = if (theme.style.cardLogoBar?.position == CardLogoPosition.BOTTOM_OF_SCREEN) {
        pinToBottom = true
        WidgetSection.BOTTOM
    } else
    {
        pinToTop = true;
        if (theme.style.cardLogoBar?.position == CardLogoPosition.TOP_OF_SCREEN)
        {
            WidgetSection.SYSTEM_BAR
        }
        else {
            WidgetSection.TOP
        }
    }


    PluginManager.appCallbacks?.updateWidget(
        appId = "_cardLogoWidget_",
        newRender = cardLogoRender,
        spanColumns = -1,
        section = ws,
        pinToBottom = pinToBottom,
        pinToTop = pinToTop,
        backgroundColor = "#00000000",
        onClick = null,
        showBorder = false
    )
}

fun drawBadgesAsWidget(theme: IdleScreenLayout, badges: List<AppLineBadge>) {

    val badgeBarPosition = theme.style.badgeBar?.position ?: return
    if (badgeBarPosition == BadgeBarPosition.NONE) return


//    val badgeBarPosition: BadgeBarPosition = when (val pos = theme.style.badgeBar?.position) {
//        null -> BadgeBarPosition.ON_STATUS_BAR
//        is BadgeBarPosition -> pos
//        else -> {
//            val raw = pos.toString().trim()
//            BadgeBarPosition.entries.firstOrNull { it.name.equals(raw, ignoreCase = true) }
//                ?: BadgeBarPosition.ON_STATUS_BAR
//        }
//    }


    if (badges.isNotEmpty()) {
        // Build a widget that renders the badges using the BADGE_LIST RenderType.
        val badgeWidgetRender = RenderNode(
            type = RenderType.BADGE_LIST,
            badges = badges
        )

        var widgetSection = WidgetSection.BOTTOM
        if (badgeBarPosition == BadgeBarPosition.BEFORE_STATUS_BAR) {
            widgetSection = WidgetSection.SYSTEM_BAR
        }
        else
            if (badgeBarPosition == BadgeBarPosition.AFTER_STATUS_BAR) {
                widgetSection = WidgetSection.TOP
            }

        PluginManager.appCallbacks?.updateWidget(
            appId = "_payapp_badges_",
            newRender = badgeWidgetRender,
            spanColumns = -1,
            section = widgetSection,
            pinToBottom = true,
            // Transparent background to let theme show through
            backgroundColor = theme.style.badgeBar?.background,//"rgba(0,0,0,0.0)",
            // No border so it feels like part of the bar
            showBorder = false,
            onClick = null
        )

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


//    fun readAssetByFileNameOrPath(vararg namesOrPaths: String): String? {
//
//        return readFileByPath(*namesOrPaths);
//
//        // Only try the provided names/paths; no traversal.
////        for (candidate in namesOrPaths) {
////            try {
////                context.assets.open(candidate).bufferedReader().use { return it.readText() }
////            } catch (_: IOException) {
////                // try next
////            }
////        }
////        return null
//    }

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
    val patchedElem = applyPatchIfPresent(modelPatched, orbitThemeMerchantPatchRaw)

    val finalThemeString = json.encodeToString(JsonElement.serializer(), patchedElem)
    val decodedTheme = json.decodeFromJsonElement(IdleScreenLayout.serializer(), patchedElem)

    return decodedTheme to finalThemeString
}
