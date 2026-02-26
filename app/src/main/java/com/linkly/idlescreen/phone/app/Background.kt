package com.linkly.idlescreen.phone.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.linkly.idlescreen.phone.components.resolveThemeColor
import com.linkly.idlescreen.phone.plugin.BaseModule.Companion.LocalTheme
import com.linkly.idlescreen.phone.plugin.PluginManager

@Composable
 fun Background() {
    Box(Modifier.fillMaxSize()) {
        val theme = LocalTheme.current
        val bgImage = theme.style.background.image
        val bgColor = theme.resolveThemeColor(bgImage)

        // Draw background image
        AsyncImage(
            model = asset(bgImage),
            contentDescription = null,
            modifier = Modifier.fillMaxSize()
        )
        val dim = theme.style.background.dimOverlay.toFloat().coerceIn(0f, 0.85f)
        if (dim > 0f) {
            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = dim)))
        }

        if (theme.style.linkly?.poweredBy?.imageName != null) {
            PoweredByLogo(
                theme =theme
            )
        }
    }
}

