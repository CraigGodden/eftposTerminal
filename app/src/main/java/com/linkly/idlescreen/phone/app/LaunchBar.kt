package com.linkly.idlescreen.phone.app

import android.annotation.SuppressLint
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.linkly.idlescreen.phone.components.toColor
import com.linkly.idlescreen.phone.components.resolveThemeColor
import kotlin.math.floor


@SuppressLint("UnusedBoxWithConstraintsScope", "ConfigurationScreenWidthHeight", "RememberReturnType")
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LaunchBar(
    theme: IdleScreenLayout,
    launchBar: LaunchBarPayload,
    dispatch: (Action?) -> Unit
) {
    val lb = theme.style.launchBar

    val bg = theme.resolveThemeColor(lb.background) ?: lb.background.toColor()

    val iconSize = lb.iconSizeDp.dp
    val minIconSize = lb.minIconSizeDp?.dp ?: iconSize

    // When using a FlowRow that can wrap, we may want the bar to grow with content
    // instead of enforcing a fixed height.
    val wrapHeight = lb.wrapContentHeight == true

    val rawHeightDp: Int = if (!wrapHeight && lb.heightDp > 0) lb.heightDp else lb.iconSizeDp * 3
    val height = rawHeightDp.dp

    val padding: Dp = 6.dp

    val topRadius = (lb.topCornerRadiusDp ?: lb.cornerRadiusDp).dp
    val bottomRadius = (lb.bottomCornerRadiusDp ?: lb.cornerRadiusDp).dp
    val shape = RoundedCornerShape(
        topStart = topRadius,
        topEnd = topRadius,
        bottomStart = bottomRadius,
        bottomEnd = bottomRadius
    )

    val borderColor = lb.borderColor?.let { raw -> theme.resolveThemeColor(raw) ?: raw.toColor() }
    val borderWidth = lb.borderWidthDp.dp

    val showPoweredBy = theme.style.linkly?.poweredBy?.imageName != null

    // Optionally inject an "Apps" menu item into the launch bar when the menu button
    // is configured to live on the launch bar itself.
    val effectiveLaunchBar: LaunchBarPayload =
        if (theme.style.launchBar.autoBuild == false &&
            (theme.style.statusBar.menuButtonPosition == MenuIconPosition.LAUNCH_BAR_LEFT ||
            theme.style.statusBar.menuButtonPosition == MenuIconPosition.LAUNCH_BAR_RIGHT)
        ) {
            val menuButtonStyle = theme.style.buttons?.menuButton
            val appsIcon = menuButtonStyle?.icon ?: "icons/apps.png"
            val appsLabel = menuButtonStyle?.text ?: "Apps"

            val appsItem = LaunchBarItem(
                id = "apps",
                appId = null,
                icon = appsIcon,
                label = appsLabel,
                badge = null,
                onClick = Action(type = ActionType.OPEN_APP_LAUNCHER)
            )

            val newItems = if (theme.style.statusBar.menuButtonPosition == MenuIconPosition.LAUNCH_BAR_LEFT) {
                listOf(appsItem) + launchBar.items
            } else {
                launchBar.items + listOf(appsItem)
            }

            launchBar.copy(items = newItems)
        } else {
            launchBar
        }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .let { base -> if (wrapHeight) base.wrapContentHeight() else base.height(height) }
            .clip(shape)
            .let { base ->
                if (borderColor != null && borderWidth > 0.dp) base.border(borderWidth, borderColor, shape) else base
            }
            .background(bg)
            .padding(horizontal = padding, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
        ) {
            val density = LocalDensity.current
            val availableWidth = this.maxWidth
            val numIcons = effectiveLaunchBar.items.size
            val spacing = 2.dp
            val labelTextStyle = theme.resolveTextStyle(lb.labelTextStyleRef) ?: getDefaultTextStyle()

            data class LaunchBarLayoutDecision(
                val iconSize: Dp,
                val singleLine: Boolean
            )

            // Rule set:
            // 1) Try default icon size on one line.
            // 2) If it does not fit, shrink in steps down to minIconSize.
            // 3) If it still does not fit, use default size and allow wrapping.
            val layoutDecision = remember(availableWidth, numIcons, iconSize, minIconSize) {
                with(density) {
                    if (numIcons == 0) {
                        return@remember LaunchBarLayoutDecision(iconSize = iconSize, singleLine = true)
                    }

                    val maxWpx = availableWidth.toPx()
                    val spacingPx = spacing.toPx()
                    val totalSpacingPx = (numIcons - 1) * spacingPx

                    // Outer padding applied on each launch item (Column padding).
                    val itemHorizontalPaddingPx = (8.dp * 2).toPx()
                    // Additional icon container padding when itemAsButton is enabled.
                    val iconButtonPaddingPx = if (lb.itemAsButton == true) (9.dp * 2).toPx() else 0f
                    val defaultIconPx = iconSize.toPx()
                    val minIconPx = minIconSize.toPx()
                    val shrinkStepPx = 1.dp.toPx()
                    val safetyPx = 1.dp.toPx()

                    fun itemWidthPx(iconPx: Float): Float {
                        return iconPx + iconButtonPaddingPx + itemHorizontalPaddingPx
                    }

                    fun fitsOnOneLine(iconPx: Float): Boolean {
                        val totalItemsWidthPx = numIcons * itemWidthPx(iconPx)
                        val totalWidthPx = totalItemsWidthPx + totalSpacingPx
                        return totalWidthPx <= (maxWpx - safetyPx)
                    }

                    if (fitsOnOneLine(defaultIconPx)) {
                        return@remember LaunchBarLayoutDecision(iconSize = iconSize, singleLine = true)
                    }

                    var candidatePx = defaultIconPx - shrinkStepPx
                    while (candidatePx >= minIconPx) {
                        val snappedCandidatePx = floor(candidatePx).coerceAtLeast(minIconPx)
                        if (fitsOnOneLine(snappedCandidatePx)) {
                            return@remember LaunchBarLayoutDecision(
                                iconSize = (snappedCandidatePx / this.density).dp,
                                singleLine = true
                            )
                        }
                        candidatePx -= shrinkStepPx
                    }

                    LaunchBarLayoutDecision(iconSize = iconSize, singleLine = false)
                }
            }

            Log.d("LaunchBar", "Layout IconSize: ${layoutDecision.iconSize}")
            val renderItem: @Composable (LaunchBarItem) -> Unit = { item ->
                Box(
                    modifier = Modifier.wrapContentWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { dispatch(item.onClick) }
                            .padding(horizontal = 6.dp, vertical = 3.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        val iconModifier: Modifier =
                            if (lb.itemAsButton == true)
                                getButtonModifier(padding = 9.dp, cornerRadius = 15.dp)
                            else
                                Modifier

                        IconWithText(
                            iconPath = item.icon,
                            text = item.label,
                            iconSize = layoutDecision.iconSize,
                            textStyle = labelTextStyle,
                            textBelowIcon = true,
                            badgeDotCount = item.badge,
                            dotStyle = item.badgeDotStyleOverride,
                            theme = theme,
                            modifier = iconModifier
                        )
                    }
                }
            }

            if (layoutDecision.singleLine) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight(),
                    horizontalArrangement = Arrangement.spacedBy(spacing, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.Top
                ) {
                    effectiveLaunchBar.items.forEach { item ->
                        renderItem(item)
                    }
                }
            } else {
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight(),
                    horizontalArrangement = Arrangement.spacedBy(spacing, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    effectiveLaunchBar.items.forEach { item ->
                        renderItem(item)
                    }
                }
            }
        }


        if (showPoweredBy) {
            PoweredByLogo(theme = theme)
        }
    }
}



