package com.linkly.idlescreen.phone.app

import com.linkly.idlescreen.phone.R
import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shape
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.linkly.idlescreen.phone.components.resolveThemeColor
import com.linkly.idlescreen.phone.components.toCompose
import com.linkly.idlescreen.phone.components.toColor
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.ParagraphStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle


import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.TextUnit
import androidx.core.graphics.createBitmap
import com.linkly.idlescreen.phone.plugin.PluginManager
import com.linkly.idlescreen.phone.plugin.PluginManager.payCfg
import kotlin.text.toFloat
import kotlin.text.toInt

import androidx.compose.ui.text.TextStyle as ComposeTextStyle
import androidx.compose.ui.text.font.FontWeight as ComposeFontWeight

fun String.debugCodePoints(tag: String) {
    val cps = this.codePoints().toArray()
    android.util.Log.d(tag, cps.joinToString(" ") { "U+%04X".format(it) } + " value=[$this]")
}

fun getButtonModifier(padding: Dp = 8.dp, cornerRadius: Dp = 12.dp): Modifier = Modifier
    .background(
        brush = Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.25f),
                Color.White.copy(alpha = 0.05f)
            )
        )
    )
    .border(
        1.dp,
        Color.White.copy(alpha = 0.35f),
        RoundedCornerShape(cornerRadius)
    )
    .padding(horizontal = padding, vertical = padding)
    .shadow(
        elevation = 8.dp,
      //  shape = RoundedCornerShape(24.dp),
        clip = false
    )


