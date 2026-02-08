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

@Composable
fun StatusBarMenuButton(
    theme: IdleScreenLayout,
    asset: (String?) -> String?,
    dispatch: (Action?) -> Unit,
    modifier: Modifier = Modifier,
    menuIconSize: Dp = (theme.style.buttons?.menuButton?.iconSizeDp ?: 24).dp
) {
    val menuButtonStyle = theme.style.buttons?.menuButton
    val menuStyle = menuButtonStyle
  //  val menuIconSize = (menuStyle?.iconSizeDp ?: 24).dp
    val menuPadding = (menuStyle?.paddingDp ?: 6).dp
    val menuCornerRadius = (menuStyle?.cornerRadiusDp ?: 10).dp

    // Theme override wins, otherwise use payload icon
    val resolvedIconPath: String =  menuStyle?.icon ?: "☰"

    // Convert path → asset URI if needed
    val iconValue: String? =
        if (resolvedIconPath.contains('/') || resolvedIconPath.contains('.')) {
            asset(resolvedIconPath) ?: resolvedIconPath
        } else {
            resolvedIconPath
        }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(menuCornerRadius))
            .clickable { dispatch(Action(ActionType.OPEN_APP_LAUNCHER, reason = "menuFromStatusBar")) }
            .padding(menuPadding),
        contentAlignment = Alignment.Center
    ) {
        SimpleIconOrEmoji(
            iconValue = iconValue,
            size = menuIconSize
        )
    }
}


