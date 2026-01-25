package com.linkly.idlescreen.phone.app

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.linkly.idlescreen.phone.components.resolveThemeColor
import com.linkly.idlescreen.phone.components.toColor
import com.linkly.idlescreen.phone.components.toCompose

/**
 * Standalone composables for rendering the Quick Launch bar inside the status bar.
 */

@Composable
fun QuickLaunchSection(
    theme: IdleScreenLayout,
    statusBar: StatusBarPayload,
    asset: (String?) -> String?,
    dispatch: (Action?) -> Unit,
) {
    val qlBarStyle = theme.style.quickLaunchBar

    // Do not render if disabled in payload or no items
    if (!statusBar.showQuickLaunch || statusBar.quickLaunch.isEmpty()) {
        return
    }

    // Respect theme.styles.quickLaunchBar.position
    // We only draw here when ON_STATUS_BAR; any other explicit position (e.g. BOTTOM_OF_SCREEN)
    // is handled elsewhere (e.g. ConfigurationModule.drawQuickLaunchAsWidget).
    val rawPosition = qlBarStyle?.position
    if (rawPosition != null && !rawPosition.equals("ON_STATUS_BAR", ignoreCase = true)) {
        // e.g. BOTTOM_OF_SCREEN or NONE: nothing to draw on the status bar
        return
    }

    Spacer(Modifier.height(4.dp))

    if (qlBarStyle != null && (qlBarStyle.borderWidthDp > 0 || !qlBarStyle.borderColor.isNullOrBlank() || !qlBarStyle.background.isNullOrBlank())) {
        val qlBorderColor = qlBarStyle.borderColor?.toColor()
        val qlBorderWidth = qlBarStyle.borderWidthDp.dp
        val qlShape = RoundedCornerShape(qlBarStyle.cornerRadiusDp.dp)
        val qlBackgroundColor = qlBarStyle.background
            ?.let { raw -> theme.resolveThemeColor(raw) ?: raw.toColor() }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .let { base ->
                    if (qlBorderColor != null && qlBorderWidth > 0.dp) {
                        base.border(qlBorderWidth, qlBorderColor, qlShape)
                    } else base
                }
                .let { base ->
                    if (qlBackgroundColor != null) {
                        base.background(qlBackgroundColor, qlShape)
                    } else base
                }
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            QuickLaunchRow(statusBar, asset, dispatch, theme)
        }
    } else {
        QuickLaunchRow(statusBar, asset, dispatch, theme)
    }
}

@Composable
fun QuickLaunchRow(
    statusBar: StatusBarPayload,
    asset: (String?) -> String?,
    dispatch: (Action?) -> Unit,
    theme: IdleScreenLayout
) {
    val qlBarStyle = theme.style.quickLaunchBar
    val buttonStyle = qlBarStyle?.button

    // Choose icon size: quickLaunchBar.iconSizeDp if > 0 else fall back to a default
    val quickLaunchIconSize = ((qlBarStyle?.iconSizeDp ?: 0).takeIf { it > 0 } ?: 24).dp

    val buttonCornerRadius = (buttonStyle?.cornerRadiusDp ?: 16).dp
    val buttonPaddingH = (buttonStyle?.paddingHorizontalDp ?: 12).dp
    val buttonPaddingV = (buttonStyle?.paddingVerticalDp ?: 6).dp
    val buttonBackgroundColor = buttonStyle?.background
        ?.let { raw -> theme.resolveThemeColor(raw) ?: raw.toColor() }
    val buttonBorderColor = buttonStyle?.borderColor?.toColor()
    val buttonBorderWidth = (buttonStyle?.borderWidthDp ?: 0).dp
    val buttonElevated = buttonStyle?.elevated ?: false
    val buttonElevation = (buttonStyle?.elevationDp ?: 4).dp

    val shape = RoundedCornerShape(buttonCornerRadius)

    // Resolve text style for quick launch labels if provided
    val labelTextStyle = qlBarStyle?.textStyleRef?.let { refName ->
        val styles = theme.style.textStyles
        when (refName) {
            "default"        -> styles.default
            "timeText"       -> styles.timeText
            "dateText"       -> styles.dateText
            "statusValue"    -> styles.statusValue
            "muted"          -> styles.muted
            "errorText"      -> styles.errorText
            "launchBarLabel" -> styles.launchBarLabel
            "header"         -> styles.header
            else              -> null
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {
        statusBar.quickLaunch.forEachIndexed { index, ql ->
            if (index > 0) Spacer(Modifier.width(12.dp))
            Box(
                modifier = Modifier
                    .let { base ->
                        if (buttonElevated && buttonElevation > 0.dp) {
                            base.shadow(buttonElevation, shape, clip = false)
                        } else base
                    }
                    .clip(shape)
                    .let { base ->
                        if (buttonBorderColor != null && buttonBorderWidth > 0.dp) {
                            base.border(buttonBorderWidth, buttonBorderColor, shape)
                        } else base
                    }
                    .clickable { dispatch(ql.action) }
                    .let { base ->
                        if (buttonBackgroundColor != null) {
                            base.background(buttonBackgroundColor, shape)
                        } else {
                            base.background(Color.White.copy(alpha = 0.1f), shape)
                        }
                    }
                    .padding(horizontal = buttonPaddingH, vertical = buttonPaddingV)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val iconPath = asset(ql.icon)
                    if (iconPath != null) {
                        SimpleSquareImage(iconPath, quickLaunchIconSize)
                        Spacer(Modifier.width(8.dp))
                    }
                    if (labelTextStyle != null) {
                        Text(
                            ql.label,
                            fontSize = labelTextStyle.fontSizeSp.sp,
                            fontWeight = labelTextStyle.fontWeight.toCompose(),
                            color = labelTextStyle.color.toColor().copy(alpha = labelTextStyle.alpha.toFloat())
                        )
                    } else {
                        Text(
                            ql.label,
                            fontSize = 14.sp,
                            fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}
