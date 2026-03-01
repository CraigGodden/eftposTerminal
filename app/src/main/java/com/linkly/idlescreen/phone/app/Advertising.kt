package com.linkly.idlescreen.phone.app

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.linkly.idlescreen.phone.components.toColor
import com.linkly.idlescreen.phone.components.resolveThemeColor
import com.linkly.idlescreen.phone.plugin.BaseModule.Companion.LocalDispatch
import com.linkly.idlescreen.phone.plugin.BaseModule.Companion.LocalTheme
import com.linkly.idlescreen.phone.plugin.PluginManager
import kotlinx.coroutines.delay

@Composable
fun Advertising(
    advertising: AdvertisingPayload,
) {
    val theme = LocalTheme.current
    val style = theme.style.advertising
    val cornerRadius = style.cornerRadiusDp.dp
    val shape = RoundedCornerShape(cornerRadius)

    // Resolve border/background through the theme palette first; this allows
    // advertisingBorder/advertisingBackground to be keys in modes.*.colors.
    val borderColor = style.borderColor
        ?.let { raw -> theme.resolveThemeColor(raw) ?: raw.toColor() }
    val borderWidth = style.borderWidthDp.dp
    val bgColor = style.background
        ?.let { raw -> theme.resolveThemeColor(raw) ?: raw.toColor() }
        ?: Color.Transparent

    var index by remember { mutableStateOf(0) }

    LaunchedEffect(advertising.items) {
        while (advertising.items.isNotEmpty()) {
            val item = advertising.items[index % advertising.items.size]
            val duration = (item.durationMs ?: style.transitionMs.toLong()).coerceAtLeast(500L)
            delay(duration)
            index = (index + 1) % advertising.items.size
        }
    }

    if (advertising.items.isEmpty()) return

    val item = advertising.items[index % advertising.items.size]
    val filePath = asset(item.file)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(shape)
            .let { base ->
                if (borderColor != null && borderWidth > 0.dp) {
                    base.border(borderWidth, borderColor, shape)
                } else base
            }
            .background(bgColor)
    ) {
        val dispatch = LocalDispatch.current
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable {
                    dispatch(advertising.onClick)
                }
        ) {
            when (item.type) {
                AdType.IMAGE -> AsyncImage(
                    model = filePath,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit
                )
                AdType.VIDEO -> Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.25f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "[VIDEO] ${item.file}",
                        color = Color.White,
                        fontSize = 16.sp
                    )
                }
            }
        }
    }
}
