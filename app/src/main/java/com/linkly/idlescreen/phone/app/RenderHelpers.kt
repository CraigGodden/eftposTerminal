package com.linkly.idlescreen.phone.app

import com.linkly.idlescreen.phone.R
import android.annotation.SuppressLint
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.zIndex
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.linkly.idlescreen.phone.components.resolveThemeColor
import com.linkly.idlescreen.phone.components.toCompose
import com.linkly.idlescreen.phone.components.toColor
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.AnnotatedString


import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.style.TextDecoration
import androidx.core.graphics.createBitmap
import com.linkly.idlescreen.phone.plugin.BaseModule.Companion.LocalDispatch
import com.linkly.idlescreen.phone.plugin.BaseModule.Companion.LocalTheme
import com.linkly.idlescreen.phone.plugin.BaseModule.Companion.getLanguageString
import com.linkly.idlescreen.phone.plugin.PluginManager

import androidx.compose.ui.text.TextStyle as ComposeTextStyle


enum class IconTextPosition {
    ABOVE,
    BELOW,
    LEFT,
    RIGHT,
    NONE
}


fun String.debugCodePoints(tag: String) {
    val cps = this.codePoints().toArray()
    android.util.Log.d(tag, cps.joinToString(" ") { "U+%04X".format(it) } + " value=[$this]")
}

@Composable
fun String.lang(): String = getLanguageString(this)



private fun buildButtonModifier(
    padding: Dp = 8.dp,
    paddingHorizontal: Dp = padding,
    paddingVertical: Dp = padding,
    cornerRadius: Dp = 12.dp,
    shape: Shape = RoundedCornerShape(cornerRadius),
    borderWidth: Dp = 1.dp,
    borderColor: Color = Color.White.copy(alpha = 0.35f),
    borderShape: Shape = shape,
    backgroundBrush: Brush? = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.25f),
            Color.White.copy(alpha = 0.05f)
        )
    ),
    backgroundColor: Color? = null,
    elevation: Dp = 8.dp,
    clipToShape: Boolean = false,
): Modifier {
    val base = Modifier
        .let { m ->
            when {
                backgroundBrush != null -> m.background(brush = backgroundBrush, shape = shape)
                backgroundColor != null -> m.background(color = backgroundColor, shape = shape)
                else -> m
            }
        }
        .let { m ->
            if (borderWidth > 0.dp) m.border(borderWidth, borderColor, borderShape) else m
        }
        .padding(horizontal = paddingHorizontal, vertical = paddingVertical)
        .shadow(elevation = elevation, shape = shape, clip = clipToShape)

    return if (clipToShape) base.clip(shape) else base
}

fun getButtonModifier(
    padding: Dp = 8.dp,
    paddingHorizontal: Dp = padding,
    paddingVertical: Dp = padding,
    cornerRadius: Dp = 12.dp,
    shape: Shape = RoundedCornerShape(cornerRadius),
    borderWidth: Dp = 1.dp,
    borderColor: Color = Color.White.copy(alpha = 0.35f),
    borderShape: Shape = shape,
    backgroundBrush: Brush? = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.25f),
            Color.White.copy(alpha = 0.05f)
        )
    ),
    backgroundColor: Color? = null,
    elevation: Dp = 8.dp,
    clipToShape: Boolean = false,
): Modifier = buildButtonModifier(
    padding = padding,
    paddingHorizontal = paddingHorizontal,
    paddingVertical = paddingVertical,
    cornerRadius = cornerRadius,
    shape = shape,
    borderWidth = borderWidth,
    borderColor = borderColor,
    borderShape = borderShape,
    backgroundBrush = backgroundBrush,
    backgroundColor = backgroundColor,
    elevation = elevation,
    clipToShape = clipToShape,
)

fun getButtonModifier(padding: Dp = 8.dp, cornerRadius: Dp = 12.dp): Modifier =
    buildButtonModifier(padding = padding, cornerRadius = cornerRadius)

