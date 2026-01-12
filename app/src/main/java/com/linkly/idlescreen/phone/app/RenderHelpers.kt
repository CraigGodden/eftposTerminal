package com.linkly.idlescreen.phone.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import androidx.compose.ui.text.font.FontWeight

/**
 * Shared small rendering helpers used across IdleRenderer, StatusBar, WidgetGrid, Toasts, etc.
 */
@Composable
fun SimpleImage(
    path: String?,
    size: Dp,
    contentScale: ContentScale = ContentScale.Fit,
    clipShape: androidx.compose.ui.graphics.Shape? = null
) {
    if (path == null) return
    val base = Modifier.size(size)
    val modifier = if (clipShape != null) base.clip(clipShape) else base
    AsyncImage(
        model = path,
        contentDescription = null,
        modifier = modifier,
        contentScale = contentScale
    )
}

@Composable
fun IconWithText(iconPath: String?, text: String?, iconSize: Dp) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (iconPath != null) {
            SimpleImage(iconPath, iconSize)
            if (!text.isNullOrBlank()) {
                Spacer(Modifier.width(4.dp))
            }
        }
        if (!text.isNullOrBlank()) {
            Text(
                text,
                color = Color.White,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
fun BadgeDot(text: String) {
    Box(
        modifier = Modifier
            .size(16.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color.Red),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text,
            color = Color.White,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

