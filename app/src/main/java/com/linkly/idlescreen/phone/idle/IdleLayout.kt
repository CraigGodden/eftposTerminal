package com.linkly.idlescreen.phone.idle

import android.annotation.SuppressLint
import kotlinx.serialization.Contextual
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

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
    val layout: Layout,
    val style: Style
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable data class Background(val image: String, val scale: Scale, val dimOverlay: Double)
@SuppressLint("UnsafeOptInUsageError")
@Serializable data class Layout(val sections: Sections)
@SuppressLint("UnsafeOptInUsageError")
@Serializable data class Sections(
    val statusBar: Section.BasicSection,
    val widgetSection: Section.WidgetSection,
    val advertisingSection: Section.BasicSection,
    val launchBar: Section.BasicSection
)

@Serializable
sealed class Section {
    abstract val dock: Dock
    abstract val heightDp: Int?
    abstract val paddingDp: Int
    abstract val zIndex: Int
    abstract val above: String?

    @SuppressLint("UnsafeOptInUsageError")
    @Serializable
    data class BasicSection(
        override val dock: Dock,
        override val heightDp: Int? = null,
        override val paddingDp: Int,
        override val zIndex: Int,
        override val above: String? = null
    ) : Section()

    @SuppressLint("UnsafeOptInUsageError")
    @Serializable
    data class WidgetSection(
        override val dock: Dock,
        override val above: String,
        val maxRows: Int,
        val columnsDefault: Int,
        val columnsWide: Int,
        val tileHeightDp: Int,
        val gapDp: Int,
        override val paddingDp: Int,
        override val zIndex: Int
    ) : Section() {
        override val heightDp: Int? = null
    }
}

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
    val cornerRadiusDp: Int = 0,
    val borderColor: String? = null,
    val borderWidthDp: Int = 0,
    val topCornerRadiusDp: Int? = null,
    val bottomCornerRadiusDp: Int? = null,
    // Optional dedicated style for the menu button on the status bar
    val menuButton: MenuButtonStyle? = null,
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
    val bottomCornerRadiusDp: Int? = null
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
)
