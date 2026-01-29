package com.linkly.idlescreen.phone.app

import android.annotation.SuppressLint
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import kotlin.compareTo
import kotlin.div
import kotlin.text.toInt
import kotlin.times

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
    IconWithText(
        iconPath = iconPath,
        text = text,
        iconSize = iconSize,
        textStyle = textStyle,
        textBelowIcon = false,
        badgeDotCount = null,
    )
}

@Composable
fun IconWithText(
    iconPath: String?,
    text: String?,
    iconSize: Dp,
    textStyle: TextStyle?,
    textBelowIcon: Boolean = false,
    badgeDotCount: Int? = null,
    dotStyle: DotStyle = DotStyle(),
) {
    val hasIcon = iconPath != null
    val hasText = !text.isNullOrBlank()

    if (!hasIcon && !hasText) return

    // Derive safe Compose text styling from our nullable theme TextStyle.
    val resolvedFontSize = parseSpToInt(textStyle?.fontSize, 12).sp
    val resolvedFontWeight = textStyle?.fontWeight?.toCompose() ?: FontWeight.Normal
    val resolvedColor = textStyle?.color?.toColor()?.copy(alpha = (textStyle.alpha).toFloat()) ?: Color.White

    val iconWithBadge: @Composable () -> Unit = {
        Box(contentAlignment = Alignment.TopEnd) {
            // Use iconPath if it’s a real path, or treat it as an emoji
            SimpleIconOrEmoji(iconValue = iconPath, size = iconSize)

            val count = badgeDotCount ?: 0
            if (count > 0) {
                BadgeDotStyled(
                    text = count.toString(),
                    style = dotStyle,
                )
            }
        }
    }

    if (!textBelowIcon) {
        // Icon left, text to the right (row)
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (hasIcon) {
                iconWithBadge()
                if (hasText) {
                    Spacer(Modifier.width(4.dp))
                }
            }
            if (hasText) {
                Text(
                    text = text!!,
                    fontSize = resolvedFontSize,
                    fontWeight = resolvedFontWeight,
                    color = resolvedColor,
                )
            }
        }
    } else {
        // Icon on top, text below (column), icon pinned, text grows downward
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top,
            modifier = Modifier.wrapContentHeight()
        ) {
            if (hasIcon) {
                iconWithBadge()
            }
            if (hasText) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = text!!,
                    fontSize = resolvedFontSize,
                    fontWeight = resolvedFontWeight,
                    color = resolvedColor,
                )
            }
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


@Composable
fun BadgeDotStyled(
    text: String,
    style: DotStyle = DotStyle(),
    modifier: Modifier = Modifier
) {
    val bgColor = style.backgroundColor ?: Color.Red
    val textColor = style.textColor ?: Color.White
    // Tune for ~30dp icon: 18dp dot with ~9sp text works well
    val size = style.sizeDp ?: 18.dp
    val fontSize = style.fontSizeSp?.sp ?: 9.sp

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size / 2))
            .background(bgColor)
            // Nudge the dot up a bit so its center sits nicely over the icon
            .offset(y = (-4).dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = textColor,
            fontSize = fontSize,
            fontWeight = style.fontWeight ?: FontWeight.Bold
        )
    }
}


data class DotStyle(
    val backgroundColor: Color? = null,
    val textColor: Color? = null,
    val fontSizeSp: Int? = null,
    val sizeDp: Dp? = null,
    val fontWeight: FontWeight? = null,
)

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

@SuppressLint("UnusedBoxWithConstraintsScope")
@Composable
fun BadgeIconGrid(
    badges: List<AppLineBadge>,
    iconSize: Dp,
    asset: (String?) -> String?,
    dispatch: (Action?) -> Unit,
    idleTextStyle: TextStyle? = null,
    badgeDotStyle: DotStyle = DotStyle(),
) {
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val maxWidthDp = maxWidth
        val gap = 8.dp
        // Estimate how many badges per row based on iconSize and a rough label width.
        val approxBadgeWidth = iconSize * 2   // icon + label
        val rawPerRow = maxWidthDp / (approxBadgeWidth + gap)
        val maxPerRow = rawPerRow.toInt().coerceAtLeast(1)

        Column(modifier = Modifier.fillMaxWidth()) {
            badges.chunked(maxPerRow).forEachIndexed { rowIndex, rowBadges ->
                if (rowIndex > 0) Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(gap),
                    verticalAlignment = Alignment.Top
                ) {
                    // Real badges: each gets an equal-width slot via weight(1f)
                    rowBadges.forEach { badge ->
                        val clickableModifier = if (badge.onClick != null) {
                            Modifier
                                .weight(1f)
                                .wrapContentHeight()
                                .clickable { dispatch(badge.onClick) }
                        } else {
                            Modifier
                                .weight(1f)
                                .wrapContentHeight()
                        }

                        // Resolve icon: if it looks like a path, run through asset(); otherwise, treat as emoji/text.
                        val rawIcon = badge.icon
                        val iconValue =
                            if (rawIcon.contains('/') || rawIcon.contains('.')) {
                                asset(rawIcon) ?: rawIcon
                            } else {
                                rawIcon
                            }

                        val hasText = badge.text.isNotBlank()

                        Box(
                            modifier = clickableModifier,
                            contentAlignment = Alignment.TopCenter
                        ) {
                            IconWithText(
                                iconPath = iconValue,
                                text = if (hasText) badge.text else null,
                                iconSize = iconSize,
                                textStyle = idleTextStyle,
                                textBelowIcon = true,
                                badgeDotCount =  badge.badgeDotValue,
                                dotStyle = badgeDotStyle,
                            )
                        }
                    }

                    // If the last row has fewer badges than maxPerRow, add empty slots so columns line up.
                    val missing = (maxPerRow - rowBadges.size).coerceAtLeast(0)
                    repeat(missing) {
                        Spacer(
                            modifier = Modifier
                                .weight(1f)
                                .height(0.dp)
                        )
                    }
                }
            }
        }
    }
}


@Composable
fun SimpleIconOrEmoji(
    iconValue: String?,
    size: Dp,
) {
    if (iconValue.isNullOrBlank()) return

    // Heuristic: if it looks like a file path (has a slash or dot), treat as image.
    val looksLikePath = iconValue.contains('/') || iconValue.contains('.')

    if (looksLikePath) {
        // Normal asset icon
        SimpleSquareImage(path = iconValue, size = size)
    } else {
        // Treat as emoji / text icon. Use a font size slightly smaller than the box height
        // so the glyph is large but not clipped.
        val fontSize = (size.value * 0.85f).sp

        Box(
            modifier = Modifier.size(size),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = iconValue,
                fontSize = fontSize,
                color = Color.White,
            )
        }
    }
}