@Composable
fun SimpleSquareImage(
    path: String?,
    size: Dp,
    contentScale: ContentScale = ContentScale.Fit,
    clipShape: Shape? = null,
    modifier: Modifier = Modifier
) {
    if (path.isNullOrBlank()) return

    val base = modifier.size(size)
    val modifier = if (clipShape != null) base.clip(clipShape) else base

    AsyncImage(
        model = path,
        contentDescription = null,
        modifier = modifier,
        contentScale = contentScale
    )
}

@Composable
fun IconWithBadge(
    modifier: Modifier = Modifier,
    iconPath: String,
    text: String?,
    overlay: String? = null,
    iconSize: Dp,
    textStyle: TextStyle?,
    textPosition: IconTextPosition = IconTextPosition.BELOW,
    badgeDotCount: Int? = null,
    dotStyle: BadgeDotStyle? = null,
) {

    val theme = LocalTheme.current
    SimpleIconOrEmoji(
        iconValue = iconPath,
        iconText = text,
        iconOverlay = overlay,
        size = iconSize,
        modifier = modifier,
        textStyle = textStyle ?: getDefaultTextStyle(),
        textPosition = textPosition,
        )
    val count = badgeDotCount ?: 0
    if (count > 0) {
        BadgeDotStyled(
            text = count.toString(),
            style = dotStyle,
        )
    }
}