//@OptIn(ExperimentalLayoutApi::class)
//@Composable
//fun LaunchBar(
//    theme: IdleScreenLayout,
//    launchBar: LaunchBarPayload,
//    dispatch: (Action?) -> Unit
//) {
//    val lb = theme.style.launchBar
//
//    // Resolve background via the theme’s palette first, then fall back to treating
//    // the string as a literal color. This allows launchBarBackground to be a key
//    // in modes.*.colors while preserving older literal-based themes.
//    val bg = theme.resolveThemeColor(lb.background) ?: lb.background.toColor()
//
//    val iconSize = lb.iconSizeDp.dp
//
//    val minIconSize = lb.minIconSizeDp ?: iconSize
//
//
//    // When using a FlowRow that can wrap, we may want the bar to grow with content
//    // instead of enforcing a fixed height. If wrapContentHeight is true, let the
//    // Column wrap; otherwise, use the configured fixed height.
//    val wrapHeight = lb.wrapContentHeight == true
//
//    // Height comes from style.launchBar.heightDp; if it's not set or not positive,
//    // fall back to 3x the icon size for the fixed-height case.
//    val rawHeightDp: Int = if (!wrapHeight && lb.heightDp > 0) lb.heightDp else lb.iconSizeDp * 3
//    val height = rawHeightDp.dp
//
//    val padding = 12.dp
//
//    val topRadius = (lb.topCornerRadiusDp ?: lb.cornerRadiusDp).dp
//    val bottomRadius = (lb.bottomCornerRadiusDp ?: lb.cornerRadiusDp).dp
//    val shape = RoundedCornerShape(
//        topStart = topRadius,
//        topEnd = topRadius,
//        bottomStart = bottomRadius,
//        bottomEnd = bottomRadius
//    )
//
//    // Resolve border color through the palette as well, falling back to literal.
//    val borderColor = lb.borderColor
//        ?.let { raw -> theme.resolveThemeColor(raw) ?: raw.toColor() }
//    val borderWidth = lb.borderWidthDp.dp
//
//    val showPoweredBy = theme.style.linkly?.poweredBy?.imageName != null
//
//    // Optionally inject an "Apps" menu item into the launch bar when the menu button
//    // is configured to live on the launch bar itself.
//    val effectiveLaunchBar: LaunchBarPayload =
//        if (theme.style.statusBar.menuButtonPosition == MenuIconPosition.LAUNCH_BAR_LEFT ||
//            theme.style.statusBar.menuButtonPosition == MenuIconPosition.LAUNCH_BAR_RIGHT
//        ) {
//            // Build a dedicated LaunchBarItem that opens the app launcher, using
//            // the themed menu button icon and text when provided.
//            val menuButtonStyle = theme.style.buttons?.menuButton
//            val appsIcon = menuButtonStyle?.icon ?: "icons/apps.png"
//            val appsLabel = menuButtonStyle?.text ?: "Apps"
//
//            val appsItem = LaunchBarItem(
//                id = "apps",
//                appId = null,
//                icon = appsIcon,
//                label = appsLabel,
//                badge = null,
//                onClick = Action(type = ActionType.OPEN_APP_LAUNCHER)
//            )
//
//            val newItems = if (theme.style.statusBar.menuButtonPosition == MenuIconPosition.LAUNCH_BAR_LEFT) {
//                listOf(appsItem) + launchBar.items
//            } else {
//                launchBar.items + listOf(appsItem)
//            }
//
//            launchBar.copy(items = newItems)
//        } else {
//            launchBar
//        }
//
//    Column(
//        modifier = Modifier
//            .fillMaxWidth()
//            .let { base -> if (wrapHeight) base.wrapContentHeight() else base.height(height) }
//            .clip(shape)
//            .let { base ->
//                if (borderColor != null && borderWidth > 0.dp) {
//                    base.border(borderWidth, borderColor, shape)
//                } else base
//            }
//            .background(bg)
//            .padding(horizontal = padding, vertical = 4.dp),
//        horizontalAlignment = Alignment.CenterHorizontally
//    ) {
//        // Top: existing launch bar items laid out in a FlowRow, which can wrap
//        FlowRow(
//            modifier = Modifier
//                .fillMaxWidth()
//                .let { base ->
//                    // In wrap-height mode, never use weight: it can collapse height and hide content.
//                   // if (wrapHeight) base.wrapContentHeight() else base.weight(1f)
//                    if (!wrapHeight && !(showPoweredBy)) base.weight(1f) else base
//
//                },
//            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
//            verticalArrangement = Arrangement.spacedBy(6.dp)
//        ) {
//            // Resolve label text style once per bar using the theme’s mapping.
//            val labelTextStyle = theme.resolveTextStyle(lb.labelTextStyleRef) ?: getDefaultTextStyle()
//
//            // Give items a sensible minimum width so FlowRow wraps instead of compressing.
//            // This is intentionally conservative for small screens.
//            val minItemWidth = 72.dp
//
//            effectiveLaunchBar.items.forEachIndexed { idx, item ->
//                Box(
//                    modifier = Modifier
//                        .defaultMinSize(minWidth = minItemWidth)
//                        .wrapContentWidth(),
//                    contentAlignment = Alignment.Center
//                ) {
//                    Column(
//                        modifier = Modifier
//                            .clip(RoundedCornerShape(14.dp))
//                            .clickable { dispatch(item.onClick) }
//                            .padding(horizontal = 8.dp, vertical = 6.dp),
//                        horizontalAlignment = Alignment.CenterHorizontally
//                    ) {
//
//                        val iconValue: String? =
//                            if (item.icon.contains('/') || item.icon.contains('.')) {
//                                asset(item.icon) ?: item.icon
//                            } else {
//                                item.icon
//                            }
//
//                        val iconModifier: Modifier =
//                            if (lb.itemAsButton == true)
//                                getButtonModifier(padding = 10.dp, cornerRadius = 15.dp)
//                            else
//                                Modifier
//
//                        // Use the shared IconWithText so launch bar icons/labels match badge styling.
//                        IconWithText(
//                            iconPath = iconValue,
//                            text = item.label,
//                            iconSize = iconSize,
//                            textStyle = labelTextStyle,
//                            textBelowIcon = true,
//                            badgeDotCount = item.badge,
//                            dotStyle = item.badgeDotStyleOverride,
//                            theme = theme,
//                            modifier = iconModifier
//
//                        )
//                    }
//                }
//                // spacing handled by FlowRow.horizontalArrangement
//            }
//        }
//
//        // Bottom: powered-by Linkly image centered at the bottom of the bar, themed via style.linkly
//        if (showPoweredBy) {
//            PoweredByLogo(
//                theme =theme
//            )
//        }
//    }
//}
