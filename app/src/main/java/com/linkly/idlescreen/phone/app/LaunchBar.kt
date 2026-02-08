package com.linkly.idlescreen.phone.app

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Text
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import coil.compose.AsyncImage
import com.linkly.idlescreen.phone.components.toColor
import com.linkly.idlescreen.phone.components.toCompose
import com.linkly.idlescreen.phone.components.resolveThemeColor
//
//@Composable
//fun PoweredByLogo(theme: IdleScreenLayout, asset: (String?) -> String?) {
//
//    val linkly = theme.style.linkly
//    val poweredBy = linkly?.poweredBy
//    val poweredByImage = poweredBy?.imageName
//    val poweredByHeight = (poweredBy?.imageSizeDp ?: 16).dp
//
//    val poweredByPosition = poweredBy?.position ?: "BOTTOM_CENTER"
//
//
//    val boxAlignment = when (poweredByPosition.uppercase()) {
//        "LEFT"  -> Alignment.CenterStart
//        "RIGHT" -> Alignment.CenterEnd
//        else    -> Alignment.Center
//    }
//    Box(
//        modifier = Modifier.fillMaxWidth(),
//        contentAlignment = boxAlignment
//    )
//    {
//        AsyncImage(
//            model = asset(poweredByImage),
//            contentDescription = null,
//            modifier = Modifier.height(poweredByHeight),
//            contentScale = ContentScale.Fit
//        )
//    }
//}
//


@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LaunchBar(
    theme: IdleScreenLayout,
    launchBar: LaunchBarPayload,
    asset: (String?) -> String?,
    dispatch: (Action?) -> Unit
) {
    val lb = theme.style.launchBar

    // Resolve background via the theme’s palette first, then fall back to treating
    // the string as a literal color. This allows launchBarBackground to be a key
    // in modes.*.colors while preserving older literal-based themes.
    val bg = theme.resolveThemeColor(lb.background) ?: lb.background.toColor()

    val iconSize = lb.iconSizeDp.dp

    // When using a FlowRow that can wrap, we may want the bar to grow with content
    // instead of enforcing a fixed height. If wrapContentHeight is true, let the
    // Column wrap; otherwise, use the configured fixed height.
    val wrapHeight = lb.wrapContentHeight == true

    // Height comes from style.launchBar.heightDp; if it's not set or not positive,
    // fall back to 3x the icon size for the fixed-height case.
    val rawHeightDp: Int = if (!wrapHeight && lb.heightDp > 0) lb.heightDp else lb.iconSizeDp * 3
    val height = rawHeightDp.dp

    val padding = 12.dp

    val topRadius = (lb.topCornerRadiusDp ?: lb.cornerRadiusDp).dp
    val bottomRadius = (lb.bottomCornerRadiusDp ?: lb.cornerRadiusDp).dp
    val shape = RoundedCornerShape(
        topStart = topRadius,
        topEnd = topRadius,
        bottomStart = bottomRadius,
        bottomEnd = bottomRadius
    )

    // Resolve border color through the palette as well, falling back to literal.
    val borderColor = lb.borderColor
        ?.let { raw -> theme.resolveThemeColor(raw) ?: raw.toColor() }
    val borderWidth = lb.borderWidthDp.dp

    // Read powered-by settings from the theme's linkly section
//    val linkly = theme.style.linkly
//    val poweredBy = linkly?.poweredBy
//    val poweredByImage = poweredBy?.imageName
    val showPoweredBy = theme.style.linkly?.poweredBy?.imageName != null




    // Optionally inject an "Apps" menu item into the launch bar when the menu button
    // is configured to live on the launch bar itself.
    val effectiveLaunchBar: LaunchBarPayload =
        if (theme.style.statusBar.menuButtonPosition == MenuIconPosition.LAUNCH_BAR_LEFT ||
            theme.style.statusBar.menuButtonPosition == MenuIconPosition.LAUNCH_BAR_RIGHT
        ) {
            // Build a dedicated LaunchBarItem that opens the app launcher, using
            // the themed menu button icon and text when provided.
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
                if (borderColor != null && borderWidth > 0.dp) {
                    base.border(borderWidth, borderColor, shape)
                } else base
            }
            .background(bg)
            .padding(horizontal = padding, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top: existing launch bar items laid out in a FlowRow, which can wrap
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .let { base ->
                    // In wrap-height mode, never use weight: it can collapse height and hide content.
                   // if (wrapHeight) base.wrapContentHeight() else base.weight(1f)
                    if (!wrapHeight && !(showPoweredBy)) base.weight(1f) else base

                },
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Resolve label text style once per bar using the theme’s mapping.
            val labelTextStyle = theme.resolveTextStyle(lb.labelTextStyleRef) ?: getDefaultTextStyle()

            // Give items a sensible minimum width so FlowRow wraps instead of compressing.
            // This is intentionally conservative for small screens.
            val minItemWidth = 72.dp

            effectiveLaunchBar.items.forEachIndexed { idx, item ->
                Box(
                    modifier = Modifier
                        .defaultMinSize(minWidth = minItemWidth)
                        .wrapContentWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { dispatch(item.onClick) }
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        val iconValue: String? =
                            if (item.icon.contains('/') || item.icon.contains('.')) {
                                asset(item.icon) ?: item.icon
                            } else {
                                item.icon
                            }

                        val iconModifier: Modifier =
                            if (lb.itemAsButton == true)
                                getButtonModifier(padding = 10.dp, cornerRadius = 15.dp)
                            else
                                Modifier

                        // Use the shared IconWithText so launch bar icons/labels match badge styling.
                        IconWithText(
                            iconPath = iconValue,
                            text = item.label,
                            iconSize = iconSize,
                            textStyle = labelTextStyle,
                            textBelowIcon = true,
                            badgeDotCount = item.badge,
                            dotStyle = item.badgeDotStyleOverride,
                            theme = theme,
                            iconModifier = iconModifier

                        )
                    }
                }
                // spacing handled by FlowRow.horizontalArrangement
            }
        }

        // Bottom: powered-by Linkly image centered at the bottom of the bar, themed via style.linkly
        if (showPoweredBy) {
            PoweredByLogo(
                theme =theme,
                asset = asset
            )
        }
    }
}
