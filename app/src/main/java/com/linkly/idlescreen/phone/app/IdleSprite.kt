package com.linkly.idlescreen.phone.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.linkly.idlescreen.phone.plugin.PluginManager
import kotlinx.coroutines.delay
import java.util.Random
import kotlin.math.sqrt


// Single wandering sprite implementation; used by IdleSpriteLayer
@Composable
private fun IdleSprite(
    spritePath: String,
    spriteSizeDp: Float,
    delayMs: Long,
    seed: Int
) {
    val rand = remember(seed) { Random(seed.toLong()) }

    var x by remember(seed) { mutableStateOf(rand.nextFloat()) }
    var y by remember(seed) { mutableStateOf(rand.nextFloat()) }

    var targetX by remember(seed) { mutableStateOf(rand.nextFloat()) }
    var targetY by remember(seed) { mutableStateOf(rand.nextFloat()) }

    val speed = remember(seed) { 0.003f + rand.nextFloat() * 0.004f }

    LaunchedEffect(seed) {
        while (true) {
            val dx = targetX - x
            val dy = targetY - y
            val dist = sqrt(dx * dx + dy * dy)

            if (dist < 0.005f) {
                targetX = rand.nextFloat()
                targetY = rand.nextFloat()
            } else {
                val step = speed.coerceAtMost(dist)
                x += (dx / dist) * step
                y += (dy / dist) * step
            }

            delay(delayMs.coerceAtLeast(16L))
        }
    }

    // Let sprites roam the full screen: normalised [0,1] -> full width/height
    val clampedX = x.coerceIn(0f, 1f)
    val clampedY = y.coerceIn(0f, 1f)

    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(
                    x = (clampedX * 360f).dp,
                    y = (clampedY * 640f).dp
                )
        ) {
            SimpleSquareImage(
                path = spritePath,
                size = spriteSizeDp.dp
            )
        }
    }
}

@Composable
fun IdleSpriteLayer(
    asset: (String?) -> String?,
    isActive: Boolean,
    spriteAssetPath: String,
    spriteSizeDp: Float,
    delay: Long,
    spriteCount: Int = 1,
    seedOffset: Int = 0
) {
    if (!isActive || spriteCount <= 0) return

    val spritePath = asset(spriteAssetPath) ?: return

    Box(Modifier.fillMaxSize()) {
        repeat(spriteCount) { index ->
            key("sprite_${seedOffset + index}") {
                IdleSprite(
                    spritePath = spritePath,
                    spriteSizeDp = spriteSizeDp,
                    delayMs = delay,
                    seed = seedOffset + index + 1
                )
            }
        }
    }
}

/**
 * High-level helper that reads all active sprite configs from PluginManager and
 * renders wandering sprites across the idle screen.
 *
 * Placing this here keeps all sprite behaviour in one place; IdleRenderer just
 * delegates by passing its asset resolver and whether sprites should be active.
 */
@Composable
fun RenderIdleSprites(
    asset: (String?) -> String?,
    isLauncherOpen: Boolean
) {
    val spriteConfigs = PluginManager.getSpriteConfigs()
    if (spriteConfigs.isEmpty()) return

    var offset = 0
    spriteConfigs.forEach { cfg ->
        val count = cfg.count.coerceAtLeast(0)
        if (count > 0) {
            IdleSpriteLayer(
                asset = asset,
                isActive = !isLauncherOpen,
                spriteAssetPath = cfg.icon,
                spriteSizeDp = 48f,
                delay = 30L,
                spriteCount = count,
                seedOffset = offset
            )
            offset += count
        }
    }
}
