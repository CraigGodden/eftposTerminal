package com.linkly.idlescreen.phone.app

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.linkly.idlescreen.phone.components.resolveThemeColor
import com.linkly.idlescreen.phone.components.toColor
import com.linkly.idlescreen.phone.components.toCompose
import kotlin.collections.forEach
import kotlin.collections.forEachIndexed
import kotlin.collections.orEmpty
import kotlin.text.orEmpty


@Composable
fun rememberWidgetGridAutoColumns(
    targetWidgetWidth: Dp = 110.dp
): Int {
    val configuration = LocalConfiguration.current
    val screenWidthDp = configuration.screenWidthDp.dp
    return (screenWidthDp / targetWidgetWidth)
        .toInt()
        .coerceAtLeast(1)
}

@Composable
private fun RenderNodeView(
    node: RenderNode,
    theme: IdleScreenLayout,
    asset: (String?) -> String?,
    dispatch: (Action?) -> Unit
) {
    fun resolveNodeTextStyle(node: RenderNode): TextStyle {
        val ref = node.textConfig?.textStyleRef
        // Prefer the alias-aware resolver and fall back to the default style.
        return theme.resolveTextStyle(ref) ?: getDefaultTextStyle()
    }

    @Composable
    fun renderTextNode(node: RenderNode) {
        val cfg = node.textConfig
        val ts = theme.resolveTextStyle(cfg?.textStyleRef) ?: getDefaultTextStyle()
        val align = when (cfg?.textAlignment ?: TextAlignment.START) {
            TextAlignment.START  -> androidx.compose.ui.text.style.TextAlign.Start
            TextAlignment.CENTER -> androidx.compose.ui.text.style.TextAlign.Center
            TextAlignment.END    -> androidx.compose.ui.text.style.TextAlign.End
        }
        // Compute effective decoration from style + optional per-node overrides.
        val effectiveUnderline = cfg?.underline ?: ts.underline
        val effectiveStrike    = cfg?.strikethrough ?: ts.strikethrough
        val decoration = when {
            effectiveUnderline && effectiveStrike -> TextDecoration.combine(
                listOf(TextDecoration.Underline, TextDecoration.LineThrough)
            )
            effectiveUnderline -> TextDecoration.Underline
            effectiveStrike    -> TextDecoration.LineThrough
            else               -> TextDecoration.None
        }
        val textValue = cfg?.text ?: node.text.orEmpty()

        // Resolve color via theme palette first, then fall back to literal color string.
        val resolvedColor = (theme.resolveThemeColor(ts.color) ?: ts.color.toColor())
            .copy(alpha = ts.alpha.toFloat())

        val requestedSizeSp = cfg?.fontSize?.let { override ->
            parseSpToInt(override, parseSpToInt(ts.fontSize, 14))
        } ?: parseSpToInt(ts.fontSize, 14)
        val minSizeSp = cfg?.minFontSize?.let { override ->
            parseSpToInt(override, requestedSizeSp)
        } ?: requestedSizeSp
        val useAutoShrink = cfg?.autoShrink == true
        val letterSpacing = parseSpToDouble(ts.letterSpacing, 0.0).sp

        if (useAutoShrink) {
            AutoShrinkText(
                text = textValue,
                baseFontSizeSp = requestedSizeSp,
                minFontSize = minSizeSp,
                color = resolvedColor,
                fontWeight = ts.fontWeight.toCompose(),
                textAlign = align,
                textDecoration = decoration,
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            Text(
                text = textValue,
                fontSize = requestedSizeSp.sp,
                fontWeight = ts.fontWeight.toCompose(),
                color = resolvedColor,
                textAlign = align,
                textDecoration = decoration,
                letterSpacing = letterSpacing,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    @Composable
    fun renderPlusMinusRow(node: RenderNode) {
        val cfg = node.plusMinus ?: return

        val labelStyle = theme.resolveTextStyle(cfg.labelTextStyleRef) ?: getDefaultTextStyle()
        val labelColor = (theme.resolveThemeColor(labelStyle.color) ?: labelStyle.color.toColor())
            .copy(alpha = labelStyle.alpha.toFloat())
        val labelFontSize = parseSpToInt(labelStyle.fontSize, 14).sp

        val iconSize = cfg.iconSizeDp?.dp ?: 32.dp
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Minus button on the left
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.2f))
                    .clickable { dispatch(cfg.minusAction) },
                contentAlignment = Alignment.Center
            ) {
                Text(text = "-", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }

            // Center: icon (emoji or asset) with text under it
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                cfg.icon?.let { iconValue ->
                    SimpleIconOrEmoji(
                        iconValue = iconValue,
                        size = iconSize,
                    )
                }
                cfg.label?.let { label ->
                    Text(
                        text = label,
                        fontSize = labelFontSize,
                        fontWeight = labelStyle.fontWeight.toCompose(),
                        color = labelColor
                    )
                }
            }

            // Plus button on the right
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.2f))
                    .clickable { dispatch(cfg.plusAction) },
                contentAlignment = Alignment.Center
            ) {
                Text(text = "+", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }
    }

    @Composable
    fun renderDateTimeNode(cfg: RenderTextConfig?) {
        // Time text style: default to theme's timeLine style if no explicit ref is provided.
        val timeStyleRef = cfg?.textStyleRef ?: theme.style.timeLine.textStyleRef
        val timeStyle = theme.resolveTextStyle(timeStyleRef) ?: getDefaultTextStyle()

        // Date text style: use theme's dateLine style.
        val dateLineStyle = theme.style.dateLine
        val dateStyleRef = dateLineStyle.textStyleRef
        val dateStyle = theme.resolveTextStyle(dateStyleRef) ?: getDefaultTextStyle()

        // Alignment for the whole block: from cfg, default CENTER.
        val align = when (cfg?.textAlignment ?: TextAlignment.CENTER) {
            TextAlignment.START  -> androidx.compose.ui.text.style.TextAlign.Start
            TextAlignment.CENTER -> androidx.compose.ui.text.style.TextAlign.Center
            TextAlignment.END    -> androidx.compose.ui.text.style.TextAlign.End
        }

        // Local time/date state
        var currentTime by remember { mutableStateOf("") }
        var currentDate by remember { mutableStateOf("") }

        LaunchedEffect(Unit) {
            val timeFmt = theme.style.timeLine.timeFormat
            val dateFmt = dateLineStyle.dateFormat
            val timeFormatter = java.text.SimpleDateFormat(timeFmt, java.util.Locale.getDefault())
            val dateFormatter = java.text.SimpleDateFormat(dateFmt, java.util.Locale.getDefault())

            while (true) {
                val now = java.util.Date()
                currentTime = timeFormatter.format(now)
                currentDate = dateFormatter.format(now)
                kotlinx.coroutines.delay(1000L)
            }
        }

        val showDate = dateLineStyle.aboveTime != null
        val dateAboveTime = dateLineStyle.aboveTime == true

        Column(modifier = Modifier.fillMaxWidth()) {
            if (showDate && dateAboveTime) {
                Text(
                    text = currentDate,
                    fontSize = parseSpToInt(dateStyle.fontSize, 14).sp,
                    fontWeight = dateStyle.fontWeight.toCompose(),
                    color = (theme.resolveThemeColor(dateStyle.color) ?: dateStyle.color.toColor())
                        .copy(alpha = dateStyle.alpha.toFloat()),
                    textAlign = align,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Time with optional smaller suffix (e.g. AM/PM)
            val annotatedTime = remember(currentTime, timeStyle.fontSize, timeStyle.color, timeStyle.alpha, timeStyle.fontWeight) {
                val trimmed = currentTime.trim()
                val lastSpace = trimmed.lastIndexOf(' ')
                val builder = androidx.compose.ui.text.AnnotatedString.Builder()

                val mainSizeSp = parseSpToInt(timeStyle.fontSize, 32)
                val suffixSizeSp = (mainSizeSp * 0.5f)

                if (lastSpace > 0 && lastSpace < trimmed.lastIndex) {
                    val head = trimmed.substring(0, lastSpace)
                    val tail = trimmed.substring(lastSpace + 1)
                    // Treat short tail (1–3 chars) as suffix to render smaller
                    if (tail.length in 1..3) {
                        builder.append(head)
                        builder.append(" ")
                        builder.pushStyle(
                            androidx.compose.ui.text.SpanStyle(
                                fontSize = suffixSizeSp.sp,
                                fontWeight = timeStyle.fontWeight.toCompose(),
                                color = (theme.resolveThemeColor(timeStyle.color) ?: timeStyle.color.toColor())
                                    .copy(alpha = timeStyle.alpha.toFloat())
                            )
                        )
                        builder.append(tail)
                        builder.pop()
                    } else {
                        builder.append(trimmed)
                    }
                } else {
                    builder.append(trimmed)
                }

                builder.toAnnotatedString()
            }

            Text(
                text = annotatedTime,
                fontSize = parseSpToInt(timeStyle.fontSize, 32).sp,
                fontWeight = timeStyle.fontWeight.toCompose(),
                color = (theme.resolveThemeColor(timeStyle.color) ?: timeStyle.color.toColor())
                    .copy(alpha = timeStyle.alpha.toFloat()),
                textAlign = align,
                modifier = Modifier.fillMaxWidth()
            )

            if (showDate && !dateAboveTime) {
                Text(
                    text = currentDate,
                    fontSize = parseSpToInt(dateStyle.fontSize, 14).sp,
                    fontWeight = dateStyle.fontWeight.toCompose(),
                    color = (theme.resolveThemeColor(dateStyle.color) ?: dateStyle.color.toColor())
                        .copy(alpha = dateStyle.alpha.toFloat()),
                textAlign = align,
                modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    @Composable
    fun renderTableNode(node: RenderNode) {
        val cfg = node.table ?: return
        val headers = cfg.headers.orEmpty()
        val rows = cfg.rows.orEmpty()
        val showBorders = cfg.showBorders == true

        if (headers.isEmpty()) return

        // Compute column weights: use columnWeights if provided and sized correctly,
        // otherwise default to equal weights (1f) for all columns.
        val weights: List<Float> = cfg.columnWeights
            ?.takeIf { it.size == headers.size }
            ?.map { w -> if (w > 0f) w else 1f }
            ?: List(headers.size) { 1f }

        val cellBorderColor = Color.White.copy(alpha = 0.4f)
        val cellBorderWidth = 0.5.dp

        // Optional max visible body rows before we start scrolling the body.
        val maxBodyRows = cfg.maxBodyRows?.takeIf { it > 0 }

        fun resolveTextStyleRef(ref: String?): TextStyle {
            // Try full resolver (built-ins + aliases), fall back to a core key if null.
            return theme.resolveTextStyle(ref) ?: getDefaultTextStyle()
        }

        val headerStyleCfg = resolveTextStyleRef(
            cfg.headerTextStyleRef
        )
        val bodyStyleCfg = resolveTextStyleRef(
            cfg.bodyTextStyleRef
        )

        // If maxBodyRows is set, keep only the last N logical rows.
        val effectiveRows: List<List<String>> = if (maxBodyRows != null && rows.size > maxBodyRows) {
            rows.takeLast(maxBodyRows)
        } else {
            rows
        }

        // Determine whether to allow wrapping for cells; default is true (wrap enabled).
        val allowWrap = cfg.cellSoftWrap != false

        // Optional per-column text alignment for body cells.
        val bodyAlignments: List<TextAlignment> = cfg.columnAlignment
            ?.takeIf { it.size == headers.size }
            ?: List(headers.size) { TextAlignment.START }

        // Optional per-column text alignment for header cells; falls back to START.
        val headerAlignments: List<TextAlignment> = cfg.headerAlignment
            ?.takeIf { it.size == headers.size }
            ?: List(headers.size) { TextAlignment.START }

        Column(modifier = Modifier.fillMaxWidth()) {
            // Header row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White.copy(alpha = 0.15f))
                    .padding(vertical = 2.dp, horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                headers.forEachIndexed { index, h ->
                    val baseModifier = Modifier.weight(weights[index])
                    val cellModifier = if (showBorders) {
                        baseModifier
                            .border(cellBorderWidth, cellBorderColor)
                            .padding(2.dp)
                    } else {
                        baseModifier
                    }

                    val headerTextAlign = when (headerAlignments[index]) {
                        TextAlignment.START  -> androidx.compose.ui.text.style.TextAlign.Start
                        TextAlignment.CENTER -> androidx.compose.ui.text.style.TextAlign.Center
                        TextAlignment.END    -> androidx.compose.ui.text.style.TextAlign.End
                    }

                    Text(
                        text = h,
                        fontSize = parseSpToInt(headerStyleCfg.fontSize, 14).sp,
                        fontWeight = headerStyleCfg.fontWeight.toCompose(),
                        color = (theme.resolveThemeColor(headerStyleCfg.color) ?: headerStyleCfg.color.toColor())
                            .copy(alpha = headerStyleCfg.alpha.toFloat()),
                        modifier = cellModifier,
                        maxLines = if (allowWrap) Int.MAX_VALUE else 1,
                        softWrap = allowWrap,
                        textAlign = headerTextAlign,
                    )
                }
            }

            @Composable
            fun TableBody(bodyRows: List<List<String>>) {
                // Optional per-table override for body font size (e.g. "14sp"); falls back to bodyStyleCfg.fontSize.
                val bodyFontSizeStr = cfg.fontSize ?: bodyStyleCfg.fontSize
                val bodyFontSizeSp = parseSpToInt(bodyFontSizeStr, 14).sp

                bodyRows.forEach { rowValues ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        headers.forEachIndexed { index, _ ->
                            val cellText = if (index < rowValues.size) rowValues[index] else ""
                            val baseModifier = Modifier.weight(weights[index])
                            val cellModifier = if (showBorders) {
                                baseModifier
                                    .border(cellBorderWidth, cellBorderColor)
                                    .padding(2.dp)
                            } else {
                                baseModifier
                            }

                            val textAlign = when (bodyAlignments[index]) {
                                TextAlignment.START  -> androidx.compose.ui.text.style.TextAlign.Start
                                TextAlignment.CENTER -> androidx.compose.ui.text.style.TextAlign.Center
                                TextAlignment.END    -> androidx.compose.ui.text.style.TextAlign.End
                            }

                            Text(
                                text = cellText,
                                fontSize = bodyFontSizeSp,
                                fontWeight = bodyStyleCfg.fontWeight.toCompose(),
                                color = (theme.resolveThemeColor(bodyStyleCfg.color) ?: bodyStyleCfg.color.toColor())
                                    .copy(alpha = bodyStyleCfg.alpha.toFloat()),
                                modifier = cellModifier,
                                maxLines = if (allowWrap) Int.MAX_VALUE else 1,
                                softWrap = allowWrap,
                                textAlign = textAlign,
                            )
                        }
                    }
                }
            }

            if (maxBodyRows != null && effectiveRows.size >= maxBodyRows) {
                val scrollState = rememberScrollState()

                LaunchedEffect(effectiveRows.size) {
                    scrollState.scrollTo(Int.MAX_VALUE)
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(scrollState)
                ) {
                    Column {
                        TableBody(effectiveRows)
                    }
                }
            } else {
                TableBody(effectiveRows)
            }
        }
    }

    @Composable
    fun renderImageNode(node: RenderNode) {
        val path = asset(node.file)
        if (path != null) {
            val shape = when (node.shape) {
                "CIRCLE"  -> androidx.compose.foundation.shape.CircleShape
                "ROUNDED" -> RoundedCornerShape((node.cornerRadiusDp ?: 8).dp)
                else       -> null
            }

            val scale = when (node.contentScale?.name?.uppercase()) {
                "CROP"        -> ContentScale.Crop
                "FILL_WIDTH"  -> ContentScale.FillWidth
                "FILL_HEIGHT" -> ContentScale.FillHeight
                "FILL_BOUNDS" -> ContentScale.FillBounds
                else           -> ContentScale.Fit
            }

            val widthMode = node.widthMode ?: "ICON"

            val baseClickable: Modifier.() -> Modifier = {
                if (node.onClick != null) {
                    this.clickable { dispatch(node.onClick) }
                } else this
            }

            if (widthMode == "BANNER" || widthMode == "FULL_WIDTH") {
                // Banner / non-icon image: fill width of the parent and use an explicit height.
                val bannerHeight = (node.heightDp ?: 120).dp
                val base = Modifier
                    .fillMaxWidth()
                    .height(bannerHeight)
                    .baseClickable()
                val modifier = if (shape != null) base.clip(shape) else base
                AsyncImage(
                    model = path,
                    contentDescription = null,
                    modifier = modifier,
                    // Default to Crop for banners when contentScale not explicitly set
                    contentScale = if (node.contentScale == ImageContentScale.FIT || node.contentScale == null)
                        ContentScale.Crop
                    else
                        scale
                )
            } else {
                // ICON-style image: use size hint and render as a square icon.
                val size = when (node.size) {
                    "SMALL" -> 32.dp
                    "MEDIUM" -> 48.dp
                    "LARGE" -> 72.dp
                    else -> 48.dp
                }
                val iconModifier = Modifier.baseClickable()
                Box(modifier = iconModifier) {
                    SimpleSquareImage(path, size, contentScale = scale, clipShape = shape)
                }
            }
        }
    }

    @Composable
    fun renderProgressBarNode(node: RenderNode) {
        val raw = node.value ?: 0.0
        val min = node.minValue ?: 0.0
        val max = node.maxValue ?: 100.0
        val fraction = if (max > min) {
            ((raw - min) / (max - min)).coerceIn(0.0, 1.0).toFloat()
        } else 0f

        Column {
            // Main label above the bar (optional)
            val labelText = node.textConfig?.text ?: node.text
            labelText?.takeIf { it.isNotBlank() }?.let { label ->
                Text(
                    label,
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Normal
                )
                Spacer(Modifier.height(4.dp))
            }

            // The bar itself
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(Color.White.copy(alpha = 0.25f))
            ) {
                if (fraction > 0f) {
                    Box(
                        Modifier
                            .fillMaxWidth(fraction)
                            .fillMaxHeight()
                            .background(Color(0xFF81C784))
                    )
                }
            }

            // Optional min / value / max labels below the bar.
            // Default behavior: show labels when we have a valid range (max > min).
            val wantLabels = node.showRangeLabels ?: true
            if (wantLabels && max > min) {
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = min.toInt().toString(),
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 10.sp
                    )
                    Text(
                        text = raw.coerceIn(min, max).toInt().toString(),
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = max.toInt().toString(),
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 10.sp
                    )
                }
            }
        }
    }

    @Composable
    fun renderMetricRowNode(node: RenderNode) {
        val metricCfg = node.metric
        // Allow per-node override for metric rows; otherwise, fall back to default style.
        val ts = resolveNodeTextStyle(node)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Optional icon on the left
            metricCfg?.icon?.let { iconPath ->
                val resolved = asset(iconPath)
                if (resolved != null) {
                    SimpleSquareImage(resolved, 24.dp)
                    Spacer(Modifier.width(8.dp))
                }
            }

            // Label on the left
            metricCfg?.label?.let { label ->
                Text(
                    text = label,
                    fontSize = parseSpToInt(ts.fontSize, 14).sp,
                    fontWeight = ts.fontWeight.toCompose(),
                    color = (theme.resolveThemeColor(ts.color) ?: ts.color.toColor())
                        .copy(alpha = ts.alpha.toFloat())
                )
            }

            Spacer(Modifier.weight(1f))

            // Value on the right
            metricCfg?.value?.let { v ->
                Text(
                    text = v,
                    fontSize = parseSpToInt(ts.fontSize, 14).sp,
                    fontWeight = ts.fontWeight.toCompose(),
                    color = (theme.resolveThemeColor(ts.color) ?: ts.color.toColor())
                        .copy(alpha = ts.alpha.toFloat())
                )
            }
        }
    }

    @Composable
    fun renderToggleRow(node: RenderNode) {
        val cfg = node.toggle ?: return

        val labelStyle = theme.resolveTextStyle(cfg.labelTextStyleRef) ?: getDefaultTextStyle()
        val labelColor = (theme.resolveThemeColor(labelStyle.color) ?: labelStyle.color.toColor())
            .copy(alpha = labelStyle.alpha.toFloat())
        val labelFontSize = parseSpToInt(labelStyle.fontSize, 14).sp

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = cfg.label,
                fontSize = labelFontSize,
                fontWeight = labelStyle.fontWeight.toCompose(),
                color = labelColor,
                modifier = Modifier.weight(1f)
            )

            if (cfg.useSwitch) {
                Switch(
                    checked = cfg.isOn,
                    onCheckedChange = { isChecked ->
                        dispatch(if (isChecked) cfg.onToggleOn else cfg.onToggleOff)
                    }
                )
            } else {
                Checkbox(
                    checked = cfg.isOn,
                    onCheckedChange = { isChecked ->
                        dispatch(if (isChecked) cfg.onToggleOn else cfg.onToggleOff)
                    }
                )
            }
        }
    }

