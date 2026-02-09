package com.linkly.idlescreen.phone.app
import android.content.Context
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


fun asset(rel: String?): String? {
    val raw = rel?.trim().orEmpty()
    if (raw.isBlank()) return null

    // If the caller already gave us an absolute URI/URL, don't try to re-wrap it.
    if (
        raw.startsWith("file://") ||
        raw.startsWith("content://") ||
        raw.startsWith("android.resource://") ||
        raw.startsWith("http://") ||
        raw.startsWith("https://")
    ) {
        return raw
    }

    val rel2 = raw.removePrefix("/")

    return "file:///android_asset/idle/$rel2"
}

fun drawCardLogoAsWidget(theme: IdleScreenLayout) {
    val logoSize = theme.style.cardLogoBar?.iconSizeDp ?: 0
    val iconRowSizeDp = if (logoSize > 0) logoSize else null

    val cardLogoRender = RenderNode(
        type = RenderType.CARD_LOGO_SECTION,
        cardLogo = RenderCardLogoConfig(
            icons = PluginManager.getInUseLogos(),
            iconSizeDp = iconRowSizeDp,
        ),
    )
    var pinToBottom = false
    var pinToTop = false

    val ws = if (theme.style.cardLogoBar?.position == CardLogoPosition.BOTTOM_OF_SCREEN.name) {
        pinToBottom = true
        WidgetSection.BOTTOM
    } else
    {
        pinToTop = true;
        if (theme.style.cardLogoBar?.position == CardLogoPosition.TOP_OF_SCREEN.name)
        {
            WidgetSection.SYSTEM_BAR
        }
        else {
            WidgetSection.TOP
        }
    }


    PluginManager.updateWidget(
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
    val badgeBarPosition = BadgeBarPosition.valueOf(theme.style.badgeBar?.position?:"ON_STATUS_BAR")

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

        PluginManager.updateWidget(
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

    fun readAssetByFileNameOrPath(vararg namesOrPaths: String): String? {
        // Only try the provided names/paths; no traversal.
        for (candidate in namesOrPaths) {
            try {
                context.assets.open(candidate).bufferedReader().use { return it.readText() }
            } catch (_: IOException) {
                // try next
            }
        }
        return null
    }

    val orbitTypography = readAssetByFileNameOrPath("idle/orbitTypography.json")
        ?: readAssetByFileNameOrPath("idle/defaultTypography.json")
        ?: error("defaultTypography.json must always exist")

    val orbitThemeRaw = readAssetByFileNameOrPath("idle/orbitTheme.json")
        ?: readAssetByFileNameOrPath("idle/defaultTheme.json")
        ?: error("defaultTheme.json must always exist")


    val orbitThemePatchRaw = readAssetByFileNameOrPath(
        "idle/orbitThemePatch.json",
    )

    // add orbitTypography as a node in orbitTheme when available
    val orbitTheme = if (orbitThemeRaw.contains("\"typography\":")) {
        orbitThemeRaw.replace("\"typography\":", "\"typography\":$orbitTypography,")
    } else {
        orbitThemeRaw
    }

    val themeElem = Json.parseToJsonElement(orbitTheme)
    val patchedElem = if (!orbitThemePatchRaw.isNullOrBlank()) {
        val patchElem = try {
            Json.parseToJsonElement(orbitThemePatchRaw)
        } catch (_: Exception) {
            null
        }
        if (patchElem != null) mergeJsonPatch(themeElem, patchElem) else themeElem
    } else {
        themeElem
    }

    val finalThemeString = json.encodeToString(JsonElement.serializer(), patchedElem)
    val decodedTheme = json.decodeFromJsonElement(IdleScreenLayout.serializer(), patchedElem)

    return decodedTheme to finalThemeString
}
