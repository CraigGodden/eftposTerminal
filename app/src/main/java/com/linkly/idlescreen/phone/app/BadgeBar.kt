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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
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

    // Resolve dot style from theme.style.badgeBar.badgeDot
    val themeDot = badgeBarStyle?.badgeDot
    val badgeDotStyle = DotStyle(
        backgroundColor = themeDot?.background?.let { raw -> theme.resolveThemeColor(raw) ?: raw.toColor() }
            ?: Color.Red,
        textColor = themeDot?.textColor?.let { raw -> theme.resolveThemeColor(raw) ?: raw.toColor() }
            ?: Color.White,
        sizeDp = themeDot?.sizeDp?.dp,
        fontSizeSp = themeDot?.fontSizeSp,
        fontWeight = FontWeight.Bold,
    )

    statusBar.appLine?.let { app ->
        // Choose icon size: badgeBar.iconSizeDp if > 0 else fall back to a default
      //  val badgeIconSize = ((badgeBarStyle?.iconSizeDp ?: 0).takeIf { it > 0 } ?: 24).dp

        val perBadgeStyle = badgeBarStyle?.badge
        val badgeIconSize = ((perBadgeStyle?.iconSizeDp ?: 0).takeIf { it > 0 } ?: 24).dp

//        val badgeIdleTextStyle: TextStyle? =
//            badgeBarStyle?.textStyleRef?.let { ref -> theme.resolveTextStyle(ref) }

        val badgeIdleTextStyle: TextStyle? =
            perBadgeStyle?.textStyleRef?.let { ref -> theme.resolveTextStyle(ref) }


        val perBadgeBorderWidth = perBadgeStyle?.borderWidthDp?.takeIf { it > 0 }?.dp
        val perBadgeCornerRadius = perBadgeStyle?.cornerRadiusDp ?: 0
        val perBadgeShape = RoundedCornerShape(perBadgeCornerRadius.dp)
        val perBadgeBackgroundColor = perBadgeStyle?.background
            ?.let { raw -> theme.resolveThemeColor(raw) ?: raw.toColor() }
        val perBadgeBorderColor = perBadgeStyle?.borderColor
            ?.let { raw -> theme.resolveThemeColor(raw) ?: raw.toColor() }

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

                BadgeIconGrid(
                    badges = app.badges,
                    iconSize = badgeIconSize,
                    asset = asset,
                    dispatch = dispatch,
                    idleTextStyle = badgeIdleTextStyle,
                    badgeDotStyle = badgeDotStyle,
                )


//                FlowingBadgeColumn(
//                    badges = app.badges,
//                    iconSize = badgeIconSize,
//                    asset = asset,
//                    dispatch = dispatch,
//                    idleTextStyle = badgeIdleTextStyle,
//                    perBadgeBorderWidth = perBadgeBorderWidth,
//                    perBadgeShape = perBadgeShape,
//                    perBadgeBackgroundColor = perBadgeBackgroundColor,
//                    perBadgeBorderColor = perBadgeBorderColor
//                )
            }
        } else {
            FlowingBadgeColumn(
                badges = app.badges,
                iconSize = badgeIconSize,
                asset = asset,
                dispatch = dispatch,
                idleTextStyle = badgeIdleTextStyle,
                perBadgeBorderWidth = perBadgeBorderWidth,
                perBadgeShape = perBadgeShape,
                perBadgeBackgroundColor = perBadgeBackgroundColor,
                perBadgeBorderColor = perBadgeBorderColor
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
    perBadgeBorderWidth: Dp? = null,
    perBadgeShape: RoundedCornerShape? = null,
    perBadgeBackgroundColor: Color? = null,
    perBadgeBorderColor: Color? = null,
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

                        // Normalize the icon field: treat blank as "no icon" so text-only badges don't leave a gap.
                  //      val normalizedIconRef = badge.icon.takeIf { it.isNotBlank() }
                      //  val iconPath = normalizedIconRef?.let { asset(it) }?.takeIf { !it.isNullOrBlank() }

                        val iconPath = asset(badge.icon)


                        val badgeContainerModifier = clickableModifier
                            .let { base ->
                                if (
                                    perBadgeBorderWidth != null &&
                                    perBadgeBorderWidth > 0.dp &&
                                    perBadgeShape != null &&
                                    perBadgeBorderColor != null
                                ) {
                                    base.border(perBadgeBorderWidth, perBadgeBorderColor, perBadgeShape)
                                } else base
                            }
                            .let { base ->
                                if (perBadgeBackgroundColor != null && perBadgeShape != null) {
                                    base.background(perBadgeBackgroundColor, perBadgeShape)
                                } else base
                            }
                            .padding(horizontal = 4.dp, vertical = 2.dp)

                        Box(modifier = badgeContainerModifier) {
                            IconWithText(
                                iconPath = iconPath,
                                text = badge.text,
                                iconSize = iconSize,
                                textStyle = idleTextStyle,
                                textBelowIcon = badge.badgeBelowIcon,
                                badgeDotCount = badge.badgeDotValue,
                            )
                        }
                    }

                    val missing = (maxPerRow - rowBadges.size).coerceAtLeast(0)
                    repeat(missing) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}
