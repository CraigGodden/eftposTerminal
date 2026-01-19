package com.linkly.idlescreen.phone.app

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun StatusBarBanner(
    theme: IdleScreenLayout,
    banner: StatusBarBanner,
    asset: (String?) -> String?,
    dispatch: (Action?) -> Unit,
) {
    val resolved = asset(banner.file) ?: return

    val cs = when (banner.contentScale.uppercase()) {
        "CROP"        -> androidx.compose.ui.layout.ContentScale.Crop
        "FILL_WIDTH"  -> androidx.compose.ui.layout.ContentScale.FillWidth
        "FILL_HEIGHT" -> androidx.compose.ui.layout.ContentScale.FillHeight
        "FILL_BOUNDS" -> androidx.compose.ui.layout.ContentScale.FillBounds
        else           -> androidx.compose.ui.layout.ContentScale.Fit
    }

    // Read banner height from theme.style.banner.heightDp; 0 means "auto/intrinsic".
    val bannerHeightDp = theme.style.banner?.heightDp ?: 0
    val hasExplicitHeight = bannerHeightDp > 0

    val boxModifierBase = Modifier
        .fillMaxWidth()
        .let { m -> if (hasExplicitHeight) m.height(bannerHeightDp.dp) else m }
        .padding(bottom = 4.dp)
        .let { base ->
            if (banner.clickable && banner.action != null) {
                base.clickable { dispatch(banner.action) }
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
        coil.compose.AsyncImage(
            model = resolved,
            contentDescription = null,
            modifier = imageModifier,
            contentScale = cs
        )
    }
}