@Composable
fun BadgeDotStyled(
    modifier: Modifier = Modifier,
    text: String,
    style: BadgeDotStyle? = null,
) {
    val theme = LocalTheme.current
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
fun IconRowRenderer( node: RenderNode) {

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
                            SimpleIconOrEmoji(
                                iconValue = iconText.icon,
                                size = baseIconSize,
                                iconText = iconText.text,
                                iconOverlay = null,
                            )
                        }
                    }
                    // Second copy
                    Row(
                        horizontalArrangement = Arrangement.Start,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        items.forEachIndexed { index, iconText ->
                            if (index > 0) Spacer(Modifier.width(hGap))
                            SimpleIconOrEmoji(
                                iconValue = iconText.icon,
                                size = baseIconSize,
                                iconText = iconText.text,
                                iconOverlay = null,
                            )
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
                        SimpleIconOrEmoji(
                            iconValue = iconText.icon,
                            size = baseIconSize,
                            iconText = iconText.text,
                        )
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

    SimpleSquareImage(model, size,  clipShape = clipShape)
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
    modifier: Modifier = Modifier,
    textAlign: TextAlign? = null,
    overrideFontSizeSp: String? = null,
    overrideColor: String? = null,
    ) {

        val theme = LocalTheme.current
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
    idleTextStyle: TextStyle? = null,
    textPosition: IconTextPosition = IconTextPosition.BELOW,
    centerRows: Boolean = false,
    // Base theme dot style; each badge can override pieces of this.
    themeDotStyle: BadgeDotStyle? = null,
) {
    val dispatch = LocalDispatch.current
    val theme = LocalTheme.current
    val iconModifier = theme.getButtonModifierFromStyle(
        styleName = theme.style.badgeBar?.buttonStyleRef
    )


    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val maxWidthDp = maxWidth

        val gap = theme.style.badgeBar?.iconGapDp?.dp ?:  4.dp
        var approxBadgeWidth = when (textPosition)
        {
            IconTextPosition.LEFT -> iconSize * 2.5f
            IconTextPosition.RIGHT -> iconSize * 2.5f
            IconTextPosition.ABOVE -> iconSize
            IconTextPosition.BELOW -> iconSize
            else -> 0.dp
        }
        // number of badges with no text?
        val badgesWithNoText = badges.count { it.text == null }
        val adjustedGap = if (badgesWithNoText > 0) gap * 1.5f else gap
        approxBadgeWidth -= adjustedGap

       // val approxBadgeWidth = iconSize + textWidth   // icon + label
        val rawPerRow = maxWidthDp / (approxBadgeWidth + gap)
        val maxPerRow = rawPerRow.toInt().coerceAtLeast(1)

        Column(modifier = Modifier.fillMaxWidth()) {
            badges.chunked(maxPerRow).forEachIndexed { rowIndex, rowBadges ->
                if (rowIndex > 0) Spacer(Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (centerRows) {
                        Arrangement.spacedBy(gap, Alignment.CenterHorizontally)
                    } else {
                        Arrangement.spacedBy(gap)
                    },
                    verticalAlignment = Alignment.Top,
                ) {
                    rowBadges.forEach { badge ->
                        val baseItemModifier = if (centerRows) {
                            iconModifier.wrapContentHeight()
                        } else {
                            iconModifier.weight(1f).wrapContentHeight()
                        }

                        val clickableItemModifier =
                            if (badge.onClick != null ) {
                                baseItemModifier.clickable { dispatch(badge.onClick) }
                            } else {
                                baseItemModifier
                            }

                        val hasText = badge.text.isNotBlank()
                        val override = badge.badgeDotStyleOverride

                        // Merge themeDotStyle and override at the data level; colors are resolved at draw time.
                        val effectiveDot = BadgeDotStyle(
                            background = override?.background ?: themeDotStyle?.background ?: "transparent",
                            textColor = override?.textColor ?: themeDotStyle?.textColor,
                            sizeDp = override?.sizeDp ?: themeDotStyle?.sizeDp ?: 10,
                            fontSize = override?.fontSize ?: themeDotStyle?.fontSize ?: "8",
                            fontWeight = override?.fontWeight ?: themeDotStyle?.fontWeight ?: com.linkly.idlescreen.phone.app.FontWeight.Normal
                        )


                        val effectiveAlpha: Float? = when {
                            badge.iconAlpha != null -> badge.iconAlpha
                            badge.iconGreyedOut == true -> 0.35f
                            else -> null
                        }
                        val iconModifier = Modifier
                            .then(if (effectiveAlpha != null) Modifier.alpha(effectiveAlpha) else Modifier)
                            .then(if (badge.iconRotation != null) Modifier.rotate(badge.iconRotation) else Modifier)


                        Box(
                            modifier = clickableItemModifier,
                            contentAlignment = Alignment.TopCenter,
                        ) {
                            IconWithBadge(
                                modifier = iconModifier,
                                iconPath = badge.icon,
                                text = if (hasText) badge.text else null,
                                overlay = badge.iconOverlay,
                                iconSize = iconSize,
                                textStyle = idleTextStyle,
                                textPosition = textPosition,
                                badgeDotCount = badge.badgeDotValue,
                                dotStyle = effectiveDot,
                            )
                        }
                    }

                    if (!centerRows) {
                        repeat((maxPerRow - rowBadges.size).coerceAtLeast(0)) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}


@Composable
fun SimpleIconOrEmoji(
    iconValue: String,
    size: Dp,
    modifier: Modifier = Modifier,
    iconOverlay: String?= null
) {
    if (iconValue.isBlank()) return
    val baseModifier = modifier.size(size)

    // Heuristic: if it looks like a file path (has a slash or dot), treat as image.
    val looksLikePath = iconValue.contains('/') || iconValue.contains('.')

    if (looksLikePath) {
        // Normal asset icon
        Box(
            modifier = baseModifier,
         ) {
            // Base icon
            SimpleSquareImage(path = asset(iconValue), size = size, modifier = Modifier.matchParentSize())

             if (iconOverlay != null) {
                 Text(
                     text = iconOverlay,
                    // Make it clearly an overlay and not participate in normal layout flow
                    modifier = Modifier
                        .align(Alignment.Center)
                        .zIndex(1f),
                    fontSize = (size.value).sp,
                    color = Color.White,
                 )
             }
         }
     } else {
         // Treat as emoji / text icon. Use a font size slightly smaller than the box height
         // so the glyph is large but not clipped.
         val fontSize = (size.value * 0.85f).sp

         Box(
             modifier = baseModifier,
         ) {
             Text(
                 text = iconValue,
                 fontSize = fontSize,
                 color = Color.White,
             )
             if (iconOverlay != null) {
                 Text(
                     text = iconOverlay,
                     modifier = Modifier
                        .align(Alignment.TopStart)
                        .zIndex(1f),
                     fontSize = fontSize,//(size.value * 0.85f).sp,
                     color = Color.White,
                 )
             }
         }
     }
}

@Composable
fun SimpleIconOrEmoji(
    iconValue: String,
    iconOverlay: String? = null,
    size: Dp,
    modifier: Modifier = Modifier,
    textPosition: IconTextPosition = IconTextPosition.NONE,
    iconText: String?,
    textStyle: TextStyle? = null,
) {
    val hasIcon = iconValue.isNotBlank()
    val hasText = !iconText.isNullOrBlank()
    if (!hasIcon && !hasText) return

    val theme = LocalTheme.current
    val effectiveStyle = textStyle ?: getDefaultTextStyle()

    val iconBlock: @Composable () -> Unit = {
        if (hasIcon) {
            SimpleIconOrEmoji(
                iconValue = iconValue,
                iconOverlay = iconOverlay,
                size = size,
                modifier = modifier
            )
        }
    }

    val textBlock: @Composable () -> Unit = {
        if (hasText) {
            if (theme != null) {
                ThemedText(
                    text = iconText,
                    style = effectiveStyle,
                    maxLines = Int.MAX_VALUE
                )
            } else {
                Text(
                    text = iconText,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }

    when (textPosition) {
        IconTextPosition.NONE -> iconBlock()
        IconTextPosition.LEFT -> Row(verticalAlignment = Alignment.CenterVertically) {
            textBlock()
            Spacer(Modifier.width(6.dp))
            iconBlock()
        }
        IconTextPosition.RIGHT -> Row(verticalAlignment = Alignment.CenterVertically) {
            iconBlock()
            Spacer(Modifier.width(6.dp))
            textBlock()
        }
        IconTextPosition.ABOVE -> Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top,
            modifier = Modifier.wrapContentHeight()
        ) {
            textBlock()
            iconBlock()
        }
        IconTextPosition.BELOW -> Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top,
            modifier = Modifier.wrapContentHeight()
        ) {
            iconBlock()
            textBlock()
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
    modifier: Modifier = Modifier,
    textAlign: TextAlign? = null,
    maxLines: Int = Int.MAX_VALUE,
    softWrap: Boolean = true,
    overflow: TextOverflow = TextOverflow.Clip,
    overrideFontSizeSp: String? = null,
    overrideColor: String? = null,
    overrideFamily: String? = null,
) {
    val theme = LocalTheme.current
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
    modifier: Modifier = Modifier,
    style: TextStyle = getDefaultTextStyle(),
    textAlign: TextAlign? = null,
    maxLines: Int = Int.MAX_VALUE,
    softWrap: Boolean = true,
    overflow: TextOverflow = TextOverflow.Clip,
    overrideFontSizeSp: String? = null,
    overrideColor: String? = null,
    overrideFamily: String? = null,
    ) {
        val theme = LocalTheme.current
        val rs = resolveComposeTextStyle(
            style = style,
            theme = theme,
            overrideFontSizeSp = overrideFontSizeSp,
            overrideColor = overrideColor,
            overrideFamily = overrideFamily,
        )

        Text(
           // text = text,
            text = getLanguageString(text),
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
) {
    val theme = LocalTheme.current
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
    val theme = LocalTheme.current

    val resolved= theme?.resolveTextStyle(this)



    return resolved?.toComposeTextStyle(
        theme = theme,
        overrideColor = overrideColor,
        overrideFontSizeSp = overrideFontSizeSp,
        overrideFamily = overrideFamily
    ) ?: fallback
}
