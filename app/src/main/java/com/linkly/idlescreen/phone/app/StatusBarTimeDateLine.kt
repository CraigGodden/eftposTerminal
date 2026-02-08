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
fun StatusBarTimeLine(
    theme: IdleScreenLayout,
    systemLine: SystemLine,
    asset: (String?) -> String?,
    dispatch: (Action?) -> Unit,
) {
    Box(modifier = Modifier.fillMaxWidth()) {
        TimeDateBlock(theme = theme)
        if (theme.style.statusBar.menuButtonPosition == MenuIconPosition.RIGHT_OF_TIME) {
            systemLine.menuButton?.let { payloadMenu ->
                StatusBarMenuButton(
                    theme = theme,
                    asset = asset,
                    dispatch = dispatch,
                    modifier = Modifier.align(Alignment.CenterEnd)
                )
            }
        }
    }
}

