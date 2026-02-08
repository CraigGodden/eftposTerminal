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
fun StatusBarSystemLine(
    theme: IdleScreenLayout,
    systemLine: SystemLine,
    asset: (String?) -> String?,
    dispatch: (Action?) -> Unit,
) {
    // We should draw these on the Android System Bar.
    // Only show here if we dont have an Android System Line?
    return;
}

