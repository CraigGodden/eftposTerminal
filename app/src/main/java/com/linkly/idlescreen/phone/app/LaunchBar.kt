package com.linkly.idlescreen.phone.app

import android.annotation.SuppressLint
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import com.linkly.idlescreen.phone.plugin.BaseModule.Companion.LocalDispatch
import com.linkly.idlescreen.phone.plugin.BaseModule.Companion.LocalTheme
import com.linkly.idlescreen.phone.plugin.PluginManager
import kotlin.math.floor



@SuppressLint("UnusedBoxWithConstraintsScope", "ConfigurationScreenWidthHeight", "RememberReturnType")
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LaunchBar(
    launchBar: List<LaunchBarItem>,
) {
    val dispatch = LocalDispatch.current
    val theme = LocalTheme.current
    val lb = theme.style.launchBar

    // When the LaunchBar is used as a left/right rail, we want it to occupy the full height
    // of its container and pin its content to the bottom.
    val isRail = lb.position == LaunchBarPosition.LEFT || lb.position == LaunchBarPosition.RIGHT
    val railScrollState = rememberScrollState()

    val bg = theme.resolveThemeColor(lb.background) ?: lb.background.toColor()

    val iconSize = lb.iconSizeDp.dp
    val minIconSize = lb.minIconSizeDp?.dp ?: iconSize

    // When using a FlowRow that can wrap, we may want the bar to grow with content
    // instead of enforcing a fixed height.
    val wrapHeight = lb.wrapContentHeight == true

    val rawHeightDp: Int = if (!wrapHeight && lb.heightDp > 0) lb.heightDp else lb.iconSizeDp * 3
    val height = rawHeightDp.dp

    //val padding: Dp = 2.dp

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
    val effectiveLaunchBar: List<LaunchBarItem> =
        if (theme.style.statusBar.menuButtonPosition == MenuIconPosition.LAUNCH_BAR_LEFT ||
            theme.style.statusBar.menuButtonPosition == MenuIconPosition.LAUNCH_BAR_RIGHT)
         {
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
                listOf(appsItem) + launchBar
            } else {
                launchBar + listOf(appsItem)
            }
            newItems
        }
        else {
            launchBar
        }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .let { base ->
                // In rail mode, our parent gives us a fixed width and full height.
                // Fill height so background/border reaches the bottom of the screen.
                if (isRail) base.fillMaxHeight()
                else if (wrapHeight) base.wrapContentHeight()
                else base.height(height)
            }
             .clip(shape)
             .let { base ->
                 if (borderColor != null && borderWidth > 0.dp) base.border(borderWidth, borderColor, shape) else base
             }
             .background(bg)
             .padding(horizontal = 2.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = if (isRail) Arrangement.Bottom else Arrangement.Top,
     ) {

         BoxWithConstraints(
             modifier = Modifier
                 .fillMaxWidth()
                 .let { base -> if (isRail) base.weight(1f, fill = true) else base.wrapContentHeight() }
                 // NOTE: scroll is applied *inside* after we compute railDecision.needsScroll.
         ) {
             val density = LocalDensity.current
             val availableWidth = this.maxWidth
             val availableHeight = this.maxHeight
             val numIcons = effectiveLaunchBar.size
             val spacing = lb.iconGapDp.dp
             val labelTextStyle = theme.resolveTextStyle(lb.labelTextStyleRef) ?: getDefaultTextStyle()

             val asButton = lb.buttonStyleRef != null

             val iconModifier = theme.getButtonModifierFromStyle(styleName = lb.buttonStyleRef )

             data class LaunchBarLayoutDecision(
                 val iconSize: Dp,
                 val singleLine: Boolean,
                 // Rail-only: if true, container should scroll because we can't shrink enough.
                 val needsScroll: Boolean = false,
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
                     val iconButtonPaddingPx = if (asButton) {
                         // need to get the horizontal padding from the button modifier
                         val hp = theme.getHorizontalPaddingFromButtonStyle(styleName = lb.buttonStyleRef)
                         (hp*2).toPx()
                     }
                     else 0f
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

            // Rail-only: height-based shrink-to-fit.
            // Shrink icon size down to minIconSize to fit height; if it still can't fit, enable scrolling.
            val railDecision: LaunchBarLayoutDecision? = remember(isRail, availableHeight, numIcons, iconSize, minIconSize) {
                if (!isRail) return@remember null
                with(density) {
                    if (numIcons == 0) return@with LaunchBarLayoutDecision(iconSize = iconSize, singleLine = true, needsScroll = false)

                    val maxHpx = availableHeight.toPx()
                    val spacingPx = 6.dp.toPx() // matches the Column arrangement below

                    // Simple/robust estimate of label height (only when label is above/below).
                    val labelHeightPx = when (lb.textPosition) {
                        IconTextPosition.BELOW, IconTextPosition.ABOVE -> 14.dp.toPx()
                        else -> 0f
                    }

                    // Vertical padding baked into renderItem(): padding(vertical=3) + launch bar padding around content.
                    val itemVerticalPaddingPx = (3.dp * 2).toPx() + (4.dp * 2).toPx()

                    fun itemHeightPx(iconPx: Float): Float = iconPx + labelHeightPx + itemVerticalPaddingPx
                    fun fitsHeight(iconPx: Float): Boolean {
                        val totalItems = numIcons * itemHeightPx(iconPx)
                        val totalGaps = (numIcons - 1).coerceAtLeast(0) * spacingPx
                        return (totalItems + totalGaps) <= (maxHpx - 1.dp.toPx())
                    }

                    val defaultIconPx = iconSize.toPx()
                    val minIconPx = minIconSize.toPx()
                    val shrinkStepPx = 1.dp.toPx()

                    if (fitsHeight(defaultIconPx)) {
                        return@with LaunchBarLayoutDecision(iconSize = iconSize, singleLine = true, needsScroll = false)
                    }

                    var candidatePx = defaultIconPx - shrinkStepPx
                    while (candidatePx >= minIconPx) {
                        val snapped = floor(candidatePx).coerceAtLeast(minIconPx)
                        if (fitsHeight(snapped)) {
                            return@with LaunchBarLayoutDecision(
                                iconSize = (snapped / this.density).dp,
                                singleLine = true,
                                needsScroll = false,
                            )
                        }
                        candidatePx -= shrinkStepPx
                    }

                    LaunchBarLayoutDecision(iconSize = minIconSize, singleLine = true, needsScroll = true)
                }
            }

            val effectiveDecision = railDecision ?: layoutDecision
            val effectiveIconSize = effectiveDecision.iconSize

            val contentModifier = Modifier
                .fillMaxWidth()
                // In rail mode, fill the available height so we can space items evenly.
                .let { m -> if (isRail) m.fillMaxHeight() else m.wrapContentHeight() }
                 .let { m ->
                     if (isRail && effectiveDecision.needsScroll) m.verticalScroll(railScrollState) else m
                 }

            Log.d("LaunchBar", "Layout IconSize: $effectiveIconSize")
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
                        IconWithBadge(
                            iconPath = item.icon,
                            text = item.label,
                            iconSize = effectiveIconSize,
                            textStyle = labelTextStyle,
                            textPosition = lb.textPosition,
                            badgeDotCount = item.badge,
                            dotStyle = item.badgeDotStyleOverride,
                            modifier = iconModifier
                        )
                    }
                }
            }

            if (isRail) {
                // Vertical rail:
                // - If centreItemsOnRow is true, spread items down the full rail height.
                // - Otherwise, pack items from the top with fixed spacing.
                Column(
                    modifier = contentModifier,
                    verticalArrangement = if (lb.centreItemsOnRow) {
                        // Use the entire height and distribute items evenly.
                        Arrangement.SpaceEvenly
                    } else {
                        Arrangement.spacedBy(6.dp, Alignment.Top)
                    },
                    horizontalAlignment = if (lb.centreItemsOnRow) Alignment.CenterHorizontally else Alignment.Start,
                ) {
                    effectiveLaunchBar.forEach { item ->
                        renderItem(item)
                    }
                }
            } else if (layoutDecision.singleLine) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight(),
                    horizontalArrangement = if (lb.centreItemsOnRow)
                        Arrangement.spacedBy(spacing, Alignment.CenterHorizontally)
                    else
                        Arrangement.spacedBy(spacing, Alignment.Start),
                    verticalAlignment = Alignment.Top
                ) {
                    effectiveLaunchBar.forEach { item ->
                        renderItem(item)
                    }
                }
            } else {
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight(),
                    horizontalArrangement = if (lb.centreItemsOnRow)
                        Arrangement.spacedBy(spacing, Alignment.CenterHorizontally)
                    else
                        Arrangement.spacedBy(spacing, Alignment.Start),

                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    effectiveLaunchBar.forEach { item ->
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
