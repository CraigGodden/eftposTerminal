package com.linkly.idlescreen.phone.modules.purchase.ui.purchase.components

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun ScaledIcon(
    painter: Painter,
    contentDescription: String?,
    tint: Color,
    modifier: Modifier = Modifier,
    iconScale: Float = 0.5f, // % of the available square inside the button
    minIconDp: Dp = 18.dp, // lower clamp for tiny buttons
    maxIconDp: Dp = 56.dp, // upper clamp for very large buttons
) {
    BoxWithConstraints(
        modifier =
            modifier
                .fillMaxHeight() // follow button height
                .aspectRatio(1f),
        // keep it square so sizing is predictable
        contentAlignment = Alignment.Center,
    ) {
        val side = if (maxWidth < maxHeight) maxWidth else maxHeight
        val iconSize = (side * iconScale).coerceIn(minIconDp, maxIconDp)

        Icon(
            modifier = Modifier.size(iconSize),
            painter = painter,
            contentDescription = contentDescription,
            tint = tint,
        )
    }
}
