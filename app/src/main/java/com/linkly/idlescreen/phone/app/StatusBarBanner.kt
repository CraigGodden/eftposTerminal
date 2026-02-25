package com.linkly.idlescreen.phone.app

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.layout.ContentScale
import com.linkly.idlescreen.phone.plugin.PluginManager

@Composable
fun StatusBarBanner(
    theme: IdleScreenLayout,
    ignoreMenuButton: Boolean = false,
) {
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

                StatusBarMenuButton(
                    theme = theme,
                )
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



@Composable
fun StatusBarBanner2(
    bannerName: String,
    bannerHeightDp: Int = 0,
    bannerWidthDp: Int = 0,
    drawMenuButton: Boolean = false,
    /** When true, center the banner area horizontally in the available space (excluding the cancel button slot). */
    centerBanner: Boolean = false,
    // menuButtonOnLeft is kept for backwards compatibility but is ignored when drawMenuButton=true;
    // the design requirement is that the cancel button is always on the far right.
    menuButtonOnLeft: Boolean = false,
    contentScale: ContentScale = ContentScale.FillWidth,
    onCancel: () -> Unit = {}
) {
    val resolved = asset(bannerName) ?: return

    val hasExplicitHeight = bannerHeightDp > 0
    val hasExplicitWidth = bannerWidthDp > 0

    val boxModifierBase = Modifier
        .fillMaxWidth()
        .let { m -> if (hasExplicitHeight) m.height(bannerHeightDp.dp) else m }
        .padding(bottom = 0.dp)

    Box(
        modifier = boxModifierBase,
        contentAlignment = Alignment.Center
    ) {
        // Size the actual image.
        val imageModifier = if (hasExplicitHeight) {
            Modifier
                .height(bannerHeightDp.dp)
                .fillMaxWidth()
        } else {
            Modifier.fillMaxSize()
        }

        if (drawMenuButton) {
            // Always keep the cancel button on the FAR RIGHT.
            // Layout: [ bannerArea (fills remaining width) ][ cancelButton ]
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = if (centerBanner) Alignment.Center else Alignment.CenterStart
                ) {
                    val bannerAreaModifier = if (hasExplicitWidth) {
                        Modifier.width(bannerWidthDp.dp).fillMaxHeight()
                    } else {
                        Modifier.fillMaxSize()
                    }

                    Box(
                        modifier = bannerAreaModifier,
                        contentAlignment = Alignment.Center
                    ) {
                        coil.compose.AsyncImage(
                            model = resolved,
                            contentDescription = null,
                            modifier = imageModifier,
                            contentScale = contentScale
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .wrapContentWidth()
                        .fillMaxHeight(),
                    contentAlignment = Alignment.Center
                ) {
                    DrawPayScreenCancelButton(Alignment.Center, onCancel)
                }
            }
        } else {
            // No button: center a fixed-width banner, or fill width.
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = if (centerBanner) Alignment.Center else Alignment.Center
            ) {
                Box(
                    modifier = if (hasExplicitWidth) {
                        Modifier.width(bannerWidthDp.dp).fillMaxHeight()
                    } else {
                        Modifier.fillMaxSize()
                    },
                    contentAlignment = Alignment.Center
                ) {
                    coil.compose.AsyncImage(
                        model = resolved,
                        contentDescription = null,
                        modifier = imageModifier,
                        contentScale = contentScale
                    )
                }
            }
        }
    }
}