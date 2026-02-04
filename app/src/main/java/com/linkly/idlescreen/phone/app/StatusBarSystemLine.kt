package com.linkly.idlescreen.phone.app

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.clickable
import androidx.compose.ui.unit.Dp


@Composable
fun StatusBarSystemLine(
    theme: IdleScreenLayout,
    systemLine: SystemLine,
    baseIconSize: Dp,
    asset: (String?) -> String?,
    dispatch: (Action?) -> Unit,
) {
    val menuButtonStyle = theme.style.buttons?.menuButton

   // --- Time + Date block with optional menu button ---
    val menuStyle = menuButtonStyle
    val menuIconSize = (menuStyle?.iconSizeDp ?: 24).dp
    val menuPadding = (menuStyle?.paddingDp ?: 6).dp
    val menuCornerRadius = (menuStyle?.cornerRadiusDp ?: 10).dp

    Box(modifier = Modifier.fillMaxWidth()) {
        TimeDateBlock(theme = theme, systemLine = systemLine)

        if (theme.style.statusBar.menuButtonPosition == MenuIconPosition.RIGHT_OF_TIME) {
            systemLine.menuButton?.let { payloadMenu ->
                val resolvedIconPath = menuStyle?.icon ?: payloadMenu.icon
                Box(
                    Modifier
                        .align(Alignment.CenterEnd)
                        .clip(RoundedCornerShape(menuCornerRadius))
                        .clickable { dispatch(payloadMenu.action) }
                        .padding(menuPadding)
                ) {
                    var iVal: String? = resolvedIconPath
                    if (resolvedIconPath.contains('/') == true || resolvedIconPath.contains('.') == true) {
                        iVal = asset(resolvedIconPath)
                    }
                    SimpleIconOrEmoji(
                        iconValue = iVal,
                        size = menuIconSize
                    )
                   // SimpleSquareImage(asset(resolvedIconPath), menuIconSize)
                }
            }
        }
    }
}