//    @Composable
//    fun renderRatingRow(node: RenderNode) {
//        val cfg = node.rating ?: return
//
//        val labelStyle = cfg.labelTextStyleRef?.let { theme.resolveTextStyle(it) } ?: getDefaultTextStyle()
//        val labelColor = (theme.resolveThemeColor(labelStyle.color) ?: labelStyle.color.toColor())
//            .copy(alpha = labelStyle.alpha.toFloat())
//        val labelFontSize = parseSpToInt(labelStyle.fontSize, 14).sp
//
//        val ratingValue = cfg.rating.coerceIn(0f, cfg.maxRating.toFloat())
//
//        Row(
//            modifier = Modifier
//                .fillMaxWidth()
//                .let { base ->
//                    if (cfg.onClick != null) base.clickable { dispatch(cfg.onClick) } else base
//                },
//            verticalAlignment = Alignment.CenterVertically,
//            horizontalArrangement = Arrangement.spacedBy(8.dp)
//        ) {
//            cfg.label?.let { label ->
//                Text(
//                    text = label,
//                    fontSize = labelFontSize,
//                    fontWeight = labelStyle.fontWeight.toCompose(),
//                    color = labelColor,
//                    modifier = Modifier.weight(1f)
//                )
//            }
//
//            // Stars
//            Row(
//                verticalAlignment = Alignment.CenterVertically,
//                horizontalArrangement = Arrangement.spacedBy(2.dp)
//            ) {
//                repeat(cfg.maxRating) { index ->
//                    val starIndex = index + 1
//                    val fillFraction = when {
//                        ratingValue >= starIndex      -> 1f
//                        ratingValue <= index.toFloat() -> 0f
//                        else                            -> ratingValue - index
//                    }
//
//                    // For now, we just render full/empty using two different alpha levels.
//                    val iconSize = 16.dp
//                    val alpha = if (fillFraction > 0f) 1f else 0.3f
//
//                    Box(
//                        modifier = Modifier.size(iconSize),
//                        contentAlignment = Alignment.Center
//                    ) {
//                        SimpleIconOrEmoji(
//                            iconValue = cfg.icon,
//                            size = iconSize,
//                        )
//                        // Tint via alpha overlay by drawing a translucent box on top
//                        Box(
//                            modifier = Modifier
//                                .matchParentSize()
//                                .background(Color.Black.copy(alpha = 1f - alpha))
//                        )
//                    }
//                }
//            }
//
//            if (cfg.showNumeric) {
//                Text(
//                    text = String.format("%.1f/%d", ratingValue, cfg.maxRating),
//                    fontSize = 12.sp,
//                    color = Color.White,
//                )
//            }
//        }
//    }

    @Composable
    fun renderIconChooserRow(node: RenderNode) {
        val cfg = node.iconChooser ?: return

        val iconSize = (cfg.iconSizeDp ?: 32).dp
        val gap = (cfg.gapDp ?: 8).dp

        Column(modifier = Modifier.fillMaxWidth()) {
            val items = cfg.items
            if (items.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items.forEachIndexed { index, choice ->
                        if (index > 0) Spacer(modifier = Modifier.width(gap))

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { dispatch(choice.onClick) }
                        ) {
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                SimpleIconOrEmoji(
                                    iconValue = choice.icon,
                                    size = iconSize,
                                )
                            }
                            choice.label?.let { lbl ->
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = lbl,
                                    fontSize = 10.sp,
                                    color = Color.White,
                                    modifier = Modifier.fillMaxWidth(),
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    @Composable
    fun renderSpacer(node: RenderNode) {
        val cfg = node.spacer ?: SpacerConfig()
        val size = cfg.sizeDp.dp

        if (cfg.verticalPadding){
            Spacer(modifier = Modifier.height(size))
        }else {
            Spacer(modifier = Modifier.width(size))
        }

//        when (cfg.orientation.uppercase()) {
//            "HORIZONTAL" -> Spacer(modifier = Modifier.width(size))
//            else -> Spacer(modifier = Modifier.height(size))
//        }
    }

    when (node.type) {
        RenderType.TEXT -> {
            renderTextNode(node)
        }
        RenderType.IMAGE -> {
            renderImageNode(node)
        }
        RenderType.KV -> {
            Column {
                node.kvItems.orEmpty().forEach { kv ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(kv.label, color = Color.White, fontSize = 12.sp)
                        Text(kv.value, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
        RenderType.ROW -> {
            // Try to layout children in a horizontal flow that wraps when space runs out.
            val rowModifier = if (node.onClick != null) {
                Modifier
                    .fillMaxWidth()
                    .clickable { dispatch(node.onClick) }
            } else {
                Modifier.fillMaxWidth()
            }

            // Simple manual flow: place children left-to-right, wrapping to next line when needed.
            // Since we don't know individual widths ahead of time, we approximate by using a
            // horizontal Row and allowing children to request width; in practice for small icons
            // this is sufficient. For more complex cases, consider a proper FlowRow.
            Row(
                modifier = rowModifier,
                verticalAlignment = Alignment.CenterVertically
            ) {
                node.children.orEmpty().forEachIndexed { index, child ->
                    if (index > 0) Spacer(Modifier.width(8.dp))
                    RenderNodeView(child, theme, asset, dispatch)
                }
            }
        }
        RenderType.FLOWROW -> {
            // Try to layout children in a horizontal flow that wraps when space runs out.
            val rowModifier = if (node.onClick != null) {
                Modifier
                    .fillMaxWidth()
                    .clickable { dispatch(node.onClick) }
            } else {
                Modifier.fillMaxWidth()
            }

            @OptIn(ExperimentalLayoutApi::class)
            FlowRow(
                modifier = rowModifier,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                node.children.orEmpty().forEach { child ->
                    RenderNodeView(child, theme, asset, dispatch)
                }
            }


        }
        RenderType.CARD -> {
            val cardModifier = if (node.onClick != null) {
                Modifier.clickable { dispatch(node.onClick) }
            } else {
                Modifier
            }
            Column(modifier = cardModifier) {
                node.header?.let { RenderNodeView(it, theme, asset, dispatch) }
                node.rows.orEmpty().forEach { row ->
                    Spacer(Modifier.height(4.dp))
                    RenderNodeView(row, theme, asset, dispatch)
                }
                node.footer?.let {
                    Spacer(Modifier.height(4.dp))
                    RenderNodeView(it, theme, asset, dispatch)
                }
            }
        }
        RenderType.PROGRESS_BAR -> {
            renderProgressBarNode(node)
        }
        RenderType.METRIC_ROW -> {
            renderMetricRowNode(node)
        }
        RenderType.ICON_ROW -> {
            // Reuse the shared IconRowRenderer from RenderHelpers for consistency.
            IconRowRenderer(node) { iconPath -> asset(iconPath) }
        }
        RenderType.BADGE_LIST -> {
            // Render a list of AppLineBadge entries inside a widget using the shared BadgeIconGrid.
            val badges = node.badges.orEmpty()
            if (badges.isNotEmpty()) {
                // If node.badgeIconSizeDp is provided, use it; otherwise fall back to 24.dp.
                val iconSizeDp = (node.badgeIconSizeDp ?: 24).dp

                // Resolve the badge text style from the theme instead of casting the ref string.
                val textStyleRef = theme.style.badgeBar?.badge?.textStyleRef
                val textStyle: TextStyle? = theme.resolveTextStyle(textStyleRef)

                // Resolve dot style for badges inside widgets from the theme if available.
                val themeDotStyle: BadgeDotStyle? = theme.style.badgeBar?.badgeDot

                BadgeIconGrid(
                    badges = badges,
                    iconSize = iconSizeDp,
                    asset = asset,
                    dispatch = dispatch,
                    idleTextStyle = textStyle,
                    theme = theme,
                    themeDotStyle = themeDotStyle,
                )
            }
        }
        RenderType.TABLE -> {
            renderTableNode(node)
        }
        RenderType.DATE_TIME -> {
            renderDateTimeNode(node.textConfig)
        }
        RenderType.PLUS_MINUS_ROW -> {
            renderPlusMinusRow(node)
        }
        RenderType.TOGGLE_ROW -> {
            renderToggleRow(node)
        }
        RenderType.ICON_CHOOSER -> {
            renderIconChooserRow(node)
        }
        RenderType.SPACER -> {
            renderSpacer(node)
        }
    }
}

@Composable
fun WidgetGrid(
    theme: IdleScreenLayout,
    widgets: List<WidgetPayload>,
    asset: (String?) -> String?,
    dispatch: (Action?) -> Unit
) {
    val section = theme.style.widgetSectionContainer
    val outerPadding = (section.paddingDp?.dp) ?: 2.dp
    val gap = (section.gapDp?.dp) ?: 4.dp

    // Use widget card style from theme so cards stand out
    val ws = theme.style.widgets
    val defaultCardBg = ws.background?.let { raw -> theme.resolveThemeColor(raw) ?: raw.toColor() }
        ?: ws.background.let { raw -> theme.resolveThemeColor(raw) ?: raw.toColor() }
    val cardTopRadius = (ws.topCornerRadiusDp ?: ws.cornerRadiusDp).dp
    val cardBottomRadius = (ws.bottomCornerRadiusDp ?: ws.cornerRadiusDp).dp
    val cardShape = RoundedCornerShape(
        topStart = cardTopRadius,
        topEnd = cardTopRadius,
        bottomStart = cardBottomRadius,
        bottomEnd = cardBottomRadius
    )
    val themeBorderColor = ws.borderColor?.toColor()
    val themeBorderWidth = ws.borderWidthDp.dp

    // --- Dynamic columns based on screen width ---
    val columns = rememberWidgetGridAutoColumns()

    // Normalize spans: -1 means full-width (columns), otherwise clamp to [1, columns]
    data class NormalizedWidget(
        val payload: WidgetPayload,
        val span: Int
    )

    val normalized = widgets.map { w ->
        val requested = if (w.spanColumns == -1) columns else w.spanColumns
        val span = requested.coerceIn(1, columns)


        NormalizedWidget(
            payload = if (span != w.spanColumns) w.copy(spanColumns = span) else w,
            span = span
        )
    }

    // Build rows in a way that packs widgets to fill gaps as much as possible.
    // Strategy:
    // 1. Sort by span ascending so smaller widgets are placed first.
    // 2. Greedily place widgets in each row until no more fit.
    // 3. Move to next row and repeat.
    fun buildPackedRows(items: List<NormalizedWidget>): List<List<NormalizedWidget>> {
        val remaining = items.toMutableList()
        val rows = mutableListOf<List<NormalizedWidget>>()
        while (remaining.isNotEmpty()) {
            var used = 0
            val row = mutableListOf<NormalizedWidget>()

            // Iterate over a snapshot so we can remove from remaining as we go.
            val iter = remaining.iterator()
            while (iter.hasNext()) {
                val w = iter.next()
                if (w.span <= columns - used) {
                    row += w
                    used += w.span
                    iter.remove()
                    if (used == columns) break
                }
            }

            // If we couldn't place anything (shouldn't happen because every span>=1 and columns>=1),
            // place the first remaining item to avoid infinite loop.
            if (row.isEmpty()) {
                val w = remaining.removeAt(0)
                rows += listOf(w)
            } else {
                rows += row
            }
        }
        return rows
    }

    val rows = buildPackedRows(normalized)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = outerPadding)
    ) {
        rows.forEachIndexed { rowIndex, rowWidgets ->
            if (rowIndex > 0) Spacer(Modifier.height(gap))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                val totalSpan = rowWidgets.sumOf { it.span }
                rowWidgets.forEach { item ->
                    val widget = item.payload
                    val span = item.span
                    val cardBg = widget.backgroundColor
                        ?.let { raw -> theme.resolveThemeColor(raw) ?: raw.toColor() }
                        ?: defaultCardBg

                    // Decide border visibility per widget:
                    // null  -> use theme default
                    // false -> force no border
                    // true  -> force border when theme defines one
                    val widgetWantsBorder = widget.showBorder
                    val effectiveBorderColor = when (widgetWantsBorder) {
                        false -> null
                        true, null -> themeBorderColor
                    }
                    val effectiveBorderWidth = when (widgetWantsBorder) {
                        false -> 0.dp
                        true, null -> themeBorderWidth
                    }

                    Box(
                        modifier = Modifier
                            .weight(span.toFloat())
                            .padding(horizontal = gap / 2)
                            .clip(cardShape)
                            .let { base ->
                                if (effectiveBorderColor != null && effectiveBorderWidth > 0.dp) {
                                    base.border(effectiveBorderWidth, effectiveBorderColor, cardShape)
                                } else base
                            }
                            .background(cardBg)
                            .clickable { dispatch(widget.onClick) }
                            .padding(8.dp)
                    ) {
                        RenderNodeView(widget.render, theme, asset, dispatch)
                    }
                }
                // If total span is less than columns, pad remaining space for even spacing
                val remainingSpan = (columns - totalSpan).coerceAtLeast(0)
                repeat(remainingSpan) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}
