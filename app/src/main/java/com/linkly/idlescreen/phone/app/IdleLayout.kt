package com.linkly.idlescreen.phone.app

import android.annotation.SuppressLint
import android.util.Log
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Typography as MaterialTypography
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import kotlinx.serialization.Serializable

// Helper to parse Material-style "Nsp" strings into Int or Double.
fun parseSpToInt(value: String?, default: Int): Int =
    value?.trim()?.removeSuffix("sp")?.toIntOrNull() ?: default

fun parseSpToDouble(value: String?, default: Double): Double =
    value?.trim()?.removeSuffix("sp")?.toDoubleOrNull() ?: default.toDouble()

@SuppressLint("UnsafeOptInUsageError")
@Serializable enum class Scale { FILL, FIT, CROP }
@Serializable enum class Dock { TOP, FILL_REMAINING, BOTTOM }
@Serializable enum class IdleAlignment { START, CENTER, END }
@Serializable enum class IconPosition { LEFT, RIGHT, TOP, BOTTOM }
@Serializable enum class FontWeight { Normal, Medium, SemiBold, Bold, Light, Black}
@Serializable enum class Transition { FADE, SLIDE, NONE }

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class IdleScreenLayout(
    val themeVersion: String,
    val name: String,
    val style: Style,
    val modes: Map<String, ThemeMode>? = null,
    // Use a serializable theme-typography model instead of Compose Typography
    val typography: ThemeTypography? = null,
    val branding: Branding? = null,
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class ThemeMode(
    val colors: Map<String, String>
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class ThemeTypography(
    val fontFamily: String,
    val styles: Map<String, TypographyStyle>
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class TypographyStyle(
    val fontSize: String,
    val fontWeight: String,
    val lineHeight: String,
    val letterSpacing: String
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class Branding(
    val standaloneGradient: Boolean = false,
    val standaloneLogoPath: String? = null,
    val standaloneLogoSize: LogoSize? = null,
    val integratedLogoPath: String? = null,
    val integratedLogoSize: LogoSize? = null,
    val acceptedCardBrandsPath: String? = null,
    val acceptedCardBrands: AcceptedCardBrands? = null,
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class LogoSize(
    val width: Int,
    val height: Int,
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class AcceptedCardBrands(
    val integrated: CardBrandPlacement? = null,
    val standalone: CardBrandPlacement? = null,
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class CardBrandPlacement(
    val enabled: Boolean = false,
    val position: String? = null,
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class Background(val image: String, val scale: Scale, val dimOverlay: Double)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class Style(
    val background: Background,
   // val textStyles: TextStyles,
    val statusBar: StatusBarStyle,
    val launchBar: LaunchBarStyle,
    val widgets: WidgetsStyle,
    val advertising: AdvertisingStyle,
    val widgetSectionContainer: WidgetSectionContainerStyle = WidgetSectionContainerStyle(),
    val badgeBar: BadgeBarStyle? = null,
    val badgeDot: BadgeDotStyle? = null,
    val cardLogoBar: CardLogoBarStyle? = null,
    val systemLine: SystemLineStyle? = null,
    val toast: ToastStyle? = null,
    val timeLine: TimeLineStyle,
    val dateLine: DateLineStyle,
    val buttons: ButtonsStyle? = null,
    val linkly: LinklyStyle? = null,
    // New: optional banner style (currently only heightDp) loaded from theme.style.banner
    val banner: BannerStyle? = null,
    val secondaryScreen: SecondaryScreenStyle? = null,
    // NEW: alias styles like bodyOnLight/bodyOnDark that reuse base typography with overrides
    val textStyles: Map<String, TextStyleAlias>? = null,
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class ButtonsStyle(
    val menuButton: MenuButtonStyle? = null,
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class BannerStyle(
    val heightDp: Int = 0,
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class LinklyStyle(
    val poweredBy: PoweredByStyle? = null,
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class PoweredByStyle(
    val position: String? = null,
    val imageSizeDp: Int = 20,
    val imageName: String? = null,
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class SecondaryScreenStyle(
    val background: String = "#26000000",
    val borderColor: String? = null,
    val borderWidthDp: Int = 0,
    val cornerRadiusDp: Int = 0,
    val heightDp: Int = 0,
    val widthDp: Int = 0,
    val clickable: Boolean = false,
    val exists: Boolean = false

)



@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class TextStyle(
    val fontFamily: String? = null,
    // Material-style string values from JSON, e.g. "16sp", "20sp", "0.25sp".
    val fontSize: String,
    val fontWeight: FontWeight,
    val color: String,
    val alpha: Double,
    val lineHeight: String? = null,
    val letterSpacing: String? = null,
    val underline: Boolean = false,
    val strikethrough: Boolean = false,
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class TextStyleAlias(
    val typographyRef: String,
    val color: String? = null,
    val alpha: Double? = null,
    // Optional typography overrides: Material-style string values like "14sp".
    val fontSize: String? = null,
    val fontWeight: FontWeight? = null,
    // Optional decoration overrides: if set, they replace the base style's flags.
    val underline: Boolean? = null,
    val strikethrough: Boolean? = null,
    // Optional semantic color token, resolved via modes.*.colors (e.g. "primary", "warning").
    val colorRef: String? = null,
    // Optional line height override (e.g. "20sp").
    val lineHeight: String? = null,
    // Optional letter spacing override (e.g. "0.2sp").
    val letterSpacing: String? = null,
    // Optional font family override; when provided, this replaces the base style's fontFamily.
    val fontFamily: String? = null,
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class StatusBarStyle(
    val background: String,
    val rowGapDp: Int,
    val cornerRadiusDp: Int = 0,
    val borderColor: String? = null,
    val borderWidthDp: Int = 0,
    val topCornerRadiusDp: Int? = null,
    val bottomCornerRadiusDp: Int? = null,
    val paddingDp: Int = 12,
    val afterBannerPaddingDp: Int = 0,
    val menuButtonPosition: MenuIconPosition? = MenuIconPosition.RIGHT_OF_TIME
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class MenuButtonStyle(
    val iconSizeDp: Int = 24,
    val paddingDp: Int = 6,
    val cornerRadiusDp: Int = 10,
    // Optional override for the menu button icon asset path; if null, payload icon is used.
    val icon: String? = null,
    val text: String = "Apps",
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class LaunchBarStyle(
    val background: String,
    val iconSizeDp: Int,
    val labelTextStyleRef: String,
    val cornerRadiusDp: Int = 0,
    val borderColor: String? = null,
    val borderWidthDp: Int = 0,
    val topCornerRadiusDp: Int? = null,
    val bottomCornerRadiusDp: Int? = null,
    val heightDp: Int = 0,
    val autoBuild: Boolean? = false,
    // Optional declarative launch bar items from the theme; currently parsed but not yet used.
    val items: List<LaunchBarItemConfig>? = null,
    // When true, allow the LaunchBar to wrap its content height (for FlowRow).
    // When false or null, use fixed heightDp as before.
    val wrapContentHeight: Boolean = true,
)

@Serializable
data class LaunchBarItemConfig(
    val type: String? = null,
    val icon: String? = null,
    val label: String? = null,
    val action: String? = null,
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class WidgetsStyle(
    val background: String,
    val cornerRadiusDp: Int = 16,
    val topCornerRadiusDp: Int? = null,
    val bottomCornerRadiusDp: Int? = null,
    val borderColor: String? = null,
    val borderWidthDp: Int = 0
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class AdvertisingStyle(
    val cornerRadiusDp: Int,
    val transition: Transition,
    val transitionMs: Int,
    val borderColor: String? = null,
    val borderWidthDp: Int = 0,
    val topCornerRadiusDp: Int? = null,
    val bottomCornerRadiusDp: Int? = null,
    val background: String? = null,
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class WidgetSectionContainerStyle(
    val background: String = "#26000000",
    val cornerRadiusDp: Int = 0,
    val borderColor: String? = null,
    val borderWidthDp: Int = 0,
    val topCornerRadiusDp: Int? = null,
    val bottomCornerRadiusDp: Int? = null,

    val gapDp: Int? = null,
    val paddingDp: Int? = null

)


@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class BadgeBarStyle(
    val position: String? = null,
    val borderColor: String? = null,
    val borderWidthDp: Int = 0,
    val cornerRadiusDp: Int = 0,
    val background: String? = null,
    // Optional per-badge style block loaded from theme.style.badgeBar.badge
    val badge: BadgeStyle? = null
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class BadgeStyle(
    val textStyleRef: String? = null,
    val iconSizeDp: Int = 0,
    val borderWidthDp: Int = 0,
    val borderColor: String? = null,
    val cornerRadiusDp: Int = 0,
    val background: String? = null,
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class BadgeDotStyle(
    val background: String? = null,
    val textColor: String? = null,
    val sizeDp: Int? = null,
    // Use Material-style string (e.g. "12sp") for font size to be consistent with TextStyle.
    val fontSize: String? = null,
    val fontWeight: FontWeight? = null,
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class CardLogoBarStyle(
    val iconSizeDp: Int = 24,
    val borderColor: String? = null,
    val borderWidthDp: Int = 0,
    val cornerRadiusDp: Int = 0,
    val background: String? = null,
    // Optional marquee scroll speed in milliseconds for card logos drawn in the status bar.
    // If null, defaults to 30000ms.
    val scrollSpeedMs: Int? = null,
    // Optional default position for card logos when not overridden by payload
    // (e.g. "BEFORE_BANNER", "AFTER_BANNER", "AFTER_DATE", "AFTER_BADGES", "BOTTOM_OF_SCREEN", "NONE").
    val position: String? = null,
    // Optional horizontal gap between card logos, in dp; if null, defaults to 6dp.
    val horizontalGapDp: Int? = null,
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class SystemLineStyle(
    val alignment: IdleAlignment = IdleAlignment.START,
    val textStyleRef: String? = null,
    // Optional icon for the system line; if set, overrides the default system icon asset
    val icon: String? = null,
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class ToastStyle(
    val background: String = "#EE222222",
    val cornerRadiusDp: Int = 12,
    val elevationDp: Int = 6,
    val paddingHorizontalDp: Int = 12,
    val paddingVerticalDp: Int = 10,
    val textStyleRef: String? = null,
    val iconSizeDp: Int = 20,
    val dismissIcon: String? = null,
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class TimeLineStyle(
    val alignment: IdleAlignment,
    val textStyleRef: String,
    val timeFormat: String = "HH:mm a",
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class DateLineStyle(
    val alignment: IdleAlignment,
    val textStyleRef: String,
    val dateFormat: String = "dd MMM yyyy",
    // When true, render the date above the time; when false, render it below; when null, do not draw the date at all.
    val aboveTime: Boolean? = true,
)


private fun String.toComposeColor(): Color =
    Color(android.graphics.Color.parseColor(this))

fun IdleScreenLayout.toMaterialColorScheme(mode: String = "light"): ColorScheme {
    val colors = modes?.get(mode)?.colors.orEmpty()
    return lightColorScheme(
        primary      = colors["primary"]?.toComposeColor()      ?: Color(0xFF017DB9),
        onPrimary    = colors["onPrimary"]?.toComposeColor()    ?: Color.White,
        secondary    = colors["secondary"]?.toComposeColor()    ?: Color(0xFF45BCAA),
        onSecondary  = colors["onSecondary"]?.toComposeColor()  ?: Color.White,
        background   = colors["background"]?.toComposeColor()   ?: Color(0xFFD7DDE6),
        onBackground = colors["onBackground"]?.toComposeColor() ?: Color(0xFF2E2E2E),
        surface      = colors["surface"]?.toComposeColor()      ?: Color.White,
        onSurface    = colors["onSurface"]?.toComposeColor()    ?: Color.Black,
        error        = colors["error"]?.toComposeColor()        ?: Color(0xFFB00020),
        onError      = colors["onError"]?.toComposeColor()      ?: Color.White,
    )
}

fun IdleScreenLayout.toMaterialTypography(): MaterialTypography {
    // For now, just return the default Material3 typography.
    // You can later map `typography?.styles` into a real MaterialTypography.
    return MaterialTypography()
}

// Helper: resolve a base TextStyle from either typography.styles or a chain of aliases.
private fun IdleScreenLayout.resolveBaseTextStyleFromRef(ref: String): TextStyle {
    // 1. If ref points to a typography.styles entry, map it directly.
    val typo = typography?.styles?.get(ref)
    if (typo != null) {
        val fw = when (typo.fontWeight.lowercase()) {
            "bold"   -> FontWeight.Bold
            "medium" -> FontWeight.Medium
            "semibold", "semi_bold", "semi-bold" -> FontWeight.SemiBold
            else      -> FontWeight.Normal
        }
        return TextStyle(
            fontFamily = typography.fontFamily,
            fontSize   = typo.fontSize,
            fontWeight = fw,
            // Use a neutral semantic token here; concrete color will be chosen by aliases
            // (via colorRef/color) or, if there are no aliases, by the caller.
            color      = "onBackground",
            alpha      = 1.0,
            lineHeight = typo.lineHeight,
            letterSpacing = typo.letterSpacing,
            underline  = false,
            strikethrough = false,
        )
    }

    // 2. If ref matches a named alias in style.textStyles (map of TextStyleAlias), follow its typographyRef.
    val alias = style.textStyles?.get(ref)
    if (alias != null) {
        // Recursively resolve the typographyRef to a base TextStyle, then apply overrides.
        val base = resolveBaseTextStyleFromRef(alias.typographyRef)

        val paletteColor = alias.colorRef?.let { key ->
            modes?.get("light")?.colors?.get(key)
                ?: modes?.values?.firstOrNull()?.colors?.get(key)
        }
        val resolvedColorToken = paletteColor ?: alias.color ?: base.color

        // Support relative fontSize overrides like "+2", "-4", or absolute values like "14sp".
        fun resolveFontSizeSp(baseSize: String, override: String?): String {
            fun parseSp(value: String?): Float? {
                if (value.isNullOrBlank()) return null
                val s = value.trim().lowercase()
                val numeric = s.removeSuffix("sp")
                return numeric.toFloatOrNull()
            }

            val baseSp = parseSp(baseSize) ?: return baseSize
            if (override.isNullOrBlank()) return "${baseSp}sp"

            val o = override.trim()
            val resolvedSp: Float? = when {
                o.startsWith("+") -> o.drop(1).toFloatOrNull()?.let { baseSp + it }
                o.startsWith("-") -> o.drop(1).toFloatOrNull()?.let { baseSp - it }
                else               -> parseSp(o) // absolute, supports "14" or "14sp"
            }

            val finalSp = resolvedSp ?: baseSp
            val clamped = finalSp.coerceIn(8f, 120f)
            val out = if (clamped % 1f == 0f) clamped.toInt().toString() else clamped.toString()
            return "${out}sp"
        }

        val overrideFontSize      = resolveFontSizeSp(base.fontSize, alias.fontSize)
        val overrideWeight        = alias.fontWeight     ?: base.fontWeight
        val overrideUnderline     = alias.underline      ?: base.underline
        val overrideStrikethrough = alias.strikethrough  ?: base.strikethrough
        val overrideLetterSpacing = alias.letterSpacing  ?: base.letterSpacing
        val overrideLineHeight    = alias.lineHeight     ?: base.lineHeight
        val overrideFontFamily    = alias.fontFamily     ?: base.fontFamily
        val overrideAlpha         = alias.alpha          ?: base.alpha

        return base.copy(
            fontFamily    = overrideFontFamily,
            color         = resolvedColorToken,
            alpha         = overrideAlpha,
            fontSize      = overrideFontSize,
            fontWeight    = overrideWeight,
            underline     = overrideUnderline,
            strikethrough = overrideStrikethrough,
            letterSpacing = overrideLetterSpacing,
            lineHeight    = overrideLineHeight,
        )
    }

    // 3. Fallback: return a reasonable default body-like style.
    return getDefaultTextStyle()
}

// Public resolver used by the rest of the app.
fun IdleScreenLayout.resolveTextStyle(ref: String?): TextStyle? {
    if (ref == null) return null

    val visited = mutableSetOf<String>()

    fun resolveFromRef(key: String): TextStyle? {
        if (!visited.add(key)) {
            // Cycle detected, bail out to a safe default.
            return getDefaultTextStyle()
        }

        // Try full chain-aware resolution (aliases + typography).
        val alias = style.textStyles?.get(key)
        if (alias != null) {
            val base = resolveBaseTextStyleFromRef(alias.typographyRef)

            val paletteColor = alias.colorRef?.let { keyColor ->
                modes?.get("light")?.colors?.get(keyColor)
                    ?: modes?.values?.firstOrNull()?.colors?.get(keyColor)
            }
            val resolvedColorToken = paletteColor ?: alias.color ?: base.color

            fun resolveFontSize(baseSize: String, override: String?): String {
                fun parseSp(value: String?): Float? {
                    if (value.isNullOrBlank()) return null
                    val s = value.trim().lowercase()
                    val numeric = s.removeSuffix("sp")
                    return numeric.toFloatOrNull()
                }

                val baseSp = parseSp(baseSize) ?: return baseSize
                if (override.isNullOrBlank()) return "${baseSp}sp"

                val o = override.trim()
                val resolvedSp: Float? = when {
                    o.startsWith("+") -> o.drop(1).toFloatOrNull()?.let { baseSp + it }
                    o.startsWith("-") -> o.drop(1).toFloatOrNull()?.let { baseSp - it }
                    else               -> parseSp(o)
                }

                val finalSp = (resolvedSp ?: baseSp).coerceIn(4f, 160f)
                val out = if (finalSp % 1f == 0f) finalSp.toInt().toString() else finalSp.toString()
                return "${out}sp"
            }

            val mergedFontSize      = resolveFontSize(base.fontSize, alias.fontSize)
            val mergedWeight        = alias.fontWeight     ?: base.fontWeight
            val mergedUnderline     = alias.underline      ?: base.underline
            val mergedStrikethrough = alias.strikethrough  ?: base.strikethrough
            val mergedLetterSpacing = alias.letterSpacing  ?: base.letterSpacing
            val mergedLineHeight    = alias.lineHeight     ?: base.lineHeight
            val mergedFontFamily    = alias.fontFamily     ?: base.fontFamily
            val mergedAlpha         = alias.alpha          ?: base.alpha

            return base.copy(
                fontFamily    = mergedFontFamily,
                color         = resolvedColorToken,
                alpha         = mergedAlpha,
                fontSize      = mergedFontSize,
                fontWeight    = mergedWeight,
                underline     = mergedUnderline,
                strikethrough = mergedStrikethrough,
                letterSpacing = mergedLetterSpacing,
                lineHeight    = mergedLineHeight,
            )
        }

        // Not a textStyles alias; treat key as a typography.styles entry.
        return resolveBaseTypographyStyle(key)
    }

    return resolveFromRef(ref)
}

// Helper that maps a typography.styles entry into a core TextStyle.
fun IdleScreenLayout.resolveBaseTypographyStyle(ref: String): TextStyle? {
    val themeTypo = this.typography ?: return null
    val typo = themeTypo.styles[ref] ?: return null

    val family = themeTypo.fontFamily

    val fw = when (typo.fontWeight.lowercase()) {
        "bold"      -> FontWeight.Bold
        "medium"    -> FontWeight.Medium
        "semibold",
        "semi_bold",
        "semi-bold" -> FontWeight.SemiBold
        else         -> FontWeight.Normal
    }

    return TextStyle(
        fontFamily    = family,
        // Use a neutral semantic token; aliases or callers can override this.
        color         = "onBackground",
        alpha         = 1.0,
        fontSize      = typo.fontSize,
        fontWeight    = fw,
        underline     = false,
        strikethrough = false,
        letterSpacing = typo.letterSpacing,
        lineHeight    = typo.lineHeight,
    )
}

// If we cant find a TextStyle, we return on e that resembles bodyMedium
fun getDefaultTextStyle(): TextStyle {
    return TextStyle(
        fontFamily = "System",
        fontSize   = "14sp",
        fontWeight = FontWeight.Medium,
        color      = "onBackground",
        alpha      = 1.0,
        lineHeight = "20sp",
        letterSpacing = "0.25sp",
        underline  = false,
    )
}

