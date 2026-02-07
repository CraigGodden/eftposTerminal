package com.linkly.idlescreen.phone.app

import android.annotation.SuppressLint
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable


@SuppressLint("UnsafeOptInUsageError")
@Serializable data class Assets(val basePath: String)
@SuppressLint("UnsafeOptInUsageError")
@Serializable data class Terminal(val id: String, val model: String)
@SuppressLint("UnsafeOptInUsageError")
@Serializable data class Launch(val defaultAppId: String)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class ModuleConfig(
    val name: String,
    /**
     * Optional per-module configuration, coming from idle_payload.json under
     * modules[i].config. This is where we keep flags like allowLaunch, allowWidget, etc.
     */
    val config: ModuleUiConfig? = null
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class ModuleUiConfig(
    val allowLaunch: Boolean = false,
    val allowWidget: Boolean = false,
    val allowBadge: Boolean = false,
    val requiresMerchantPassword: Boolean = false,
    val onlyLaunchIfStandalone: Boolean = false,
    val widgetNodeName: String = "",
    val widgetFileName: String = ""
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class StatusBarPayload(
    val systemLine: SystemLine? = null,
    /** Quick-launch strip now lives directly under statusBar instead of inside AppLine */
  //  val quickLaunch: List<QuickLaunch> = emptyList(),
    val appLine: AppLine? = null,
    // Optional banner at the very top of the status bar.
    val topBanner: StatusBarBanner? = null,
    // Optional card logos strip inside the status bar, separate from the idle-wide card logo row.
    val cardLogos: StatusBarCardLogos? = null,
    // If false, badges from appLine will not be rendered.
    val showBadges: Boolean = true,
    // If false, the quick-launch bar will not be rendered at all.
   // val showQuickLaunch: Boolean = true,
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class StatusBarCardLogos(
    val items: List<IconText> = emptyList()
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
enum class CardLogoPosition {

    // drawn on the status bar
    BEFORE_BANNER,
    AFTER_BANNER,
    AFTER_DATE,
    AFTER_BADGES,
    END_OF_STATUS_BAR,

    // drawn as widgets
    TOP_OF_SCREEN,
    AFTER_STATUS_BAR,
    BOTTOM_OF_SCREEN,
    NONE
}
@SuppressLint("UnsafeOptInUsageError")
@Serializable
enum class BadgeBarPosition {
    NONE,
    ON_STATUS_BAR,
    BEFORE_STATUS_BAR,
    AFTER_STATUS_BAR,
    BOTTOM_OF_SCREEN
}
@SuppressLint("UnsafeOptInUsageError")
@Serializable
enum class MenuIconPosition {
    RIGHT_OF_TIME,
    RIGHT_OF_BANNER,
    LAUNCH_BAR_RIGHT,
    LAUNCH_BAR_LEFT,
    RIGHT_OF_CARD_LOGO
}
@SuppressLint("UnsafeOptInUsageError")
@Serializable
enum class PoweredByPosition {
    NONE,
    BOTTOM_CENTER
}

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class StatusBarBanner(
    val file: String,
    val contentScale: String = "FIT",
    val clickable: Boolean = false,
    val action: Action? = null
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class SystemLine(
    val time: TimeConfig? = null,
    val date: DateConfig? = null,
    val systemIcons: List<SystemIcon> = emptyList(),
    val menuButton: MenuButton? = null
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class TimeConfig(
    val show: Boolean = true,
    val format: String? = null,
    val icon: String? = null
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class DateConfig(
    val show: Boolean = false,
    val format: String? = null,
    val icon: String? = null
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class SystemIcon(
    val name: String,
    val icon: String,
    val text: String? = null
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class AppLine(
    val badges: List<AppLineBadge> = emptyList()
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class AppLineBadge(
    val name: String,
    val icon: String,
    val text: String,
    val badgeDotValue: Int? = null,
    val badgeBelowIcon: Boolean = false,
    // Optional click action when the badge is tapped on the status bar.
    val onClick: Action? = null,
    // Optional per-badge dot style override; if null, the theme's badgeBar.badgeDot is used.
    val badgeDotStyleOverride: BadgeDotStyle? = null,
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable data class IconValue(val icon: String, val value: String)
@SuppressLint("UnsafeOptInUsageError")
@Serializable data class IconText(val icon: String, val text: String?="")
@SuppressLint("UnsafeOptInUsageError")
@Serializable data class MenuButton(val icon: String, val action: Action)

@SuppressLint("UnsafeOptInUsageError")
@Serializable data class LaunchBarPayload(val items: List<LaunchBarItem>)
@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class LaunchBarItem(
    val id: String,
    val appId: String? = null,
    val icon: String,
    val label: String? = null,
    val badge: Int? = null,
    val onClick: Action? = null,
    val dotValue: Int? = null,
    val badgeDotStyleOverride: BadgeDotStyle? = null,
)
@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class LauncherItem(
    val label: String,
    val icon: String,
    val id: String,
    val category: String,
    val moduleId: String
)
@SuppressLint("UnsafeOptInUsageError")
@Serializable data class LauncherPayload(val items: List<LauncherItem>)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class WidgetPayload(
    val appId: String,
    val render: RenderNode,
    val onClick: Action? = null,
    // How many columns this widget should span in the grid (1 = normal, 2 = double-width, etc.)
    val spanColumns: Int = 1,
    // Explicit widget section: TOP (above ads) or BOTTOM (below ads, above LaunchBar).
    // Defaults to BOTTOM to preserve existing behavior.
    val section: WidgetSection = WidgetSection.BOTTOM,
    // Whether this widget should be pinned to the top of its section.
    val pinToTop: Boolean = false,
    // Whether this widget should be pinned to the bottom of its section.
    val pinToBottom: Boolean = false,
    // Optional per-widget background color (e.g. "#FF0000"); if null, the theme's widget card background is used.
    val backgroundColor: String? = null,
    // Optional per-widget border override: true = force show, false = force hide, null = use theme default.
    val showBorder: Boolean? = null,
    // Optional auto-dismiss timeout in milliseconds; when non-null, the host may remove this
    // widget automatically after the specified delay.
    val autoDismissAfterMs: Long? = null,
)

@Serializable
enum class WidgetSection {
    SYSTEM_BAR, // Widgets drawn in a dedicated strip above the system bar/time row
    TOP,        // Widgets between system bar and advertising
    BOTTOM,     // Widgets between advertising and launch bar
    SECONDARY_SCREEN,
    NONE
}

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class AdvertisingPayload(
    val onClick: Action? = null,
    val items: List<AdItem>
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class AdItem(
    val type: AdType,
    val file: String,
    val durationMs: Long? = null,
    val mute: Boolean? = null
)

@Serializable enum class AdType { IMAGE, VIDEO }

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class Action(
    val type: ActionType,
    val appId: String? = null,
    val reason: String? = null,
    val node:RenderNode? = null,

)

@Serializable enum class ActionType { OPEN_APP_LAUNCHER, LAUNCH_APP, CALL_MODULE }

@Serializable enum class RenderType {
    CARD,
    TEXT,
    ROW,
    FLOWROW,
    IMAGE,
    PROGRESS_BAR,
    METRIC_ROW,
    ICON_ROW,
    BADGE_LIST,
    TABLE,
    DATE_TIME,
    PLUS_MINUS_ROW,
    TOGGLE_ROW,
    ICON_CHOOSER,
    SPACER,
    CAROUSEL,
    QR_CODE,
    DIVIDER,
    CARD_LOGO_SECTION,
}

@Serializable
enum class ImageContentScale { FIT, CROP, FILL_WIDTH, FILL_HEIGHT, FILL_BOUNDS }

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class RenderMetricConfig(
    // Optional icon shown on the left for METRIC_ROW
    val icon: String? = null,
    val iconSizeDp: Int? = null,
    // Label text (left side)
    val label: String? = null,
    val labelTextStyleRef: String? = null,
    // Value text (right side)
    val value: String? = null,
    val valueTextStyleRef: String? = null,
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class RenderImageConfig(
    val contentScale: ImageContentScale? = null,
    // shape: "SQUARE" (default), "CIRCLE", "ROUNDED"
    val shape: String? = null,
    val cornerRadiusDp: Int? = null,
    val widthMode: String? = null,
    val heightDp: Int? = null,

    val fullWidth: Boolean? = null,



    val file: String? = null,
    val size: String? = null

)
@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class RenderProgressBarConfig(
    // Optional numeric value, used e.g. for PROGRESS_BAR
    val value: Double? = null,
    // Optional min/max for numeric types like PROGRESS_BAR; defaults used when null
    val minValue: Double? = null,
    val maxValue: Double? = null,
    // For PROGRESS_BAR: whether to show min/value/max labels under the bar (default true)
    val showRangeLabels: Boolean? = null,
    val labelTextStyleRef: String? = null,

)



@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class RenderIconRowConfig(
    // The list of icons (with optional text) to display in the row
    val items: List<IconText>? = null,
    // Optional explicit icon size in dp; null/0 means auto-size like status bar logos
    val iconSizeDp: Int? = null,
    // Horizontal gap between icons in dp
    val horizontalGapDp: Int? = null,
    // Vertical gap above/below the row in dp
    val verticalGapDp: Int? = null,
    // If true and icons overflow, use marquee-style horizontal scrolling instead of wrapping
    val scrollIfOverflow: Boolean? = null,
    // Optional duration in ms to scroll one full icon set when marquee is enabled
    val scrollSpeedMs: Int? = null,
    // When true (and not scrolling), center the icon row within its container
    val center: Boolean? = null,
)
@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class RenderCardLogoConfig(
    val icons: List<IconText>? = null,
    val iconSizeDp: Int? = null,
)
@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class RenderDateTimeConfig(

    // Overrides to the theme Time and Date
    val showTime: Boolean? = null,
    val showDate: Boolean? = null,
    val dateAboveTime: Boolean? = null,
    val dateFormat: String? = null,
    val timeFormat: String? = null,
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class RenderTableConfig(
    // Header labels and rows of cell strings
    val headers: List<String>? = null,
    val rows: List<List<String>>? = null,
    // Optional per-column weights; if null or size mismatch, columns share equal width.
    val columnWeights: List<Float>? = null,
    // Optional max number of visible body rows before scrolling kicks in.
    val maxBodyRows: Int? = null,
    val allowScroll: Boolean? = false,
    // Optional flag: when true, draw cell borders around the table.
    val showBorders: Boolean? = null,
    // Optional text style keys for header and body cells, mapping into theme.style.textStyles.
    val headerTextStyleRef: String? = null,
    val bodyTextStyleRef: String? = null,
    // Optional flag controlling whether cell text may wrap onto multiple lines.
    // null (default) preserves existing behaviour (wrapping enabled). When false,
    // cells will be drawn with maxLines = 1 and softWrap = false.
    val cellSoftWrap: Boolean? = null,

    val columnAlignment: List<TextAlignment>? = null,
    val headerAlignment: List<TextAlignment>? = null,

    // Optional Material-style font size override for body cells (e.g. "14sp").
    val fontSize: String? = null,

    val cellBorderColor: String? = null,
    val cellBorderWidth: Int? = null,

    val alternateRowHighlight: Boolean? = null,

    val headerDividerThicknessDp: Int? = null,


)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class RenderTextConfig(
    val text: String? = null,
    // Optional text style reference name for this node (e.g. "default", "header").
    val textStyleRef: String? = null,
    // Optional text alignment for TEXT-like nodes: START, CENTER, or END. Defaults to START when null.
    val textAlignment: TextAlignment? = null,
    // Optional per-node overrides for decoration; when null, use the style’s underline/strikethrough.
    val underline: Boolean? = null,
    val strikethrough: Boolean? = null,
    // Optional per-node color override. When non-null, renderers can resolve this
    // (either as a hex color like "#RRGGBB" or a theme color token) instead of
    // using the color from the referenced text style.
    val color: String? = null,
    // Optional per-node font size override, Material-style string (e.g. "14sp"). When null,
    // use the size from the resolved text style (theme.style.textStyles).
    val fontSize: String? = null,
    // Optional auto-shrink behaviour: when true, renderers may reduce the
    // effective font size down to [minFontSize] so that the text fits on
    // a single line without wrapping.
    val autoShrink: Boolean? = null,
    // Optional minimum font size for auto-shrink, Material-style string (e.g. "10sp").
    val minFontSize: String? = null,
    // Optional maximum line count for this text node. When null, renderers use
    // their default (usually unlimited or layout-specific). When set, renderers
    // may clamp to this many lines and apply ellipsis/clip as appropriate.
    val maxLines: Int? = null,
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class RenderNode(
    val type: RenderType,
    val header: RenderNode? = null,
    val rows: List<RenderNode>? = null,
    val footer: RenderNode? = null,

    val metaData: Map<String, String>? = null,
   // val style: String? = null,
    // Simple text content for this node. When textConfig is also provided, textConfig.text takes precedence in renderers that support it.
    val text: String? = null,
    // Group all text-specific options (style, alignment, decoration) under a single config object.
    val textConfig: RenderTextConfig? = null,

    val progressBarConfig: RenderProgressBarConfig? = null,

    // METRIC_ROW config: icon + label + value
    val metric: RenderMetricConfig? = null,

    val imageConfig: RenderImageConfig? = null,

    @SerialName("kvItems") val kvItems: List<KvItem>? = null,
    @SerialName("children") val children: List<RenderNode>? = null,

    val onClick: Action? = null,
    // ICON_ROW config now grouped under a single optional object.
    val iconRow: RenderIconRowConfig? = null,
    // For BADGE_LIST: an optional list of badges to render inside a widget.
    val badges: List<AppLineBadge>? = null,
    // Optional explicit icon size in dp for BADGE_LIST widgets; when null, a theme/default size is used.
    val badgeIconSizeDp: Int? = null,
    // TABLE config now grouped under a single optional object.
    val table: RenderTableConfig? = null,
    val plusMinus: PlusMinusConfig? = null,
    val toggle: ToggleRowConfig? = null,
    val iconChooser: IconChooserConfig? = null,
    val spacer: SpacerConfig? = null,
    val carousel: CarouselConfig? = null,
    // NEW: QR code config when type == QR_CODE
    val qrCode: QrCodeConfig? = null,
    val divider: RenderDividerConfig? = null,

    val cardLogo: RenderCardLogoConfig? = null,
    val dateTime: RenderDateTimeConfig? = null,

)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class RenderDividerConfig(
    // Thickness of the divider line in dp.
    val thicknessDp: Int = 1,
    // Color as hex or theme token (e.g. "\#22000000" for subtle).
    val color: String? = null,
    // Start/end insets in dp (for indented dividers).
    val startInsetDp: Int? = null,
    val endInsetDp: Int? = null,
    // Vertical padding above and below the line.
    val paddingTopDp: Int = 4,
    val paddingBottomDp: Int = 4,
)


@SuppressLint("UnsafeOptInUsageError")
@Serializable data class KvItem(val label: String, val value: String)
@SuppressLint("UnsafeOptInUsageError")
@Serializable enum class TextAlignment { START, CENTER, END }

@Serializable
data class PlusMinusConfig(
    val icon: String? = null,
    val label: String? = null,
    val labelTextStyleRef: String? = null,
    val minusAction: Action? = null,
    val plusAction: Action? = null,
    val iconSizeDp: Int? = null,
    val minusLabel: String? = null,
    val plusLabel: String? = null,
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class ToggleRowConfig(
    val label: String,
    val labelTextStyleRef: String? = null,
    val isOn: Boolean = false,
    // When true use a Switch; when false use a Checkbox.
    val useSwitch: Boolean = true,
    val onToggleOn: Action? = null,
    val onToggleOff: Action? = null,
)

//@SuppressLint("UnsafeOptInUsageError")
//@Serializable
//data class RatingRowConfig(
//    val label: String? = null,
//    val labelTextStyleRef: String? = null,
//    val rating: Float = 0f,
//    val maxRating: Int = 5,
//    // If true, show numeric rating text like 4.2/5.
//    val showNumeric: Boolean = true,
//    // Optional icon string for the star; can be an emoji ("⭐") or an asset path.
//    val icon: String = "⭐",
//    val onClick: Action? = null,
//)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class IconChoice(
    val icon: String,             // emoji or asset path
    val id: String? = null,       // optional logical id
    val label: String? = null,    // optional label under icon
    val onClick: Action? = null,  // per-icon click action
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class IconChooserConfig(
    val items: List<IconChoice> = emptyList(),
    val iconSizeDp: Int? = null,
    val textStyleRef: String? = null,
    val gapDp: Int? = null,
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class SpacerConfig(
    // Direction of spacing: VERTICAL (heightDp tall) or HORIZONTAL (widthDp wide).
  // val orientation: String = "VERTICAL", // "VERTICAL" or "HORIZONTAL"
    val verticalPadding: Boolean = true,
    val sizeDp: Int = 8,
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class CarouselConfig(
    // Optional explicit list of slides. If null, RenderNode.children is used as slides.
    val slides: List<RenderNode>? = null,
    // Optional initial index; defaults to 0 when null.
    val initialIndex: Int? = null,
    // Optional auto-scroll interval in ms; when > 0, carousel will advance slides on a timer.
    val autoScrollMs: Long? = null,
    // When true, draw page indicators (dots) under the carousel.
    val showIndicators: Boolean? = null,
    // Optional fixed height for the carousel content in dp. When null, height is
    // determined by the tallest slide; when set, all slides are constrained to
    // this height to avoid vertical jumping.
    val heightDp: Int? = null,
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class QrCodeConfig(
    // URL or arbitrary text to encode into the QR.
    val url: String,
    // Optional square size of the QR image in dp; if null, renderer chooses a sensible default.
    val sizeDp: Int? = null,
    // Horizontal alignment for the QR within its row/box.
    // START = left, CENTER = centered, END = right.
    val horizontalAlignment: TextAlignment? = null,
    // When true, treat the QR as inline content that takes only its intrinsic
    // width and does not force a full-width row. When false (default), the QR
    // is laid out as a block that can be aligned within the available width.
    val inline: Boolean? = null,
)
