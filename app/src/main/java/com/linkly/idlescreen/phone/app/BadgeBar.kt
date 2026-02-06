package com.linkly.idlescreen.phone.app

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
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
    val themeDot = theme.style.badgeDot //badgeBarStyle?.badgeDot


    statusBar.appLine?.let { app ->
        val perBadgeStyle = badgeBarStyle?.badge
        val badgeIconSize = ((perBadgeStyle?.iconSizeDp ?: 0).takeIf { it > 0 } ?: 24).dp

        // Resolve per-badge text style via theme.
        val badgeIdleTextStyle: TextStyle? = perBadgeStyle
            ?.textStyleRef
            ?.let { ref: String -> theme.resolveTextStyle(ref) }

        if (badgeBarStyle != null && (badgeBarStyle.borderWidthDp > 0 || !badgeBarStyle.borderColor.isNullOrBlank())) {
            val badgeBorderColor = badgeBarStyle.borderColor?.let { raw -> theme.resolveThemeColor(raw)  }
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

                // Pass the theme-level badgeDot config directly; BadgeIconGrid will merge it
                // with any per-badge BadgeDotStyle overrides and resolve colors via the theme.
                val themeDotStyle = themeDot

                Log.d("BadgeBarSection", "Rendering BadgeIconGrid with themeDotStyle: $themeDotStyle")
                BadgeIconGrid(
                    badges = app.badges,
                    iconSize = badgeIconSize,
                    asset = asset,
                    dispatch = dispatch,
                    idleTextStyle = badgeIdleTextStyle,
                    theme = theme,
                    themeDotStyle = themeDotStyle,
                )
            }
        }
    }
}
