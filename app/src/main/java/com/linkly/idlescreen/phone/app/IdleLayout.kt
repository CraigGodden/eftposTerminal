package com.linkly.idlescreen.phone.app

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
    val widgetSectionContainer: WidgetSectionContainerStyle = WidgetSectionContainerStyle(),
    val quickLaunchBar: QuickLaunchBarStyle? = null,
    val badgeBar: BadgeBarStyle? = null,
    val cardLogoBar: CardLogoBarStyle? = null,
    val systemLine: SystemLineStyle? = null,
    val toast: ToastStyle? = null,
    val timeDateLine: TimeDateLineStyle,
    val menuButton: MenuButtonStyle? = null,
    val linkly: LinklyStyle? = null,
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class LinklyStyle(
    val poweredByImage: String? = null,
    val poweredByImageHeightDp: Int = 20,
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class TextStyles(
    val timeText: TextStyle,
    val dateText: TextStyle,
    val statusValue: TextStyle,
    val muted: TextStyle,
    val errorText: TextStyle,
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
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class MenuButtonStyle(
    val iconSizeDp: Int = 24,
    val paddingDp: Int = 6,
    val cornerRadiusDp: Int = 10,
    // Optional override for the menu button icon asset path; if null, payload icon is used.
    val icon: String? = null,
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
data class QuickLaunchBarStyle(
    val borderColor: String? = null,
    val borderWidthDp: Int = 0,
    val cornerRadiusDp: Int = 0,
    val background: String? = null,
    // New: dedicated icon size for quick-launch icons; if 0, fall back to StatusBarStyle.iconSizeDp
    val iconSizeDp: Int = 0,
    val button: QuickLaunchButtonStyle? = null,
    // Optional text style reference for quick-launch labels
    val textStyleRef: String? = null,
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class QuickLaunchButtonStyle(
    val cornerRadiusDp: Int = 16,
    val paddingHorizontalDp: Int = 12,
    val paddingVerticalDp: Int = 6,
    val background: String? = null,
    val borderColor: String? = null,
    val borderWidthDp: Int = 0,
    val elevated: Boolean = false,
    val elevationDp: Int = 4,
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class BadgeBarStyle(
    val borderColor: String? = null,
    val borderWidthDp: Int = 0,
    val cornerRadiusDp: Int = 0,
    val background: String? = null,
    // New: dedicated icon size for badges; if 0, fall back to StatusBarStyle.iconSizeDp
    val iconSizeDp: Int = 0,
    // Optional text style reference for badge text
    val textStyleRef: String? = null,
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class CardLogoBarStyle(
    val iconSizeDp: Int = 24,
    val borderColor: String? = null,
    val borderWidthDp: Int = 0,
    val cornerRadiusDp: Int = 0,
    val background: String? = null,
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
data class TimeDateLineStyle(
    val alignment: IdleAlignment,
    val timeTextStyleRef: String,
    val dateTextStyleRef: String
)
