@file:Suppress("FunctionName")

package com.linkly.idlescreen.phone.modules.purchase.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

@Composable
fun IconOnSurface(
    iconImage: ImageVector,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    surfaceColor: Color = MaterialTheme.colorScheme.surface,
    iconColor: Color? = null,
    onClick: () -> Unit = {},
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(8.dp),
        color = surfaceColor,
        modifier = modifier.size(40.dp),
    ) {
        Icon(
            imageVector = iconImage,
            contentDescription = contentDescription,
            tint = iconColor ?: LocalContentColor.current,
            modifier = modifier.padding(8.dp),
        )
    }
}
