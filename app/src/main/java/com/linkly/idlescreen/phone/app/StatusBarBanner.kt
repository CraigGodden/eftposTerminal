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
   // banner: StatusBarBanner,
    asset: (String?) -> String?,
    dispatch: (Action?) -> Unit,
) {
    val banner = theme.style.banner ?: return
    val bannerName = theme.style.banner.bannerName
    if (bannerName.isBlank()) return
    val resolved = asset(bannerName) ?: return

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

                val mb = theme.style.buttons?.menuButton
                if (mb != null) {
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
                            var iVal = mb.icon
                            if (mb.icon?.contains('/') == true || mb.icon?.contains('.') == true) {
                                iVal = asset(mb.icon)
                            }
                            SimpleIconOrEmoji(
                                iconValue = iVal,
                                size = mb.iconSizeDp.dp
                            )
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
