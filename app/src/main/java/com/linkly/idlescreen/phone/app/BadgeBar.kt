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
import com.linkly.idlescreen.phone.plugin.PluginManager

/**
 * Standalone composables for rendering the Badge bar inside the status bar.
 */

@Composable
fun BadgeBarSection(
    theme: IdleScreenLayout,
    statusBar: StatusBarPayload,
) {
    val badgeBarStyle = theme.style.badgeBar

    if (!statusBar.showBadges) return

    // Respect theme.styles.badgeBar.position: only draw badges on the status bar
    // when position is ON_STATUS_BAR (or absent for backward compatibility).

    val badgePosition = badgeBarStyle?.position

    if (badgePosition == BadgeBarPosition.NONE ||
        badgePosition!= BadgeBarPosition.ON_STATUS_BAR) return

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
                    .padding(horizontal = 2.dp, vertical = 2.dp)
            ) {

                // Pass the theme-level badgeDot config directly; BadgeIconGrid will merge it
                // with any per-badge BadgeDotStyle overrides and resolve colors via the theme.

                BadgeIconGrid(
                    badges = app.badges,
                    iconSize = badgeIconSize,
                    idleTextStyle = badgeIdleTextStyle,
                    textPosition = badgeBarStyle.textPosition,
                    theme = theme,
                    themeDotStyle = themeDot,
                    centerRows = badgeBarStyle.centreBadgesOnRow
                )
            }
        }
    }
}


fun drawBadgesAsWidget(theme: IdleScreenLayout, badges: List<AppLineBadge>) {

    val badgeBarPosition = theme.style.badgeBar?.position ?: return
    if (badgeBarPosition == BadgeBarPosition.NONE) return


//    val badgeBarPosition: BadgeBarPosition = when (val pos = theme.style.badgeBar?.position) {
//        null -> BadgeBarPosition.ON_STATUS_BAR
//        is BadgeBarPosition -> pos
//        else -> {
//            val raw = pos.toString().trim()
//            BadgeBarPosition.entries.firstOrNull { it.name.equals(raw, ignoreCase = true) }
//                ?: BadgeBarPosition.ON_STATUS_BAR
//        }
//    }


    if (badges.isNotEmpty()) {
        // Build a widget that renders the badges using the BADGE_LIST RenderType.
        val badgeWidgetRender = RenderNode(
            type = RenderType.BADGE_LIST,
            badges = badges
        )

        var widgetSection = WidgetSection.BOTTOM
        if (badgeBarPosition == BadgeBarPosition.BEFORE_STATUS_BAR) {
            widgetSection = WidgetSection.SYSTEM_BAR
        }
        else
            if (badgeBarPosition == BadgeBarPosition.AFTER_STATUS_BAR) {
                widgetSection = WidgetSection.TOP
            }

        PluginManager.appCallbacks?.updateWidget(
            appId = "_payapp_badges_",
            newRender = badgeWidgetRender,
            spanColumns = -1,
            section = widgetSection,
            pinToBottom = true,
            // Transparent background to let theme show through
            backgroundColor = theme.style.badgeBar?.background,//"rgba(0,0,0,0.0)",
            // No border so it feels like part of the bar
            showBorder = false,
            onClick = null
        )

    }
}

