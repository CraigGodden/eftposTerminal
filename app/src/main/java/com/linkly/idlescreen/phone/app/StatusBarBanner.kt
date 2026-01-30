package com.linkly.idlescreen.phone.app

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun StatusBarBanner(
    theme: IdleScreenLayout,
    banner: StatusBarBanner,
    asset: (String?) -> String?,
    dispatch: (Action?) -> Unit,
) {
    val resolved = asset(banner.file) ?: return

    val menuButtonPosition = theme.style.statusBar.menuButtonPosition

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
        .padding(bottom = 0.dp)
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

                // Reuse existing menu button composable if available; otherwise, draw nothing.
                val mb = theme.style.buttons?.menuButton
                if (mb != null) {
//                    Spacer(Modifier.width(4.dp))

                    val menuIconPath = asset(mb.icon)
                    if (menuIconPath != null) {
                        val buttonSize = mb.iconSizeDp.dp + (mb.paddingDp.dp * 2)
                        Box(
                            modifier = Modifier
                                .size(buttonSize)
                                .clip(RoundedCornerShape(mb.cornerRadiusDp.dp))
                                .clickable {
                                    dispatch(
                                        Action(
                                            type = ActionType.OPEN_APP_LAUNCHER,
                                            reason = "menuFromBanner",
                                        )
                                    )
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            coil.compose.AsyncImage(
                                model = menuIconPath,
                                contentDescription = null,
                                modifier = Modifier.size(mb.iconSizeDp.dp),
                                contentScale = androidx.compose.ui.layout.ContentScale.Fit
                            )
                        }
                    }
                }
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
