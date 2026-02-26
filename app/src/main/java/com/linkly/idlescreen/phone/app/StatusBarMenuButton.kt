package com.linkly.idlescreen.phone.app

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.clickable
import androidx.compose.ui.unit.Dp
import com.linkly.idlescreen.phone.plugin.BaseModule.Companion.LocalTheme
import com.linkly.idlescreen.phone.plugin.PluginManager

@Composable
fun StatusBarMenuButton(
    modifier: Modifier = Modifier,
    menuIconSize: Dp = (LocalTheme.current.style.buttons?.menuButton?.iconSizeDp ?: 24).dp
) {
    val theme = LocalTheme.current
    val menuButtonStyle = theme.style.buttons?.menuButton
    val menuStyle = menuButtonStyle
    val menuPadding = (menuStyle?.paddingDp ?: 6).dp
    val menuCornerRadius = (menuStyle?.cornerRadiusDp ?: 10).dp

    // Theme override wins, otherwise use payload icon
    val resolvedIconPath: String = menuStyle?.icon ?: "☰"

    val clickAction = Action(ActionType.OPEN_APP_LAUNCHER, reason = "menuFromStatusBar")

    // Base behavior: padding + shape + click
    val baseIconModifier = Modifier
        .padding(menuPadding)
        .clip(RoundedCornerShape(menuCornerRadius))
        .clickable { PluginManager.dispatch(clickAction) }

    // Optional theme button styling (background/border/etc). We still keep the click behavior.
    val iconModifier: Modifier = theme.getButtonModifierFromStyle(styleName = menuButtonStyle?.buttonStyleRef)
        .then(baseIconModifier)

    Box(
        modifier = modifier.then(iconModifier),
        contentAlignment = Alignment.Center
    ) {
        SimpleIconOrEmoji(
            iconValue = resolvedIconPath,
            size = menuIconSize
        )
    }
}
