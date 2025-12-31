package com.linkly.idlescreen.phone.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import kotlinx.coroutines.delay

/**
 * Minimal idle sprite that wanders around the idle screen.
 * It is intentionally self-contained and only needs an asset resolver.
 */
@Composable
fun IdleSpriteLayer(
    asset: (String?) -> String?,
    isActive: Boolean,
    spriteAssetPath: String = "icons/ant.gif",
    spriteSizeDp: Float = 48f,
    delay: Long = 30L
) {
    if (!isActive) return

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val density = LocalDensity.current
        val maxWidthPx = with(density) { maxWidth.toPx() }
        val maxHeightPx = with(density) { maxHeight.toPx() }

        // Sprite state: position (px) and simple velocity (px per tick)
        var x by remember { mutableStateOf(maxWidthPx / 3f) }
        var y by remember { mutableStateOf(maxHeightPx / 3f) }
        var dx by remember { mutableStateOf(3f) }
        var dy by remember { mutableStateOf(2f) }

        val spriteSizePx = with(density) { spriteSizeDp.dp.toPx() }

        LaunchedEffect(maxWidthPx, maxHeightPx, spriteSizePx) {
            while (true) {
                delay(delay)

                var newX = x + dx
                var newY = y + dy
                var newDx = dx
                var newDy = dy

                // Bounce on horizontal edges
                if (newX < 0f || newX + spriteSizePx > maxWidthPx) {
                    newDx = -newDx
                    newX = newX.coerceIn(0f, maxWidthPx - spriteSizePx)
                }

                // Bounce on vertical edges
                if (newY < 0f || newY + spriteSizePx > maxHeightPx) {
                    newDy = -newDy
                    newY = newY.coerceIn(0f, maxHeightPx - spriteSizePx)
                }

                // Occasionally perturb direction slightly to avoid a perfect loop
                if ((0..1000).random() < 5) {
                    newDx += listOf(-1f, 0f, 1f).random()
                    newDy += listOf(-1f, 0f, 1f).random()
                }

                x = newX
                y = newY
                dx = newDx
                dy = newDy
            }
        }

        val imgPath = asset(spriteAssetPath)

        if (imgPath != null) {
            val xDp = with(density) { x.toDp() }
            val yDp = with(density) { y.toDp() }
            val sizeDpVal = spriteSizeDp.dp

            Box(modifier = Modifier.fillMaxSize()) {
                AsyncImage(
                    model = imgPath,
                    contentDescription = "Idle sprite",
                    modifier = Modifier
                        .offset(x = xDp, y = yDp)
                        .size(sizeDpVal),
                    contentScale = ContentScale.Fit
                )
            }
        }
    }
}

