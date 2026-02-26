package com.linkly.idlescreen.phone.app

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.layout.ContentScale
import com.linkly.idlescreen.phone.plugin.BaseModule.Companion.LocalTheme
import com.linkly.idlescreen.phone.plugin.PluginManager

@Composable
fun StatusBarBanner(
    ignoreMenuButton: Boolean = false,
) {
    val theme = LocalTheme.current
    val banner = theme.style.banner ?: return
    val bannerName = theme.style.banner.bannerName
    if (bannerName.isBlank()) return
    val resolved = asset(bannerName) ?: return

    //val menuButtonPosition = theme.style.statusBar.menuButtonPosition
    val menuButtonPosition =
        if (!ignoreMenuButton)
            theme.style.statusBar.menuButtonPosition
        else{
            MenuIconPosition.RIGHT_OF_TIME
        }

    val cs = when (banner.contentScale.uppercase()) {
        "CROP"        -> ContentScale.Crop
        "FILL_WIDTH"  -> ContentScale.FillWidth
        "FILL_HEIGHT" -> ContentScale.FillHeight
        "FILL_BOUNDS" -> ContentScale.FillBounds
        else           -> ContentScale.Fit
    }

    // Read banner height from theme.style.banner.heightDp; 0 means "auto/intrinsic".
    val bannerHeightDp = theme.style.banner.heightDp

    val hasExplicitHeight = bannerHeightDp > 0

    val boxModifierBase = Modifier
        .fillMaxWidth()
        .let { m -> if (hasExplicitHeight) m.height(bannerHeightDp.dp) else m }
        .padding(bottom = 0.dp)
        .let { base ->
            if (banner.clickable && banner.action != null) {
                base.clickable { PluginManager.dispatch(banner.action) }
            } else base
        }

    Box(
        modifier = boxModifierBase,
        contentAlignment = Alignment.Center
    ) {
        val imageModifier = if (hasExplicitHeight) {
            Modifier.fillMaxSize()
        } else {
            // No explicit height: fill width and let height be intrinsic
            Modifier.fillMaxWidth()
        }

        if (menuButtonPosition == MenuIconPosition.RIGHT_OF_BANNER) {
            // Banner image with menu button to the right
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                coil.compose.AsyncImage(
                    model = resolved,
                    contentDescription = null,
                    modifier = imageModifier.weight(1f),
                    contentScale = cs
                )

                StatusBarMenuButton()
            }
        } else {
            // Original centered banner behavior
            coil.compose.AsyncImage(
                model = resolved,
                contentDescription = null,
                modifier = imageModifier,
                contentScale = cs
            )
        }
    }
}



