package com.linkly.idlescreen.phone.idle

import android.annotation.SuppressLint
import kotlinx.serialization.Serializable

@SuppressLint("UnsafeOptInUsageError")
@Serializable enum class Scale { FILL, FIT, CROP }
@Serializable enum class Dock { TOP, FILL_REMAINING, BOTTOM }
@Serializable enum class IdleAlignment { START, CENTER, END }
@Serializable enum class IconPosition { LEFT, RIGHT, TOP, BOTTOM }
@Serializable enum class FontWeight { Normal, Medium, SemiBold, Bold }
@Serializable enum class Transition { FADE, SLIDE, NONE }

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class IdleScreenLayout(
    val themeVersion: String,
    val id: String,
    val background: Background,
    val style: Style
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable data class Background(val image: String, val scale: Scale, val dimOverlay: Double)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class Style(
    val textStyles: TextStyles,
    val statusBar: StatusBarStyle,
    val launchBar: LaunchBarStyle,
    val widgets: WidgetsStyle,
    val advertising: AdvertisingStyle,
    val widgetSectionContainer: WidgetSectionContainerStyle = WidgetSectionContainerStyle()
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class TextStyles(
    val timeText: TextStyle,
    val dateText: TextStyle,
    val statusValue: TextStyle,
    val muted: TextStyle,
    val launchBarLabel: TextStyle
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class TextStyle(
    val fontFamily: String,
    val fontSizeSp: Int,
    val fontWeight: FontWeight,
    val color: String,
    val alpha: Double,
    val letterSpacingSp: Double? = null
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class SectionStyle(
    val cornerRadiusDp: Int = 0,
    val borderColor: String? = null,
    val borderWidthDp: Int = 0
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class StatusBarStyle(
    val background: String,
    val iconSizeDp: Int,
    val rowGapDp: Int,
    val timeDateLine: TimeDateLineStyle,
    val systemLine: SystemLineStyle,
    val appLine: AppLineStyle,

    val badgeLine: BadgeLineStyle? = null,
    val quickLaunchLine: QuickLaunchLineStyle? = null,

    val cornerRadiusDp: Int = 0,
    val borderColor: String? = null,
    val borderWidthDp: Int = 0,
    val topCornerRadiusDp: Int? = null,
    val bottomCornerRadiusDp: Int? = null,
    // Optional dedicated style for the menu button on the status bar
    val menuButton: MenuButtonStyle? = null,
    val paddingDp: Int = 12,
    val afterBannerPaddingDp: Int = 0,
    // New: per-button style for quick-launch items
    val quickLaunchButton: QuickLaunchButtonStyle? = null,
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class MenuButtonStyle(
    val iconSizeDp: Int = 24,
    val paddingDp: Int = 6,
    val cornerRadiusDp: Int = 10,
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class TimeDateLineStyle(
    val alignment: IdleAlignment,
    val iconPosition: IconPosition,
    val iconSpacingDp: Int,
    val timeTextStyleRef: String,
    val dateTextStyleRef: String
)
@SuppressLint("UnsafeOptInUsageError")
@Serializable data class BadgeLineStyle(
    val borderColor: String? = null,
    val borderWidthDp: Int = 0,
    val cornerRadiusDp: Int = 0,
    val background: String? = null,
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class QuickLaunchLineStyle(
    val borderColor: String? = null,
    val borderWidthDp: Int = 0,
    val cornerRadiusDp: Int = 0,
    val background: String? = null,
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable data class SystemLineStyle(val valueTextStyleRef: String)
@SuppressLint("UnsafeOptInUsageError")
@Serializable data class AppLineStyle(val valueTextStyleRef: String)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class LaunchBarStyle(
    val background: String,
    val iconSizeDp: Int,
    val labelTextStyleRef: String,
    val badgeColor: String,
    val cornerRadiusDp: Int = 0,
    val borderColor: String? = null,
    val borderWidthDp: Int = 0,
    val topCornerRadiusDp: Int? = null,
    val bottomCornerRadiusDp: Int? = null,
    val heightDp: Int = 0
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class WidgetsStyle(
    val cardBackground: String,
    val cornerRadiusDp: Int = 16,
    val topCornerRadiusDp: Int? = null,
    val bottomCornerRadiusDp: Int? = null,
    val titleTextStyleRef: String? = null,
    val valueTextStyleRef: String? = null,
    val mutedTextStyleRef: String? = null,
    // New: text style reference for SECTION_HEADER rows inside widgets
    val sectionHeaderTextStyleRef: String? = null,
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
data class QuickLaunchButtonStyle(
    val cornerRadiusDp: Int = 16,
    val paddingHorizontalDp: Int = 12,
    val paddingVerticalDp: Int = 6,
    val background: String? = null,
)
