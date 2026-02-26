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


@Composable
fun StatusBarTimeLine(
    systemLine: SystemLine,
) {
    val theme = LocalTheme.current
    Box(modifier = Modifier.fillMaxWidth()) {
        TimeDateBlock()
        if (theme.style.statusBar.menuButtonPosition == MenuIconPosition.RIGHT_OF_TIME) {
            systemLine.menuButton?.let { payloadMenu ->
                StatusBarMenuButton(
                    modifier = Modifier.align(Alignment.CenterEnd)
                )
            }
        }
    }
}