@Composable
fun SimpleSquareImage(
    path: String?,
    size: Dp,
    contentScale: ContentScale = ContentScale.Fit,
    clipShape: Shape? = null,
    iconModifier: Modifier = Modifier
) {
    if (path.isNullOrBlank()) return

    val base = iconModifier.size(size)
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
    textStyle: TextStyle?,
    textBelowIcon: Boolean = false,
    badgeDotCount: Int? = null,
    dotStyle: BadgeDotStyle? = null,
    theme: IdleScreenLayout,
    iconModifier: Modifier? = null
) {
    val hasIcon = iconPath != null
    val hasText = !text.isNullOrBlank()

    if (!hasIcon && !hasText) return

    val effectiveTextStyle = textStyle ?: getDefaultTextStyle()

    val iconWithBadge: @Composable () -> Unit = {
        Box(contentAlignment = Alignment.TopEnd,
            modifier = iconModifier ?: Modifier
        ) {
//        Box(
//            contentAlignment = Alignment.TopEnd,
//            modifier = Modifier
//                //.clip(RoundedCornerShape(5.dp))
//                .background(
//                    brush = Brush.linearGradient(
//                        colors = listOf(
//                            Color.White.copy(alpha = 0.25f),
//                            Color.White.copy(alpha = 0.05f)
//                        )
//                    )
//                )
//                .border(
//                    1.dp,
//                    Color.White.copy(alpha = 0.35f),
//                    RoundedCornerShape(12.dp)
//                )
//                .padding(horizontal = 8.dp, vertical = 8.dp)
//
//            ) {
            SimpleIconOrEmoji(iconValue = iconPath, size = iconSize)

            val count = badgeDotCount ?: 0
            if (count > 0) {
                BadgeDotStyled(
                    text = count.toString(),
                    style = dotStyle,
                    theme = theme,
                )
            }
        }
    }

    if (!textBelowIcon) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (hasIcon) {
                iconWithBadge()
            }
            if (hasText) {
                ThemedText(
                    text = text!!,
                    style = effectiveTextStyle,
                    theme = theme,
                )
            }
        }
    } else {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top,
            modifier = Modifier.wrapContentHeight()
        ) {
            if (hasIcon) {
                iconWithBadge()
            }
            if (hasText) {
                ThemedText(
                    text = text,
                    style = effectiveTextStyle,
                    theme = theme,
                    // Keep line height tight like before
                    maxLines = Int.MAX_VALUE,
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
    style: BadgeDotStyle? = null,
    theme: IdleScreenLayout,
    modifier: Modifier = Modifier
) {
    val bgRaw = style?.background
    val textRaw = style?.textColor

    val bgColor = bgRaw?.let { raw -> theme.resolveThemeColor(raw) } ?: Color.Red
    val textColor = textRaw?.let { raw -> theme.resolveThemeColor(raw) } ?: Color.White

    val size = style?.sizeDp?.dp ?: 18.dp
    val fontSizeSp = parseSpToInt(style?.fontSize, 9).sp

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size / 2))
            .background(bgColor)
            .offset(y = (-12).dp, x = 0.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = textColor,
            fontSize = fontSizeSp,
            fontWeight = style?.fontWeight?.toCompose() ?: FontWeight.Bold,
            modifier = Modifier.offset(
                x = -1.dp,
                y = 7.5.dp
            ),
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
        }
        else {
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
    if (relPath.isBlank())
        return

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

// ----- Base Call that actually draws

@SuppressLint("UnusedBoxWithConstraintsScope")
@Composable
fun AutoShrinkText(
    text: String,
    baseFontSizeSp: Int,
    minFontSize: Int,
    color: Color,
    fontWeight: FontWeight,
    textAlign: TextAlign? = null,
    textDecoration: androidx.compose.ui.text.style.TextDecoration? = null,
    modifier: Modifier = Modifier,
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
                    if (result.didOverflowWidth && currentSize > minFontSize) {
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

/**
 * Auto-shrinking text that derives its styling from an IdleLayout TextStyle
 * and the active theme. This keeps font weight, color, and decorations in
 * sync with ThemedText while allowing the font size to shrink down until it
 * fits on one line.
 */
@Composable
fun AutoShrinkText(
    text: String,
    style: TextStyle,
    theme: IdleScreenLayout,
    modifier: Modifier = Modifier,
    textAlign: TextAlign? = null,
    overrideFontSizeSp: String? = null,
    overrideColor: String? = null,
    ) {

        val color: Color = resolveTextColor(
            baseColorRef = style.color,
            baseAlpha = style.alpha.toFloat(),
            overrideColorRef = overrideColor,
            resolveColorRef = { raw -> theme.resolveThemeColor(raw) }
        )
        val fontSizeSp = resolveFontSizeSp(
            baseFontSizeRef = style.fontSize,
            overrideFontSizeRef = overrideFontSizeSp,
            defaultSp = 14
        )
        val decoration = resolveTextDecoration(
            underline = style.underline,
            strikethrough = style.strikethrough
        )

        AutoShrinkText(
            text = text,
            baseFontSizeSp = fontSizeSp.value.toInt(),
            minFontSize = 8,
            color = color,
            fontWeight = style.fontWeight.toCompose(),
            textAlign = textAlign,
            textDecoration = decoration,
            modifier = modifier,
        )
}

@SuppressLint("UnusedBoxWithConstraintsScope")
@Composable
fun BadgeIconGrid(
    badges: List<AppLineBadge>,
    iconSize: Dp,
    asset: (String?) -> String?,
    dispatch: (Action?) -> Unit,
    idleTextStyle: TextStyle? = null,
    theme: IdleScreenLayout,
    // Base theme dot style; each badge can override pieces of this.
    themeDotStyle: BadgeDotStyle? = null,
) {

    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val maxWidthDp = maxWidth
        val gap = 8.dp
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
                    rowBadges.forEach { badge ->
                        val clickableModifier = if (badge.onClick != null) {
                            Modifier
                                .weight(1f)
                                .wrapContentHeight()
                                .clickable {
                                    dispatch(badge.onClick)
                                }
                        } else {
                            Modifier
                                .weight(1f)
                                .wrapContentHeight()
                        }

                        val rawIcon = badge.icon
                        val iconValue =
                            if (rawIcon.contains('/') || rawIcon.contains('.')) {
                                asset(rawIcon) ?: rawIcon
                            } else {
                                rawIcon
                            }

                        val hasText = badge.text.isNotBlank()
                        val override = badge.badgeDotStyleOverride

                        // Merge themeDotStyle and override at the data level; colors are resolved at draw time.
                        val effectiveDot = BadgeDotStyle(
                            background = override?.background ?: themeDotStyle?.background,
                            textColor = override?.textColor ?: themeDotStyle?.textColor,
                            sizeDp = override?.sizeDp ?: themeDotStyle?.sizeDp,
                            fontSize = override?.fontSize ?: themeDotStyle?.fontSize,
                            fontWeight = override?.fontWeight ?: themeDotStyle?.fontWeight,
                        )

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
                                badgeDotCount = badge.badgeDotValue,
                                dotStyle = effectiveDot,
                                theme = theme,
                            )
                        }
                    }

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
    iconModifier: Modifier = Modifier,
) {
    if (iconValue.isNullOrBlank()) return

    val baseModifier = iconModifier.size(size)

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
            modifier = baseModifier,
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

/**
 * Generic helper to generate a QR code bitmap from arbitrary text/URL.
 * Can be reused by modules and RenderType.QR_CODE.
 */
fun generateQrBitmap(text: String, sizePx: Int = 512): Bitmap? {
    return try {
        val hints = mapOf(EncodeHintType.MARGIN to 1)
        val bitMatrix = QRCodeWriter().encode(text, BarcodeFormat.QR_CODE, sizePx, sizePx, hints)
        val width = bitMatrix.width
        val height = bitMatrix.height
        val bmp = createBitmap(width, height)
        for (x in 0 until width) {
            for (y in 0 until height) {
                bmp.setPixel(
                    x,
                    y,
                    if (bitMatrix[x, y]) android.graphics.Color.BLACK else android.graphics.Color.WHITE
                )
            }
        }
        bmp
    } catch (e: Exception) {
        null
    }
}

@Composable
fun CenteredSquareImageBox(
    bitmap: ImageBitmap,
    size: Dp,
    contentDescription: String? = null,
) {
    Box(
        modifier = Modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        androidx.compose.foundation.Image(
            bitmap = bitmap,
            contentDescription = contentDescription,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Fit,
        )
    }
}

/**
 * High-level composable to render a QR code for a given URL/text.
 * Handles bitmap generation and draws it centered in a square of [size].
 *
 * If [inline] is true, this just draws the square box and lets the parent
 * decide positioning. When [inline] is false, [horizontalAlignment] can
 * optionally be used by the caller to wrap this in a Row as needed.
 */
@Composable
fun QRCode(
    url: String?,
    size: Dp,
    contentDescription: String? = null,
    sizePx: Int = 512,
    inline: Boolean = true,
) {
    val text = url?.trim().orEmpty()
    if (text.isEmpty()) return

    val qrBitmap = remember(text, sizePx) {
        generateQrBitmap(text, sizePx = sizePx)
    }

    if (qrBitmap != null) {
        // For now, QRCode itself just draws the box; alignment is handled by callers
        // (e.g. WidgetGrid/RenderType.QR_CODE) so it can participate in rows/flows.
        CenteredSquareImageBox(
            bitmap = qrBitmap.asImageBitmap(),
            size = size,
            contentDescription = contentDescription,
        )
    }
}

/**
 * Convenience helper that centers a QR code within the available width.
 * This wraps [QRCode] in a full-width Row with centered horizontal arrangement.
 */
@Composable
fun CenteredQRCode(
    url: String?,
    size: Dp,
    contentDescription: String? = null,
    sizePx: Int = 512,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        QRCode(
            url = url,
            size = size,
            contentDescription = contentDescription,
            sizePx = sizePx,
            inline = false,
        )
    }
}

/**
 * Render text using an IdleLayout TextStyle plus theme color resolution.
 * This centralizes how fontSize, weight, color, letterSpacing, lineHeight and
 * decorations are applied so widgets, status bar, launch bar, etc. stay consistent.
 */
//
//@Composable
//fun ThemedText(
//    text: String,
//    style: TextStyle,
//    theme: IdleScreenLayout,
//    modifier: Modifier = Modifier,
//    textAlign: TextAlign? = null,
//    maxLines: Int = Int.MAX_VALUE,
//    softWrap: Boolean = true,
//    overflow: TextOverflow = TextOverflow.Clip,
//    overrideFontSizeSp: String? = null,
//    overrideColor: String? = null,
//    overrideFamily: String? = null,
//
//) {
//    val color: Color = resolveTextColor(
//        baseColorRef = style.color,
//        baseAlpha = style.alpha.toFloat(),
//        overrideColorRef = overrideColor,
//        resolveColorRef = { raw -> theme.resolveThemeColor(raw) }
//    )
//    val composeFamily = resolveFontFamily(style.fontFamily, overrideFamily)
//    val decoration = resolveTextDecoration(
//        underline = style.underline,
//        strikethrough = style.strikethrough
//    )
//    val fontSizeSp = resolveFontSizeSp(
//        baseFontSizeRef = style.fontSize,
//        overrideFontSizeRef = overrideFontSizeSp,
//        defaultSp = 14
//    )
//    val letterSpacingSp = parseSpToDouble(style.letterSpacing ?: "0sp", 0.0).sp
//    val lineHeightSp =
//        style.lineHeight?.takeIf { it.isNotBlank() }?.let { parseSpToInt(it, fontSizeSp.value.toInt()).sp }
//            ?: androidx.compose.ui.unit.TextUnit.Unspecified
//
//    Text(
//        text = text,
//        modifier = modifier,
//        color = color,
//        fontSize = fontSizeSp,
//        fontWeight = style.fontWeight.toCompose(),
//        fontFamily = composeFamily,
//        letterSpacing = letterSpacingSp,
//        lineHeight = lineHeightSp,
//        textAlign = textAlign,
//        textDecoration = decoration,
//        maxLines = maxLines,
//        softWrap = softWrap,
//        overflow = overflow
//    )
//}
//
//@Composable
//fun ThemedText(
//    text: AnnotatedString,
//    style: TextStyle,
//    theme: IdleScreenLayout,
//    modifier: Modifier = Modifier,
//    textAlign: TextAlign? = null,
//    maxLines: Int = Int.MAX_VALUE,
//    softWrap: Boolean = true,
//    overflow: TextOverflow = TextOverflow.Clip,
//    overrideFontSizeSp: String? = null,
//    overrideColor: String? = null,
//    overrideFamily: String? = null,
//
//    ) {
//    val color: Color = resolveTextColor(
//        baseColorRef = style.color,
//        baseAlpha = style.alpha.toFloat(),
//        overrideColorRef = overrideColor,
//        resolveColorRef = { raw -> theme.resolveThemeColor(raw) }
//    )
//    val composeFamily = resolveFontFamily(style.fontFamily, overrideFamily)
//    val decoration = resolveTextDecoration(
//        underline = style.underline,
//        strikethrough = style.strikethrough
//    )
//    val fontSizeSp = resolveFontSizeSp(
//        baseFontSizeRef = style.fontSize,
//        overrideFontSizeRef = overrideFontSizeSp,
//        defaultSp = 14
//    )
//    val letterSpacingSp = parseSpToDouble(style.letterSpacing ?: "0sp", 0.0).sp
//    val lineHeightSp =
//        style.lineHeight?.takeIf { it.isNotBlank() }?.let { parseSpToInt(it, fontSizeSp.value.toInt()).sp }
//            ?: androidx.compose.ui.unit.TextUnit.Unspecified
//
//    Text(
//        text = text,
//        modifier = modifier,
//        color = color,
//        fontSize = fontSizeSp,
//        fontWeight = style.fontWeight.toCompose(),
//        fontFamily = composeFamily,
//        letterSpacing = letterSpacingSp,
//        lineHeight = lineHeightSp,
//        textAlign = textAlign,
//        textDecoration = decoration,
//        maxLines = maxLines,
//        softWrap = softWrap,
//        overflow = overflow
//    )
//}
//

data class ResolvedTextStyle(
    val color: Color,
    val fontSize: androidx.compose.ui.unit.TextUnit,
    val fontWeight: androidx.compose.ui.text.font.FontWeight,
    val fontFamily: androidx.compose.ui.text.font.FontFamily,
    val letterSpacing: androidx.compose.ui.unit.TextUnit,
    val lineHeight: androidx.compose.ui.unit.TextUnit,
    val decoration: androidx.compose.ui.text.style.TextDecoration,
)

fun resolveComposeTextStyle(
    style: TextStyle,
    theme: IdleScreenLayout,
    overrideFontSizeSp: String? = null,
    overrideColor: String? = null,
    overrideFamily: String? = null,
): ResolvedTextStyle {
    val color: Color = resolveTextColor(
        baseColorRef = style.color,
        baseAlpha = style.alpha.toFloat(),
        overrideColorRef = overrideColor,
        resolveColorRef = { raw -> theme.resolveThemeColor(raw) }
    )

    val fontSize = resolveFontSizeSp(
        baseFontSizeRef = style.fontSize,
        overrideFontSizeRef = overrideFontSizeSp,
        defaultSp = 14
    )

    val letterSpacing = parseSpToDouble(style.letterSpacing ?: "0sp", 0.0).sp

    val lineHeight =
        style.lineHeight
            ?.takeIf { it.isNotBlank() }
            ?.let { parseSpToInt(it, fontSize.value.toInt()).sp }
            ?: androidx.compose.ui.unit.TextUnit.Unspecified

    return ResolvedTextStyle(
        color = color,
        fontSize = fontSize,
        fontWeight = style.fontWeight.toCompose(),
        fontFamily = resolveFontFamily(style.fontFamily, overrideFamily),
        letterSpacing = letterSpacing,
        lineHeight = lineHeight,
        decoration = resolveTextDecoration(style.underline, style.strikethrough),
    )
}


@Composable
fun ThemedText(
    text: AnnotatedString,
    style: TextStyle,
    theme: IdleScreenLayout,
    modifier: Modifier = Modifier,
    textAlign: TextAlign? = null,
    maxLines: Int = Int.MAX_VALUE,
    softWrap: Boolean = true,
    overflow: TextOverflow = TextOverflow.Clip,
    overrideFontSizeSp: String? = null,
    overrideColor: String? = null,
    overrideFamily: String? = null,
) {
    val rs = resolveComposeTextStyle(
        style = style,
        theme = theme,
        overrideFontSizeSp = overrideFontSizeSp,
        overrideColor = overrideColor,
        overrideFamily = overrideFamily,
    )

    Text(
        text = text,
        modifier = modifier,
        color = rs.color,
        fontSize = rs.fontSize,
        fontWeight = rs.fontWeight,
        fontFamily = rs.fontFamily,
        letterSpacing = rs.letterSpacing,
        lineHeight = rs.lineHeight,
        textAlign = textAlign,
        textDecoration = rs.decoration,
        maxLines = maxLines,
        softWrap = softWrap,
        overflow = overflow
    )
}

@Composable
fun ThemedText(
    text: String,
    style: TextStyle,
    theme: IdleScreenLayout,
    modifier: Modifier = Modifier,
    textAlign: TextAlign? = null,
    maxLines: Int = Int.MAX_VALUE,
    softWrap: Boolean = true,
    overflow: TextOverflow = TextOverflow.Clip,
    overrideFontSizeSp: String? = null,
    overrideColor: String? = null,
    overrideFamily: String? = null,
    ) {
        val rs = resolveComposeTextStyle(
            style = style,
            theme = theme,
            overrideFontSizeSp = overrideFontSizeSp,
            overrideColor = overrideColor,
            overrideFamily = overrideFamily,
        )

        Text(
            text = text,
            modifier = modifier,
            color = rs.color,
            fontSize = rs.fontSize,
            fontWeight = rs.fontWeight,
            fontFamily = rs.fontFamily,
            letterSpacing = rs.letterSpacing,
            lineHeight = rs.lineHeight,
            textAlign = textAlign,
            textDecoration = rs.decoration,
            maxLines = maxLines,
            softWrap = softWrap,
            overflow = overflow
        )
}

@Composable
fun ThemedDivider(
    thickness: Dp = 1.dp,
    color: String? = null,
    startInset: Dp = 0.dp,
    endInset: Dp = 0.dp,
    paddingTopDp: Dp = 0.dp,
    paddingBottomDp: Dp = 0.dp,
    theme: IdleScreenLayout,
) {
    val paddingValues = PaddingValues(
        start = startInset,
        end = endInset,
        top = paddingTopDp,
        bottom = paddingBottomDp
    )
    val dc = color ?: "white"
    val color: Color = theme.resolveThemeColor(dc)
        ?: dc.toColor()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(paddingValues)
    ) {
        HorizontalDivider(
            Modifier
                .fillMaxWidth()
                .height(thickness),
            thickness,
            color
        )
    }
}

fun resolveTextDecoration(
    underline: Boolean,
    strikethrough: Boolean
): TextDecoration =
    when {
        underline && strikethrough ->
            TextDecoration.combine(
                listOf(
                    TextDecoration.Underline,
                    TextDecoration.LineThrough,
                )
            )
        underline     -> TextDecoration.Underline
        strikethrough -> TextDecoration.LineThrough
        else          -> TextDecoration.None
    }
private fun resolveTextColor(
    baseColorRef: String?,
    baseAlpha: Float,
    overrideColorRef: String? = null,
    resolveColorRef: (String) -> Color?
): Color {
    val baseColor =
        (baseColorRef
            ?.let { resolveColorRef(it) ?: it.toColor() }
            ?: Color.Unspecified
                ).copy(alpha = baseAlpha)

    val overrideColor =
        overrideColorRef
            ?.let { resolveColorRef(it) ?: it.toColor() }

    return overrideColor ?: baseColor
}
fun resolveFontSizeSp(
    baseFontSizeRef: String?,
    overrideFontSizeRef: String? = null,
    defaultSp: Int = 14
): androidx.compose.ui.unit.TextUnit {
    val baseSize = parseSpToInt(baseFontSizeRef, defaultSp)

    val effectiveSize = overrideFontSizeRef
        ?.let { parseSpToInt(it, baseSize) }
        ?: baseSize

    return effectiveSize.sp
}


enum class SupportedFontFamilies {
    system,
    sansSerif,
    serif,
    monospace,
    linkly
}
private val LinklyFontFamily = FontFamily(
    Font(R.font.linklynatux_regular, FontWeight.Normal),
    Font(R.font.linklynatux_black, FontWeight.Black),
)

private fun resolveFontFamily(
    baseFontFamily: String?,
    overrideFontFamily: String?=null
): FontFamily {
    val effective = overrideFontFamily
        ?.takeIf { it.isNotBlank() }
        ?: baseFontFamily

    return when (effective?.lowercase()) {
        null, "system" -> FontFamily.Default
        "sans-serif"  -> FontFamily.SansSerif
        "serif"       -> FontFamily.Serif
        "monospace"   -> FontFamily.Monospace
        "linkly"      -> LinklyFontFamily
        else          -> FontFamily.Default
    }
}


@Composable
fun String?.asComposeTextStyle(
    overrideColor: String? = null,
    overrideFontSizeSp: String? = null,
    overrideFamily: String? = null,
    defaultSp: Int = 14,
    fallback: ComposeTextStyle = MaterialTheme.typography.bodyMedium,

    ): androidx.compose.ui.text.TextStyle {
    val theme = PluginManager.getTheme()

    val resolved= theme?.resolveTextStyle(this)



    return resolved?.toComposeTextStyle(
        theme = theme,
        overrideColor = overrideColor,
        overrideFontSizeSp = overrideFontSizeSp,
        overrideFamily = overrideFamily
    ) ?: fallback
}


