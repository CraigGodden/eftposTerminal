package com.linkly.idlescreen.phone.app

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.linkly.idlescreen.phone.components.resolveThemeColor
import com.linkly.idlescreen.phone.components.toColor

/**
 * Standalone composables for rendering the Badge bar inside the status bar.
 */

@Composable
fun BadgeBarSection(
    theme: IdleScreenLayout,
    statusBar: StatusBarPayload,
    asset: (String?) -> String?,
    dispatch: (Action?) -> Unit,
) {
    val badgeBarStyle = theme.style.badgeBar

    if (!statusBar.showBadges) return

    // Respect theme.styles.badgeBar.position: only draw badges on the status bar
    // when position is ON_STATUS_BAR (or absent for backward compatibility).
    val badgePosition = badgeBarStyle?.position
    if (badgePosition != null && !badgePosition.equals("ON_STATUS_BAR", ignoreCase = true)) {
        return
    }

    statusBar.appLine?.let { app ->
        // Choose icon size: badgeBar.iconSizeDp if > 0 else fall back to a default
        val badgeIconSize = ((badgeBarStyle?.iconSizeDp ?: 0).takeIf { it > 0 } ?: 24).dp

        // Resolve idle text style from theme.style.textStyles using textStyleRef only.
//        val badgeIdleTextStyle: TextStyle? = badgeBarStyle?.textStyleRef?.let { refName ->
//            val styles = theme.style.textStyles
//            when (refName) {
//                "default"        -> styles.default
//                "timeText"       -> styles.timeText
//                "dateText"       -> styles.dateText
//                "statusValue"    -> styles.statusValue
//                "muted"          -> styles.muted
//                "errorText"      -> styles.errorText
//                "launchBarLabel" -> styles.launchBarLabel
//                "header"         -> styles.header
//                else              -> null
//            }
//        }
        val badgeIdleTextStyle: TextStyle? =
            badgeBarStyle?.textStyleRef?.let { ref -> theme.resolveTextStyle(ref) }

        if (badgeBarStyle != null && (badgeBarStyle.borderWidthDp > 0 || !badgeBarStyle.borderColor.isNullOrBlank())) {
            val badgeBorderColor = badgeBarStyle.borderColor?.toColor()
            val badgeBorderWidth = badgeBarStyle.borderWidthDp.dp
            val badgeShape = RoundedCornerShape(badgeBarStyle.cornerRadiusDp.dp)
            val badgeBackgroundColor = badgeBarStyle.background
                ?.let { raw -> theme.resolveThemeColor(raw) ?: raw.toColor() }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .let { base ->
                        if (badgeBorderColor != null && badgeBorderWidth > 0.dp) {
                            base.border(badgeBorderWidth, badgeBorderColor, badgeShape)
                        } else base
                    }
                    .let { base ->
                        if (badgeBackgroundColor != null) {
                            base.background(badgeBackgroundColor, badgeShape)
                        } else base
                    }
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                FlowingBadgeColumn(
                    badges = app.badges,
                    iconSize = badgeIconSize,
                    asset = asset,
                    dispatch = dispatch,
                    idleTextStyle = badgeIdleTextStyle
                )
            }
        } else {
            FlowingBadgeColumn(
                badges = app.badges,
                iconSize = badgeIconSize,
                asset = asset,
                dispatch = dispatch,
                idleTextStyle = badgeIdleTextStyle
            )
        }
    }
}

@SuppressLint("UnusedBoxWithConstraintsScope")
@Composable
fun FlowingBadgeColumn(
    badges: List<AppLineBadge>,
    iconSize: Dp,
    asset: (String?) -> String?,
    dispatch: (Action?) -> Unit,
    idleTextStyle: TextStyle? = null,
) {
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val maxWidthDp = maxWidth
        val targetBadgeWidth = 110.dp
        val minBadgeWidth = 80.dp
        val gap = 4.dp
        val rawPerRow = maxWidthDp / (targetBadgeWidth + gap)
        val maxPerRow = rawPerRow.toInt().coerceAtLeast(1)

        Column(modifier = Modifier.fillMaxWidth()) {
            badges.chunked(maxPerRow).forEachIndexed { rowIndex, rowBadges ->
                if (rowIndex > 0) Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    rowBadges.forEach { badge ->
                        val clickableModifier = if (badge.onClick != null) {
                            Modifier
                                .widthIn(min = minBadgeWidth)
                                .weight(1f)
                                .wrapContentHeight()
                                .clickable { dispatch(badge.onClick) }
                        } else {
                            Modifier
                                .widthIn(min = minBadgeWidth)
                                .weight(1f)
                                .wrapContentHeight()
                        }
                        Box(modifier = clickableModifier) {
                            val iconPath = asset(badge.icon)
                            if (iconPath != null) {
                                if (idleTextStyle != null && badge.text.isNotBlank()) {
                                    // Use the resolved idle TextStyle from theme.style.textStyles.
                                    IconWithText(
                                        iconPath = iconPath,
                                        text = badge.text,
                                        iconSize = iconSize,
                                        textStyle = idleTextStyle
                                    )
                                } else {
                                    // No idle text style provided: draw only the icon, no label.
                                    IconWithText(
                                        iconPath = iconPath,
                                        text = null,
                                        iconSize = iconSize
                                    )
                                }
                            }
                        }
                    }
                    val missing = (maxPerRow - rowBadges.size).coerceAtLeast(0)
                    repeat(missing) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}
