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
    val quickLaunch: List<QuickLaunch> = emptyList(),
    val appLine: AppLine? = null,
    // Optional banner at the very top of the status bar.
    val topBanner: StatusBarBanner? = null,
    // Optional card logos strip inside the status bar, separate from the idle-wide card logo row.
    val cardLogos: StatusBarCardLogos? = null,
    // If false, badges from appLine will not be rendered.
    val showBadges: Boolean = true,
    // If false, the quick-launch bar will not be rendered at all.
    val showQuickLaunch: Boolean = true,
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
enum class QuickLaunchBarPosition {
    NONE,
    ON_STATUS_BAR,
    BOTTOM_OF_SCREEN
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
    // Optional click action when the badge is tapped on the status bar.
    val onClick: Action? = null
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable data class IconValue(val icon: String, val value: String)
@SuppressLint("UnsafeOptInUsageError")
@Serializable data class IconText(val icon: String, val text: String?="")
@SuppressLint("UnsafeOptInUsageError")
@Serializable data class MenuButton(val icon: String, val action: Action)
@SuppressLint("UnsafeOptInUsageError")
@Serializable data class QuickLaunch(val icon: String, val label: String, val action: Action)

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
    val onClick: Action? = null
)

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
    val showBorder: Boolean? = null
)

@Serializable
enum class WidgetSection {
    SYSTEM_BAR, // Widgets drawn in a dedicated strip above the system bar/time row
    TOP,        // Widgets between system bar and advertising
    BOTTOM      // Widgets between advertising and launch bar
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
    val appId: String? = null
)

@Serializable enum class ActionType { OPEN_APP_LAUNCHER, LAUNCH_APP }

@Serializable enum class RenderType { CARD, TEXT, KV, ROW, FLOWROW,  IMAGE, PROGRESS_BAR, METRIC_ROW, SECTION_HEADER, ICON_ROW, BADGE_LIST, TABLE }

@Serializable enum class ImageContentScale { FIT, CROP, FILL_WIDTH, FILL_HEIGHT, FILL_BOUNDS }


@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class RenderNode(
    val type: RenderType,
    val header: RenderNode? = null,
    val rows: List<RenderNode>? = null,
    val footer: RenderNode? = null,
    val style: String? = null,
    val text: String? = null,
    // Optional numeric value, used e.g. for PROGRESS_BAR
    val value: Double? = null,
    // Optional min/max for numeric types like PROGRESS_BAR; defaults used when null
    val minValue: Double? = null,
    val maxValue: Double? = null,
    // For PROGRESS_BAR: whether to show min/value/max labels under the bar (default true)
    val showRangeLabels: Boolean? = null,
    // For METRIC_ROW: optional icon + label + value
    val metricIcon: String? = null,
    val metricLabel: String? = null,
    val metricValue: String? = null,
    // For IMAGE: optional content scale and shape
    // contentScale: "FIT" (default), "CROP", "FILL_WIDTH", "FILL_HEIGHT", "FILL_BOUNDS"
    val contentScale: ImageContentScale? = null,
    // shape: "SQUARE" (default), "CIRCLE", "ROUNDED"
    val shape: String? = null,
    val cornerRadiusDp: Int? = null,
    // For IMAGE: optional layout hints. When widthMode is "ICON" or null, `size` is
    // interpreted as an icon size (SMALL/MEDIUM/LARGE). When widthMode is "BANNER" or
    // "FULL_WIDTH", the image will stretch to fill the available width and use
    // heightDp (or a sensible default) as its height.
    // widthMode: "ICON" (default), "BANNER", "FULL_WIDTH"
    val widthMode: String? = null,
    // Explicit height in dp when widthMode != ICON; ignored for pure icon usage.
    val heightDp: Int? = null,
    @SerialName("kvItems") val kvItems: List<KvItem>? = null,
    @SerialName("children") val children: List<RenderNode>? = null,
    val file: String? = null,
    val size: String? = null,
    // Optional per-node click action (primarily for IMAGE icons inside widgets)
    val onClick: Action? = null,
    // New: for ICON_ROW, an array of icons plus layout and marquee hints
    val iconRowItems: List<IconText>? = null,
    // Optional explicit icon size in dp for ICON_ROW; null/0 means auto-size like status bar logos
    val iconRowIconSizeDp: Int? = null,
    // Horizontal gap between icons in ICON_ROW (dp)
    val iconRowHorizontalGapDp: Int? = null,
    // Vertical gap above/below ICON_ROW (dp)
    val iconRowVerticalGapDp: Int? = null,
    // If true and icons overflow, use marquee-style horizontal scrolling instead of wrapping
    val iconRowScrollIfOverflow: Boolean? = null,
    // Optional duration in ms to scroll one full icon set for ICON_ROW marquee
    val iconRowScrollSpeedMs: Int? = null,
    // New: when true (and not scrolling), center the icon row within its container
    val iconRowCenter: Boolean? = null,
    // For BADGE_LIST: an optional list of badges to render inside a widget.
    val badges: List<AppLineBadge>? = null,
    // For TABLE: header labels and rows of cell strings
    val tableHeaders: List<String>? = null,
    val tableRows: List<List<String>>? = null,
    // Optional per-column weights for TABLE; if null or size mismatch, columns share equal width.
    val tableColumnWeights: List<Float>? = null,
    // Optional max number of visible body rows for TABLE. If set and the
    // number of rows exceeds this, the body becomes vertically scrollable
    // while the header stays fixed.
    val tableMaxBodyRows: Int? = null,
    // Optional flag: when true, draw cell borders around the table
    val tableShowBorders: Boolean? = null,
    // Optional text style keys (from theme.style.textStyles) for TABLE
    // header cells and body cells. If null, a default small white style
    // is used as today.
    val tableHeaderTextStyleRef: String? = null,
    val tableBodyTextStyleRef: String? = null,
 )

@SuppressLint("UnsafeOptInUsageError")
@Serializable data class KvItem(val label: String, val value: String)
