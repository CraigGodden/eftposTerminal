package com.linkly.idlescreen.phone.app

import android.annotation.SuppressLint
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Typography as MaterialTypography
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.linkly.idlescreen.phone.components.resolveThemeColor
import com.linkly.idlescreen.phone.components.toColor
import com.linkly.idlescreen.phone.components.toCompose
import kotlinx.serialization.Serializable

import androidx.compose.ui.text.TextStyle as ComposeTextStyle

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

@Serializable enum class LaunchBarPosition { NONE,TOP, BOTTOM,LEFT, RIGHT}

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class IdleScreenLayout(
    val themeVersion: String,
    val name: String,
    val model: TerminalModel = TerminalModel(),
    val style: Style,
    val colors: Map<String, String>,
    val typography: ThemeTypography? = null,
)
@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class TerminalModel(
    val manufacturer: String = "",
    val model: String = "",
    val version: String = "",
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
    val styles: Map<String, TypographyStyle> = emptyMap()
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
data class Background(val image: String, val scale: Scale, val dimOverlay: Double)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class SidePaneStyle(
    // Pane is visible only when widthInWidgets is non-null and > 0.
    // Actual width is widthInWidgets * getWidgetWidth().
    val widthInWidgets: Int = 0,
    // Height rules are handled by the host:
    // - null/0 => fillMaxHeight
    // - >0 => fixed height in dp
    val heightDp: Int = 0,
    // Optional styling
    val background: String = "transparent",
    val paddingDp: Int = 0,
    val borderColor: String = "black",
    val borderWidthDp: Int = 0,
    val cornerRadiusDp: Int = 0,
    val mustFit: Boolean = false  // if true, widgets that are too wide are rejected
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class Style(
    val background: Background,
    val statusBar: StatusBarStyle,
    val launchBar: LaunchBarStyle,
    val widgets: WidgetsStyle,
    val advertising: AdvertisingStyle,
    val widgetSectionContainer: WidgetSectionContainerStyle = WidgetSectionContainerStyle(),
    val leftPane: SidePaneStyle = SidePaneStyle(),
    val rightPane: SidePaneStyle = SidePaneStyle(),
    val badgeBar: BadgeBarStyle = BadgeBarStyle(),
    val badgeDot: BadgeDotStyle = BadgeDotStyle(),
    val cardLogoBar: CardLogoBarStyle = CardLogoBarStyle(),
    val systemLine: SystemLineStyle =SystemLineStyle(),
    val toast: ToastStyle = ToastStyle(),
    val timeLine: TimeLineStyle,
    val dateLine: DateLineStyle,
    val buttons: ButtonsStyle = ButtonsStyle(),
    val linkly: LinklyStyle = LinklyStyle(),
    val banner: BannerStyle = BannerStyle(),
    val secondaryScreen: SecondaryScreenStyle? = null,
    val payScreen: ScreenStyle = ScreenStyle(),
    val launchableScreen: ScreenStyle = ScreenStyle(),
    val textStyles: Map<String, TextStyleAlias>? = null,
    val buttonStyles: Map<String, ButtonStyle>? = null,
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class ButtonsStyle(
    val menuButton: MenuButtonStyle = MenuButtonStyle(),
    val eftposKeypad: EftposKeypadStyle = EftposKeypadStyle(),
    val payScreenCancelButton: GenericButtonStyle = GenericButtonStyle(),
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class BannerStyle(
    val heightDp: Int = 0,
    val bannerName: String = "icons/banner.png",
    val contentScale: String = "FIT",
    val clickable: Boolean = false,
    val action: Action? = null
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class LinklyStyle(
    val poweredBy: PoweredByStyle = PoweredByStyle(),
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
    val widgets: WidgetsStyle,
    val widgetSectionContainer: WidgetSectionContainerStyle = WidgetSectionContainerStyle(),
    val heightDp: Int = 0,
    val widthDp: Int = 0,
    val clickable: Boolean = false,
    val exists: Boolean = false,
    /** When true, render only the last pushed secondary screen; when false, render all in push order. */
    val showLastOnly: Boolean = true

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
    val background: String = "transparent",
    val rowGapDp: Int = 0,
    val cornerRadiusDp: Int = 0,
    val borderColor: String = "black",
    val borderWidthDp: Int = 0,
    val topCornerRadiusDp: Int = 0,
    val bottomCornerRadiusDp: Int = 0,
    val heightPaddingDp: Int = 2,
    val widthPaddingDp: Int = 10,
    val afterBannerPaddingDp: Int = 0,
    val menuButtonPosition: MenuIconPosition = MenuIconPosition.RIGHT_OF_TIME
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class GenericButtonStyle(
    val iconSizeDp: Int = 24,
    val paddingDp: Int = 6,
    val cornerRadiusDp: Int = 10,
    // Optional override for the menu button icon asset path; if null, payload icon is used.
    val icon: String? = null,
    val buttonStyleRef: String? = null,
    val text: String = "",
)


@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class MenuButtonStyle(
    val iconSizeDp: Int = 24,
    val paddingDp: Int = 6,
    val cornerRadiusDp: Int = 10,
    // Optional override for the menu button icon asset path; if null, payload icon is used.
    val icon: String? = null,
    val buttonStyleRef: String? = null,
    val text: String = "Apps",
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class EftposKeypadStyle(
    val iconSizeDp: Int? = null,
    val paddingDp: Int? = null,
    val color: String? = null,
    val cornerRadiusDp: Int? = null,
    val icon: String? = null,
    val text: String? = null,
    val buttonIcons: List<ButtonIcon>? = null,
    val buttonStyleRef: String? = null,
    val textStyleRef: String? = null
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class ButtonIcon(
    val key: String,
    val display: String,
    val buttonStyleRef: String? = null,
    val textStyleRef: String? = null
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class LaunchBarStyle(
    val background: String = "transparent",
    val iconSizeDp: Int = 24,
    val minIconSizeDp: Int = 16,
    val labelTextStyleRef: String = "",
    val textPosition: IconTextPosition = IconTextPosition.BELOW,
    val cornerRadiusDp: Int = 0,
    val borderColor: String = "black",
    val borderWidthDp: Int = 0,
    val topCornerRadiusDp: Int = 0,
    val bottomCornerRadiusDp: Int = 0,
    val heightDp: Int = 0,
    val iconGapDp: Int = 6,
    val position: LaunchBarPosition = LaunchBarPosition.BOTTOM,
    val asVerticalWidthDp: Int = 0,
    val asVerticalWidthWidget: Int = 0,  // be the size of a widget to look like a sidebar
    val centreItemsOnRow: Boolean = true,

  //  val autoBuild: Boolean? = false,
    // Optional declarative launch bar items from the theme; currently parsed but not yet used.
  //  val items: List<LaunchBarItemConfig>? = null,
//    val itemAsButton: Boolean? = false,
    val buttonStyleRef: String = "",

    // When true, allow the LaunchBar to wrap its content height (for FlowRow).
    // When false or null, use fixed heightDp as before.
    val wrapContentHeight: Boolean = true,
)


@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class WidgetsStyle(
    val background: String = "transparent",
    val cornerRadiusDp: Int = 16,
    val topCornerRadiusDp: Int = 0,
    val bottomCornerRadiusDp: Int = 0,
    val borderColor: String = "black",
    val borderWidthDp: Int = 0,
    val defaultSection: String = WidgetSection.BOTTOM.name,
    val contentPaddingDp: Int = 6,
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class AdvertisingStyle(
    val cornerRadiusDp: Int = 0,
    val transition: Transition = Transition.FADE,
    val transitionMs: Int = 10000,
    val borderColor: String = "black",
    val borderWidthDp: Int = 0,
    val topCornerRadiusDp: Int = 0,
    val bottomCornerRadiusDp: Int = 0,
    val background: String = "transparent",
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class WidgetSectionContainerStyle(
    val background: String = "rgba(0,0,0,0)",
    val cornerRadiusDp: Int = 0,
    val borderColor: String = "black",
    val borderWidthDp: Int = 0,
    val topCornerRadiusDp: Int = 0,
    val bottomCornerRadiusDp: Int = 0,

    val gapDp: Int = 0,
    val paddingDp: Int = 2

)


@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class BadgeBarStyle(
    val position: BadgeBarPosition = BadgeBarPosition.ON_STATUS_BAR,
    val borderColor: String = "black",
    val borderWidthDp: Int = 0,
    val cornerRadiusDp: Int = 0,
    val textPosition: IconTextPosition = IconTextPosition.BELOW,
    val centreBadgesOnRow: Boolean = true,
    val iconGapDp: Int = 6,
    //val heightPaddingDp: Int = 2,
    val background: String = "transparent",
    val buttonStyleRef: String = "",
    // Optional per-badge style block loaded from theme.style.badgeBar.badge
    val badge: BadgeStyle = BadgeStyle(),
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class BadgeStyle(
    val textStyleRef: String = "",
    val iconSizeDp: Int = 24,
    val borderWidthDp: Int = 0,
    val borderColor: String = "black",
    val cornerRadiusDp: Int = 0,
    val background: String = "transparent",
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class BadgeDotStyle(
    val background: String = "red",
    val textColor: String? = "white",
    val sizeDp: Int = 20,
    val fontSize: String = "14sp",
    val fontWeight: FontWeight = FontWeight.Normal,
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class CardLogoBarStyle(
    val iconSizeDp: Int = 24,
    val borderColor: String = "black",
    val borderWidthDp: Int = 0,
    val cornerRadiusDp: Int = 0,
    val background: String = "transparent",
    // Optional marquee scroll speed in milliseconds for card logos drawn in the status bar.
    // If null, defaults to 30000ms.
    @kotlinx.serialization.SerialName("scrollSpeed")
    val scrollSpeedMs: Int = 30000,
    // Optional default position for card logos when not overridden by payload
    // (e.g. "BEFORE_BANNER", "AFTER_BANNER", "AFTER_DATE", "AFTER_BADGES", "BOTTOM_OF_SCREEN", "NONE").
    val position: CardLogoPosition = CardLogoPosition.BEFORE_BANNER,
    // Optional horizontal gap between card logos, in dp; if null, defaults to 6dp.
    val horizontalGapDp: Int = 0,
    val verticalGapDp: Int = 4,
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class SystemLineStyle(
    val alignment: IdleAlignment = IdleAlignment.START,
    val textStyleRef: String = "",
    // Optional icon for the system line; if set, overrides the default system icon asset
    val icon: String = "",
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class ToastStyle(
    val background: String = "#EE222222",
    val cornerRadiusDp: Int = 12,
    val elevationDp: Int = 6,
    val paddingHorizontalDp: Int = 12,
    val paddingVerticalDp: Int = 10,
    val textStyleRef: String = "",
    val iconSizeDp: Int = 20,
    val dismissIcon: String = "❌",
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class TimeLineStyle(
    val alignment: IdleAlignment,
    val textStyleRef: String,
    val timeFormat: String = "HH:mm a",
    val show: Boolean = true,
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class DateLineStyle(
    val alignment: IdleAlignment,
    val textStyleRef: String,
    val dateFormat: String = "dd MMM yyyy",
    // When true, render the date above the time; when false, render it below; when null, do not draw the date at all.
    val aboveTime: Boolean = true,
    val show: Boolean = true,
)

// PayApp Screen Style Section....

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class ScreenLayoutStyle(
    val gapDp: Int = 0,
    val bannerSection: String = ScreenSection.HEADER.name,

    val cardReadSection: String = ScreenSection.BODY.name,
    val cardButtonsSection: String = ScreenSection.BODY.name,
    val accountSelectSection: String = ScreenSection.BODY.name,
    val pinEntrySection: String = ScreenSection.BODY.name,
    val processingSection: String = ScreenSection.BODY.name,

    val resultsResultSection: String = ScreenSection.BODY.name,
    val resultsReceiptSection: String = ScreenSection.BODY.name,
    val resultsOptionsSection: String = ScreenSection.BODY.name,


    )



@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class ScreenSidePane(
    val widthDp: Int = 0,
    val widthPercent: Float = 0f,
    /** Optional styling */
    val background: String = "transparent",
    val paddingDp: Int = 0,
    val borderColor: String = "black",
    val borderWidthDp: Int = 0,
    val cornerRadiusDp: Int = 0,
)
@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class ScreenHeaderStyle(
    val background: String = "transparent",
    val paddingDp: Int = 0,
    val borderColor: String = "black",
    val borderWidthDp: Int = 0,
    /** Backward-compatible fallback when top/bottom are not provided. */
    val cornerRadiusDp: Int = 0,
    /** Optional override for top corners. When null, falls back to cornerRadiusDp. */
    val topCornerRadiusDp: Int = 0,
    /** Optional override for bottom corners. When null, falls back to cornerRadiusDp. */
    val bottomCornerRadiusDp: Int =0,
    /** When >0, PayScreenBody enforces this as a max height for the header. 0 means no limit. */
    val maxHeightDp: Int = 0,
)
@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class ScreenFooterStyle(
    val background: String = "transparent",
    val paddingDp: Int = 0,
    val borderColor: String = "black",
    val borderWidthDp: Int = 0,
    /** Backward-compatible fallback when top/bottom are not provided. */
    val cornerRadiusDp: Int = 0,
    /** Optional override for top corners. When null, falls back to cornerRadiusDp. */
    val topCornerRadiusDp: Int = 0,
    /** Optional override for bottom corners. When null, falls back to cornerRadiusDp. */
    val bottomCornerRadiusDp: Int = 0,
    /** When >0, PayScreenBody enforces this as a max height for the footer. 0 means no limit. */
    val maxHeightDp: Int = 1,  // Provides an anchor for the bottom of the screen
    /** When true, PayScreenBody always reserves footer space (using an enforced height when provided). */
    val forceMaxHeight: Boolean = true,
    /**
     * When >0 and forceVisible=true, PayScreenBody reserves EXACTLY this height for the footer.
     * This is preferred over overloading maxHeightDp semantics.
     */
    val forceHeightDp: Int = 0,
)

enum class SalesBannerCardLogoPosition {
    NONE,
    BOTTOM,
    BELOW_AMOUNT,
    BELOW_BANNER
}
@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class PayScreenSaleBannerCardLogoStyle(
    val show: Boolean = true,
    val scroll: Boolean = true,
    val iconSizeDp: Int = 36,
    val backgroundColor: String?,
   // val top: Boolean = false,
   // val position: String? = null,
    val position: SalesBannerCardLogoPosition = SalesBannerCardLogoPosition.NONE,
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class PayScreenSaleBannerBannerStyle(
    val show: Boolean = true,
    val heightDp: Int = 0,
    val name: String? = null
)


enum class SalesBannerCancelPosition {
    NONE,
    LEFT,
    RIGHT

}

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class ScreenSaleBannerStyle(
    val cardLogo: PayScreenSaleBannerCardLogoStyle? = null,
    val banner: PayScreenSaleBannerBannerStyle? = null,
    val amountTextStyleRef: String = "",
    val txnTypeTextStyleRef: String = "",
    val background: String = "transparent",
    val paddingDp: Int = 0,

    val borderColor: String = "black",
    val borderWidthDp: Int = 0,
    /** Backward-compatible fallback when top/bottom are not provided. */
    val cornerRadiusDp: Int = 0,
    /** Optional override for top corners. When null, falls back to cornerRadiusDp. */
    val topCornerRadiusDp: Int = 0,
    /** Optional override for bottom corners. When null, falls back to cornerRadiusDp. */
    val bottomCornerRadiusDp: Int = 0,

    /** Optional elevation (shadow) for the sale banner container. 0 disables shadow. */
    val elevationDp: Int = 0,

    val cancelButtonPosition: SalesBannerCancelPosition = SalesBannerCancelPosition.RIGHT,
    val singleLineAmountAndType: Boolean = false,

    val dividerWidthDp: Int = 0,
    val dividerColor: String = "black",
    val gapAtEndDp: Int = 0,
    val dividerAtBottom: Boolean = false,

    val actionTextStyleRef: String = "",
    val actionTextPaddingBeforeDp: Int = 0,
    val actionTextPaddingAfterDp: Int = 0,


)
@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class ScreenBodyStyle(
    val background: String = "transparent",
    val paddingDp: Int = 0,
    val borderColor: String = "black",
    val borderWidthDp: Int = 0,
    val cornerRadiusDp: Int = 0,
)


@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class ScreenStyleStyle(
    val background: String ="red",
    val paddingDp: Int = 0,
    val borderColor: String = "black",
    val borderWidthDp: Int = 0,
    val cornerRadiusDp: Int = 0,
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class ScreenStyle(
    val layout: ScreenLayoutStyle = ScreenLayoutStyle(),
    val header:   ScreenHeaderStyle = ScreenHeaderStyle(),
    val footer:   ScreenFooterStyle = ScreenFooterStyle(),
    val saleBanner: ScreenSaleBannerStyle = ScreenSaleBannerStyle(),
    val body: ScreenBodyStyle = ScreenBodyStyle(),
    val leftPane: ScreenSidePane = ScreenSidePane(),
    val rightPane: ScreenSidePane = ScreenSidePane(),
    val style: ScreenStyleStyle = ScreenStyleStyle(),
)





// ------- Convert our theme.json (color and typography) into Material theme --------
//- Color handles alias from our Json to Material ColorScheme keys


fun String.toComposeColor(default: Color = Color.Transparent): Color {
    val raw = this.trim()

    // Special case: transparent keyword
    if (raw.equals("transparent", ignoreCase = true)) {
        return Color.Transparent
    }

    // rgba(r,g,b,a) support
    if (raw.startsWith("rgba", ignoreCase = true)) {
        try {
            // remove 'rgba(' and ')', then split by ','
            val inner = raw.substringAfter('(').substringBefore(')')
            val parts = inner.split(',').map { it.trim() }
            if (parts.size == 4) {
                val r = parts[0].toInt().coerceIn(0, 255)
                val g = parts[1].toInt().coerceIn(0, 255)
                val b = parts[2].toInt().coerceIn(0, 255)
                val aFloat = parts[3].toFloat().coerceIn(0f, 1f)
                val a = (aFloat * 255f).toInt().coerceIn(0, 255)
                return Color(
                    red = r / 255f,
                    green = g / 255f,
                    blue = b / 255f,
                    alpha = a / 255f
                )
            }
        } catch (_: Exception) {
            // fall through to default handler
        }
    }

    // Hex colors or standard names
    return try {
        val androidColorInt = android.graphics.Color.parseColor(raw)
        Color(
            red = android.graphics.Color.red(androidColorInt) / 255f,
            green = android.graphics.Color.green(androidColorInt) / 255f,
            blue = android.graphics.Color.blue(androidColorInt) / 255f,
            alpha = android.graphics.Color.alpha(androidColorInt) / 255f
        )
    } catch (_: IllegalArgumentException) {
        default
    }
}

//--- Colours we could use if we have no Json.
private val defaultPrimaryColour = Color(0xFF017DB9)
private val defaultSecondaryColour = Color(0xFF45BCAA)
private val defaultBackgroundColour = Color(0xFFD7DDE6)
private val defaultSurfaceColour = Color(0xFFFFFFFF)
private val defaultErrorColour = Color(0xFFB00020)
private val defaultOnPrimaryColour = Color.White
private val defaultOnSecondaryColour = Color.White
private val defaultOnBackgroundColour = Color(0xFF2E2E2E)
private val defaultOnSurfaceColour = Color(0xFF2E2E2E)
private val defaultOnErrorColour = Color.White
private val defaultTertiaryColour = Color(0xFF6750A4)
private val defaultOnTertiaryColour = Color.White
private val defaultScrimColour = Color(0x66000000)

fun Map<String, String>.resolveColor(
    key: String,
    fallback: Color,
    maxHops: Int = 8
): Color {
    val start = this[key]?.trim().orEmpty()
    if (start.isBlank()) return fallback

    var current = start
    val seen = HashSet<String>()

    repeat(maxHops) {
        val next = this[current]?.trim()

        // If `current` is NOT an alias key in the map, stop resolving.
        if (next.isNullOrBlank()) {
            return try {
                current.toComposeColor(fallback)
            } catch (_: Throwable) {
                fallback
            }
        }

        // Loop detection
        if (!seen.add(current)) return fallback

        current = next
    }

    // maxHops exceeded; try parse whatever we ended on
    return try {
        current.toComposeColor(fallback)
    } catch (_: Throwable) {
        fallback
    }
}


// -- Convert our theme colors into Material Versions
fun IdleScreenLayout.toMaterialColorScheme(): ColorScheme {
    return lightColorScheme(
        primary              = colors.resolveColor("primary",              defaultPrimaryColour),
        onPrimary            = colors.resolveColor("onPrimary",            defaultOnPrimaryColour),
        secondary            = colors.resolveColor("secondary",            defaultSecondaryColour),
        onSecondary          = colors.resolveColor("onSecondary",          defaultOnSecondaryColour),
        background           = colors.resolveColor("background",           defaultBackgroundColour),
        onBackground         = colors.resolveColor("onBackground",         defaultOnBackgroundColour),
        surface              = colors.resolveColor("surface",              defaultSurfaceColour),
        onSurface            = colors.resolveColor("onSurface",            defaultOnSurfaceColour),
        error                = colors.resolveColor("error",                defaultErrorColour),
        onError              = colors.resolveColor("onError",              defaultOnErrorColour),
        primaryContainer     = colors.resolveColor("primaryContainer",     defaultPrimaryColour.copy(alpha = 0.14f)),
        onPrimaryContainer   = colors.resolveColor("onPrimaryContainer",   defaultPrimaryColour),
        secondaryContainer   = colors.resolveColor("secondaryContainer",   defaultSecondaryColour.copy(alpha = 0.14f)),
        onSecondaryContainer = colors.resolveColor("onSecondaryContainer", defaultSecondaryColour),
        tertiary             = colors.resolveColor("tertiary",             defaultTertiaryColour),
        onTertiary           = colors.resolveColor("onTertiary",           defaultOnTertiaryColour),
        scrim                = colors.resolveColor("scrim",                defaultScrimColour),
    )
}

// -- Convert our theme Material Typography into Material Versions
fun IdleScreenLayout.toMaterialTypography(): MaterialTypography {
    val defaultMaterial = MaterialTypography()
    val themeTypo = typography ?: return defaultMaterial

    fun String.toSpOrNull(): TextUnit? {
        val numeric = trim().removeSuffix("sp").toFloatOrNull() ?: return null
        return numeric.sp
    }

    fun resolveFontFamily(name: String?): androidx.compose.ui.text.font.FontFamily {
        val key = name?.trim()?.lowercase()
        return when (key) {
            "linkly", "linklynatux" -> androidx.compose.ui.text.font.FontFamily(
                androidx.compose.ui.text.font.Font(
                    com.linkly.idlescreen.phone.R.font.linklynatux_regular,
                    weight = androidx.compose.ui.text.font.FontWeight.Normal
                ),
                androidx.compose.ui.text.font.Font(
                    com.linkly.idlescreen.phone.R.font.linklynatux_black,
                    weight = androidx.compose.ui.text.font.FontWeight.Black
                )
            )
            "serif" -> androidx.compose.ui.text.font.FontFamily.Serif
            "monospace", "mono" -> androidx.compose.ui.text.font.FontFamily.Monospace
            "cursive" -> androidx.compose.ui.text.font.FontFamily.Cursive
            "sans", "sansserif", "sans-serif" -> androidx.compose.ui.text.font.FontFamily.SansSerif
            else -> androidx.compose.ui.text.font.FontFamily.Default
        }
    }

    fun String.toComposeFontWeight() = when (lowercase()) {
        "bold"       -> androidx.compose.ui.text.font.FontWeight.Bold
        "medium"     -> androidx.compose.ui.text.font.FontWeight.Medium
        "semibold",
        "semi_bold",
        "semi-bold"  -> androidx.compose.ui.text.font.FontWeight.SemiBold
        "light"      -> androidx.compose.ui.text.font.FontWeight.Light
        "black"      -> androidx.compose.ui.text.font.FontWeight.Black
        else         -> androidx.compose.ui.text.font.FontWeight.Normal
    }

    fun mapStyle(key: String): androidx.compose.ui.text.TextStyle? {
        val s = themeTypo.styles[key] ?: return null
        return androidx.compose.ui.text.TextStyle(
            fontFamily    = resolveFontFamily(themeTypo.fontFamily),
            fontSize      = s.fontSize.toSpOrNull() ?: defaultMaterial.bodyMedium.fontSize,
            lineHeight    = s.lineHeight.toSpOrNull() ?: defaultMaterial.bodyMedium.lineHeight,
            letterSpacing = s.letterSpacing.toSpOrNull() ?: defaultMaterial.bodyMedium.letterSpacing,
            fontWeight    = s.fontWeight.toComposeFontWeight()
        )
    }

    return MaterialTypography(
        // Display
        displayLarge      = mapStyle("displayLarge")      ?: defaultMaterial.displayLarge,
        displayMedium     = mapStyle("displayMedium")     ?: defaultMaterial.displayMedium,
        displaySmall      = mapStyle("displaySmall")      ?: defaultMaterial.displaySmall,
        // Headline
        headlineLarge     = mapStyle("headlineLarge")     ?: defaultMaterial.headlineLarge,
        headlineMedium    = mapStyle("headlineMedium")    ?: defaultMaterial.headlineMedium,
        headlineSmall     = mapStyle("headlineSmall")     ?: defaultMaterial.headlineSmall,
        // Title
        titleLarge        = mapStyle("titleLarge")        ?: defaultMaterial.titleLarge,
        titleMedium       = mapStyle("titleMedium")       ?: defaultMaterial.titleMedium,
        titleSmall        = mapStyle("titleSmall")        ?: defaultMaterial.titleSmall,
        // Body
        bodyLarge         = mapStyle("bodyLarge")         ?: defaultMaterial.bodyLarge,
        bodyMedium        = mapStyle("bodyMedium")        ?: defaultMaterial.bodyMedium,
        bodySmall         = mapStyle("bodySmall")         ?: defaultMaterial.bodySmall,
        // Label
        labelLarge        = mapStyle("labelLarge")        ?: defaultMaterial.labelLarge,
        labelMedium       = mapStyle("labelMedium")       ?: defaultMaterial.labelMedium,
        labelSmall        = mapStyle("labelSmall")        ?: defaultMaterial.labelSmall,
    )
}


private fun resolveSpWithDelta(
    baseValue: String?,
    override: String?,
    min: Float,
    max: Float
): String? {
    fun parseSp(value: String?): Float? {
        if (value.isNullOrBlank()) return null
        val s = value.trim().lowercase()
        val numeric = s.removeSuffix("sp")
        return numeric.toFloatOrNull()
    }

    val baseSp = parseSp(baseValue) ?: return baseValue
    if (override.isNullOrBlank()) return "${baseSp}sp"

    val o = override.trim()
    val resolvedSp: Float? = when {
        o.startsWith("+") -> o.drop(1).toFloatOrNull()?.let { baseSp + it }
        o.startsWith("-") -> o.drop(1).toFloatOrNull()?.let { baseSp - it }
        else              -> parseSp(o) // e.g. "10sp"
    }

    val finalSp = (resolvedSp ?: baseSp).coerceIn(min, max)
    val out = if (finalSp % 1f == 0f) finalSp.toInt().toString() else finalSp.toString()
    return "${out}sp"
}

// Helper: resolve a base TextStyle from either typography.styles or a chain of aliases.
fun IdleScreenLayout.resolveBaseTextStyleFromRef(ref: String): TextStyle {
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

//        val paletteColor = alias.colorRef?.let { key ->
//            modes?.get("light")?.colors?.get(key)
//                ?: modes?.values?.firstOrNull()?.colors?.get(key)
//        }
        val paletteColor = alias.colorRef?.let { key ->
            colors[key]
              //  ?: colors?.get(key)
        }
        val resolvedColorToken = paletteColor ?: alias.color ?: base.color
        // If this is a palette token (e.g. "statusBarText"), resolve it to an actual hex string.
        val resolvedColor: String = this.resolveThemeColor(resolvedColorToken)?.toHexArgb() ?: resolvedColorToken

        val overrideFontSize   = resolveSpWithDelta(base.fontSize, alias.fontSize, 8f, 120f)
        val overrideLineHeight = resolveSpWithDelta(base.lineHeight, alias.lineHeight, 8f, 160f)


        val overrideWeight        = alias.fontWeight     ?: base.fontWeight
        val overrideUnderline     = alias.underline      ?: base.underline
        val overrideStrikethrough = alias.strikethrough  ?: base.strikethrough
        val overrideLetterSpacing = alias.letterSpacing  ?: base.letterSpacing
        val overrideFontFamily    = alias.fontFamily     ?: base.fontFamily
        val overrideAlpha         = alias.alpha          ?: base.alpha

        return base.copy(
            fontFamily    = overrideFontFamily,
            color         = resolvedColor,
            alpha         = overrideAlpha,
            fontSize      = overrideFontSize ?: base.fontSize,
            fontWeight    = overrideWeight,
            underline     = overrideUnderline,
            strikethrough = overrideStrikethrough,
            letterSpacing = overrideLetterSpacing,
            lineHeight = overrideLineHeight ?: base.lineHeight,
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
                colors[keyColor]
                //    ?: modes?.values?.firstOrNull()?.colors?.get(keyColor)
            }
            val resolvedColorToken = paletteColor ?: alias.color ?: base.color
            val resolvedColor: String = this.resolveThemeColor(resolvedColorToken)?.toHexArgb() ?: resolvedColorToken

            val mergedFontSize   =
                resolveSpWithDelta(base.fontSize,   alias.fontSize,   4f, 160f) ?: base.fontSize
            val mergedLineHeight =
                resolveSpWithDelta(base.lineHeight, alias.lineHeight, 4f, 200f) ?: base.lineHeight

            val mergedWeight        = alias.fontWeight     ?: base.fontWeight
            val mergedUnderline     = alias.underline      ?: base.underline
            val mergedStrikethrough = alias.strikethrough  ?: base.strikethrough
            val mergedLetterSpacing = alias.letterSpacing  ?: base.letterSpacing
            val mergedFontFamily    = alias.fontFamily     ?: base.fontFamily
            val mergedAlpha         = alias.alpha          ?: base.alpha

            return base.copy(
                fontFamily    = mergedFontFamily,
                color         = resolvedColor,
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

// If we can't find a TextStyle, we return one that resembles bodyMedium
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

// Helper: turn a Compose Color into "#AARRGGBB" so it can be stored in our JSON TextStyle.color
private fun Color.toHexArgb(): String {
    val argb = toArgb()
    return String.format("#%08X", argb)
}

fun IdleScreenLayout.toComposeTextStyle(
    styleName: String?,
    overrideFontSizeSp: String? = null,
    overrideColor: String? = null,
    overrideFamily: String? = null,
    defaultSp: Int = 14,
    fallback: ComposeTextStyle = ComposeTextStyle.Default,
): ComposeTextStyle {
    // 1) Lookup the style (aliases first if you have them, then base styles)
    val resolved: TextStyle = resolveTextStyle(styleName) ?: getDefaultTextStyle()

    // 2) Convert the resolved data class style -> Compose style
    return runCatching {
        val resolved: TextStyle = resolveTextStyle(styleName) ?: getDefaultTextStyle()
        resolved.toComposeTextStyle(
            theme = this,
            overrideFontSizeSp = overrideFontSizeSp,
            overrideColor = overrideColor,
            overrideFamily = overrideFamily,
            defaultFontSizeSp = defaultSp
        )
    }.getOrElse {
        fallback
    }
}

fun TextStyle.toComposeTextStyle(
    theme: IdleScreenLayout,
    overrideFontSizeSp: String? = null,
    overrideColor: String? = null,
    overrideFamily: String? = null,
    defaultFontSizeSp: Int = 14,
): ComposeTextStyle {

    /* ---------- COLOR ---------- */

    val baseColor: Color =
        (theme.resolveThemeColor(color) ?: color.toComposeColor())
            .copy(alpha = alpha.toFloat())

    val finalColor: Color =
        overrideColor
            ?.let { theme.resolveThemeColor(it) ?: it.toComposeColor() }
            ?: baseColor


    /* ---------- FONT FAMILY ---------- */

//    val fontFamily: FontFamily =
//        resolveFontFamily(
//            fontFamily = fontFamily,
//            overrideFamily = overrideFamily
//        )


    /* ---------- FONT SIZE ---------- */

    val fontSize: TextUnit =
        resolveFontSizeSp(
            baseFontSizeRef = fontSize,
            overrideFontSizeRef = overrideFontSizeSp,
            defaultSp = defaultFontSizeSp
        )


    /* ---------- LETTER SPACING ---------- */

    val letterSpacing: TextUnit =
        parseSpToDouble(letterSpacing ?: "0sp", 0.0).sp


    /* ---------- LINE HEIGHT ---------- */

    val lineHeight: TextUnit =
        lineHeight
            ?.takeIf { it.isNotBlank() }
            ?.let { parseSpToInt(it, fontSize.value.toInt()).sp }
            ?: TextUnit.Unspecified


    /* ---------- DECORATION ---------- */

    val decoration: TextDecoration =
        resolveTextDecoration(
            underline = underline,
            strikethrough = strikethrough
        )


    /* ---------- COMPOSE STYLE ---------- */

    return ComposeTextStyle(
        color = finalColor,
        fontSize = fontSize,
        fontWeight = fontWeight.toCompose(),
     //   fontFamily = fontFamily,
        letterSpacing = letterSpacing,
        lineHeight = lineHeight,
        textDecoration = decoration
    )
}

data class ColorMap(
    val name:String,
    val color: Color
)

val colorMap = mutableListOf<ColorMap>(
    ColorMap("primary", Color(0xFF6200EE),),
    ColorMap("NAB", Color(0xFF03DAC6)),
    ColorMap("onNAB", Color(0xFF03DAC6)),
    ColorMap("NabRed", Color(0xFF27DA03)),
    ColorMap("CBA", Color(0xFF03DAC6)),
    ColorMap("onCBA", Color(0xFF03DAC6)),
    ColorMap("westpac", Color(0xFF03DAC6)),
)

@Serializable
data class ButtonStyle(
    // Layout
    val paddingHorizontalDp: Int? = null,
    val paddingVerticalDp: Int? = null,
    val cornerRadiusDp: Int? = null,
    // Border
    val borderWidthDp: Int? = null,
    val borderColor: String? = null,
    // Background (solid or gradient)
    val background: String? = null,
    val backgroundGradientStart: String? = null,
    val backgroundGradientEnd: String? = null,
    // Shadow
    val elevationDp: Int? = null,
    // Optional icon size if a button renders an icon
    val iconSizeDp: Int? = null,
)

fun IdleScreenLayout.getButtonStyle(styleName: String?): ButtonStyle? {
    return styleName?.let { style.buttonStyles?.get(it) }
}

fun IdleScreenLayout.getButtonModifierFromStyle(
    styleName: String?,
    useFallbackStyle: Boolean = true,
    fallbackPadding: Dp = 8.dp,
    fallbackCornerRadius: Dp = 12.dp,
): Modifier {
    if (styleName.isNullOrBlank()) return Modifier

    val normalized = styleName.trim().lowercase()
    // Explicit opt-out keywords (lets themes set buttonStyleRef: "none")
    if (normalized == "none" || normalized == "off" || normalized == "false" || normalized == "null") {
        return Modifier
    }

    val style = style.buttonStyles?.get(styleName)

    // If the style isn't found, optionally return a built-in default button style.
    // This keeps callers simple and ensures a consistent baseline appearance.
    if (style == null) {
        return if (useFallbackStyle) {
            getDefaultButtonStyle()
        } else {
            Modifier
        }
    }

    val paddingH = style.paddingHorizontalDp?.dp ?: fallbackPadding
    val paddingV = style.paddingVerticalDp?.dp ?: fallbackPadding
    val cornerRadius = style.cornerRadiusDp?.dp ?: fallbackCornerRadius
    val borderWidth = style.borderWidthDp?.dp ?: 1.dp
    val borderColor = style.borderColor
        ?.let { raw -> resolveThemeColor(raw) ?: raw.toColor() }
        ?: Color.White.copy(alpha = 0.35f)

    val bgStart = style.backgroundGradientStart
        ?.let { raw -> resolveThemeColor(raw) ?: raw.toColor() }
    val bgEnd = style.backgroundGradientEnd
        ?.let { raw -> resolveThemeColor(raw) ?: raw.toColor() }
    val bgSolid = style.background
        ?.let { raw -> resolveThemeColor(raw) ?: raw.toColor() }

    val brush = if (bgStart != null && bgEnd != null) {
        Brush.linearGradient(colors = listOf(bgStart, bgEnd))
    } else {
        null
    }

    val elevation = style.elevationDp?.dp ?: 8.dp

    return getButtonModifier(
        paddingHorizontal = paddingH,
        paddingVertical = paddingV,
        cornerRadius = cornerRadius,
        borderWidth = borderWidth,
        borderColor = borderColor,
        backgroundBrush = brush,
        backgroundColor = if (brush == null) bgSolid else null,
        elevation = elevation,
    )
}

fun getDefaultButtonStyle(fallbackPadding: Dp = 8.dp, fallbackCornerRadius: Dp = 12.dp): Modifier{

    return getButtonModifier(
        paddingHorizontal = fallbackPadding,
        paddingVertical = fallbackPadding,
        cornerRadius = fallbackCornerRadius,
        borderWidth = 1.dp,
        borderColor = "#66FFFFFF".toColor(),
        backgroundBrush = null,
        backgroundColor = Color.Transparent,
        elevation = 0.dp,
    )
}
fun IdleScreenLayout.getHorizontalPaddingFromButtonStyle(styleName: String): Dp {
    val style = styleName.let { style.buttonStyles?.get(it) }
    return style?.paddingHorizontalDp?.dp ?: 0.dp
}
