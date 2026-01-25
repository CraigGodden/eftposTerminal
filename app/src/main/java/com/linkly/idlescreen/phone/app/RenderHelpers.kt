package com.linkly.idlescreen.phone.app

import android.annotation.SuppressLint
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle as ComposeTextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.shape.RoundedCornerShape
import com.linkly.idlescreen.phone.components.toCompose
import com.linkly.idlescreen.phone.components.toColor

/**
 * Shared small rendering helpers used across IdleRenderer, StatusBar, WidgetGrid, Toasts, etc.
 */
@Composable
fun SimpleSquareImage(
    path: String?,
    size: Dp,
    contentScale: ContentScale = ContentScale.Fit,
    clipShape: Shape? = null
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
            SimpleSquareImage(iconPath, iconSize)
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
fun IconWithText(
    iconPath: String?,
    text: String?,
    iconSize: Dp,
    textStyle: TextStyle
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (iconPath != null) {
            SimpleSquareImage(iconPath, iconSize)
            if (!text.isNullOrBlank()) {
                Spacer(Modifier.width(4.dp))
            }
        }
        if (!text.isNullOrBlank()) {
            Text(
                text,
                fontSize = textStyle.fontSizeSp.sp,
                fontWeight = textStyle.fontWeight.toCompose(),
                color = textStyle.color.toColor().copy(alpha = textStyle.alpha.toFloat())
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


@SuppressLint("UnusedBoxWithConstraintsScope")
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun IconRowRenderer(
    node: RenderNode,
    asset: (String?) -> String?
) {

    val cfg = node.iconRow ?: return
    val items: List<IconText> = cfg.items.orEmpty()
    if (items.isEmpty()) return

    val hGap = (cfg.horizontalGapDp ?: 6).dp
    val vGap = (cfg.verticalGapDp ?: 4).dp
    val scrollIfOverflow = cfg.scrollIfOverflow ?: false
    val baseSpeedMs = (cfg.scrollSpeedMs ?: 12000).coerceIn(2000, 60000)
    val centerIcons = cfg.center ?: false

    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val maxWidth = maxWidth
        val count = items.size

        val requestedSize = cfg.iconSizeDp
        val baseIconSize: Dp = if ((requestedSize == null || requestedSize == 0) && count > 0) {
            val totalGap = if (count > 1) hGap * (count - 1) else 0.dp
            val candidate = (maxWidth - totalGap) / count
            candidate.coerceIn(12.dp, 64.dp)
        } else {
            (requestedSize ?: 24).dp
        }

        val totalLogosWidth = baseIconSize * count
        val totalGapWidth = if (count > 1) hGap * (count - 1) else 0.dp
        val totalNeeded = totalLogosWidth + totalGapWidth
        val overflow = totalNeeded > maxWidth

        Spacer(Modifier.height(vGap))

        if (overflow && scrollIfOverflow) {
            // Continuous marquee: duplicate the icon row and scroll across one full set.
            val scrollState = rememberScrollState()
            var singleSetWidthPx by remember { mutableStateOf(0) }
            var viewportWidthPx by remember { mutableStateOf(0) }

            LaunchedEffect(singleSetWidthPx, viewportWidthPx, baseSpeedMs) {
                if (singleSetWidthPx == 0 || viewportWidthPx == 0) return@LaunchedEffect
                if (singleSetWidthPx <= viewportWidthPx) return@LaunchedEffect

                val totalScrollDistance = singleSetWidthPx
                while (true) {
                    scrollState.animateScrollTo(
                        value = totalScrollDistance,
                        animationSpec = tween(durationMillis = baseSpeedMs, easing = LinearEasing)
                    )
                    scrollState.scrollTo(0)
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .onSizeChanged { viewportWidthPx = it.width }
            ) {
                Row(
                    modifier = Modifier.horizontalScroll(scrollState),
                    horizontalArrangement = Arrangement.Start,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // First copy: measured for width
                    Row(
                        modifier = Modifier.onSizeChanged { singleSetWidthPx = it.width },
                        horizontalArrangement = Arrangement.Start,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        items.forEachIndexed { index, iconText ->
                            if (index > 0) Spacer(Modifier.width(hGap))
                            SimpleSquareImage(asset(iconText.icon), baseIconSize)
                        }
                    }
                    // Second copy
                    Row(
                        horizontalArrangement = Arrangement.Start,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        items.forEachIndexed { index, iconText ->
                            if (index > 0) Spacer(Modifier.width(hGap))
                            SimpleSquareImage(asset(iconText.icon), baseIconSize)
                        }
                    }
                }
            }
        } else {
            // Simple non-scrolling row of icons. Center them if requested.
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = if (centerIcons) Arrangement.Center else Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.Start,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items.forEachIndexed { index, iconText ->
                        if (index > 0) Spacer(Modifier.width(hGap))
                        SimpleSquareImage(asset(iconText.icon), baseIconSize)
                    }
                }
            }
        }
    }
}

/**
 * Safely render a square image only if the asset actually exists under assets/idle.
 * If [model] is null or the underlying file is missing, nothing is drawn.
 */
@Composable
fun SafeSquareImage(model: String?, size: Dp, contentScale: ContentScale = ContentScale.Fit, clipShape: Shape? = null) {
    if (model == null) return

    // model is of the form "file:///android_asset/idle/relPath"; extract relPath
    val relPath = model.removePrefix("file:///android_asset/idle/")
    if (relPath.isBlank()) return

    // Best-effort existence check using the same relative path structure as assets/idle
    val ctx = LocalContext.current
    val assetManager = ctx.assets
    try {
        assetManager.open("idle/$relPath").close()
    } catch (e: Exception) {
        // Asset not found; skip drawing
        return
    }

    SimpleSquareImage(model, size, contentScale = contentScale, clipShape = clipShape)
}

@SuppressLint("UnusedBoxWithConstraintsScope")
@Composable
fun AutoShrinkText(
    text: String,
    baseFontSizeSp: Int,
    minFontSizeSp: Int,
    color: Color,
    fontWeight: FontWeight,
    textAlign: TextAlign? = null,
    textDecoration: androidx.compose.ui.text.style.TextDecoration? = null,
    modifier: Modifier = Modifier
) {
    var currentSize by remember(text) { mutableStateOf(baseFontSizeSp.toFloat()) }
    var settled    by remember(text) { mutableStateOf(false) }

    BoxWithConstraints(modifier = modifier) {
        val maxWidth = constraints.maxWidth

        if (!settled && maxWidth > 0) {
            Text(
                text = text,
                fontSize = currentSize.sp,
                fontWeight = fontWeight,
                color = color,
                textAlign = textAlign,
                textDecoration = textDecoration,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Clip,
                onTextLayout = { result ->
                    if (result.didOverflowWidth && currentSize > minFontSizeSp) {
                        currentSize -= 1f
                    } else {
                        settled = true
                    }
                }
            )
        } else {
            Text(
                text = text,
                fontSize = currentSize.sp,
                fontWeight = fontWeight,
                color = color,
                textAlign = textAlign,
                textDecoration = textDecoration,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Clip
            )
        }
    }
}
