package com.linkly.idlescreen.phone.app

import android.R
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Divider
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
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
import kotlin.compareTo
import kotlin.text.get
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
fun WidgetGridRenderNodeViewBridge(
    node: RenderNode,
    theme: IdleScreenLayout,
    asset: (String?) -> String?,
    dispatch: (Action?) -> Unit,
) {
    RenderNodeView(node = node, theme = theme, asset = asset, dispatch = dispatch)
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
    fun resolveTextStyleRef( ref: String?, fallback: TextStyle? = null ): TextStyle {
        return theme.resolveTextStyle(ref)
            ?: fallback
            ?: getDefaultTextStyle()
    }

    @Composable
    fun renderTextNode(node: RenderNode) {
        val cfg = node.textConfig
        val ts = resolveNodeTextStyle(node)
        val align = when (cfg?.textAlignment ?: TextAlignment.START) {
            TextAlignment.START  -> androidx.compose.ui.text.style.TextAlign.Start
            TextAlignment.CENTER -> androidx.compose.ui.text.style.TextAlign.Center
            TextAlignment.END    -> androidx.compose.ui.text.style.TextAlign.End
        }

        val textValue = cfg?.text ?: node.text.orEmpty()

        // Allow per-node overrides for base and minimum font size, but otherwise
        // derive them from the style.fontSize string.
        val styleBaseSize = parseSpToInt(ts.fontSize, 14)
        val requestedSizeSp = cfg?.fontSize?.let { override ->
            parseSpToInt(override, styleBaseSize)
        } ?: styleBaseSize
        val minSizeSp = cfg?.minFontSize?.let { override ->
            parseSpToInt(override, requestedSizeSp)
        } ?: requestedSizeSp

        val useAutoShrink = cfg?.autoShrink == true


        if (useAutoShrink) {
            AutoShrinkText(
                text = textValue,
                style = ts,
                theme = theme,
              //  baseFontSizeSp = requestedSizeSp,
              //  minFontSizeSp = minSizeSp,
                modifier = Modifier.fillMaxWidth(),
                textAlign = align,
                overrideColor = cfg?.color,
                overrideFontSizeSp = cfg?.fontSize,

            )
        } else {
            ThemedText(
                text = textValue,
                style = ts,
                theme = theme,
                modifier = Modifier.fillMaxWidth(),
                textAlign = align,
                maxLines = cfg?.maxLines ?: Int.MAX_VALUE,

                overrideColor = cfg?.color,
                overrideFontSizeSp = cfg?.fontSize,


            )
        }
    }

    @Composable
    fun renderPlusMinusRow(node: RenderNode) {
        val cfg = node.plusMinus ?: return

        // Label style for the center label
        val labelStyle = resolveTextStyleRef(cfg.labelTextStyleRef)
        val buttonTextStyle = resolveTextStyleRef(cfg.labelTextStyleRef)

        // Effective labels for minus/plus; allow emoji or custom strings, with sensible defaults.
        val minusText = cfg.minusLabel ?: "-"
        val plusText  = cfg.plusLabel  ?: "+"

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
                ThemedText(
                    text = minusText,
                    style = buttonTextStyle,
                    theme = theme,
                )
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
                    ThemedText(
                        text = label,
                        style = labelStyle,
                        theme = theme,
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
                ThemedText(
                    text = plusText,
                    style = buttonTextStyle,
                    theme = theme,
                )
            }
        }
    }

    @Composable
    fun renderDateTimeNode(cfg: RenderTextConfig?) {
        val timeStyleRef = cfg?.textStyleRef ?: theme.style.timeLine.textStyleRef
        val timeStyle = resolveTextStyleRef(timeStyleRef)

        val dateLineStyle = theme.style.dateLine
        val dateStyleRef = dateLineStyle.textStyleRef
        val dateStyle = resolveTextStyleRef(dateStyleRef)

        val align = when (cfg?.textAlignment ?: TextAlignment.CENTER) {
            TextAlignment.START  -> androidx.compose.ui.text.style.TextAlign.Start
            TextAlignment.CENTER -> androidx.compose.ui.text.style.TextAlign.Center
            TextAlignment.END    -> androidx.compose.ui.text.style.TextAlign.End
        }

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
                ThemedText(
                    text = currentDate,
                    style = dateStyle,
                    theme = theme,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = align,
                )
            }

            val trimmed = currentTime.trim()
            val lastSpace = trimmed.lastIndexOf(' ')
            val baseFontSizeSp = parseSpToInt(timeStyle.fontSize, 64)
            val suffixFontSizeSp = (baseFontSizeSp * 0.5f).toInt().coerceAtLeast(8)

            val annotatedTime: AnnotatedString = if (lastSpace > 0 && lastSpace < trimmed.lastIndex) {
                val head = trimmed.substring(0, lastSpace)
                val tail = trimmed.substring(lastSpace + 1)
                if (tail.length in 1..3) {
                    buildAnnotatedString {
                        append(head)
                        append(" ")
                        pushStyle(
                            SpanStyle(
                                fontSize = suffixFontSizeSp.sp,
                                fontWeight = timeStyle.fontWeight.toCompose(),
                            )
                        )
                        append(tail)
                        pop()
                    }
                } else {
                    AnnotatedString(trimmed)
                }
            } else {
                AnnotatedString(trimmed)
            }

            ThemedText(
                text = annotatedTime.toString(),
                style = timeStyle,
                theme = theme,
                modifier = Modifier.fillMaxWidth(),
                textAlign = align,
            )

            if (showDate && !dateAboveTime) {
                ThemedText(
                    text = currentDate,
                    style = dateStyle,
                    theme = theme,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = align,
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

        val cellBorderColorAsString = cfg.cellBorderColor ?: "white"
        val cellBorderColor: Color =
            theme.resolveThemeColor(cellBorderColorAsString)
                ?: cellBorderColorAsString.toColor()
                ?: Color.White.copy(alpha = 0.4f)

        val cellBorderWidth = cfg.cellBorderWidth?.dp ?:0.5.dp

        // Optional max visible body rows before we start scrolling the body.
        val maxBodyRows = cfg.maxBodyRows?.takeIf { it > 0 }

        val headerStyleCfg = resolveTextStyleRef(cfg.headerTextStyleRef)
        val bodyStyleBase = resolveTextStyleRef(cfg.bodyTextStyleRef)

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
                    .background(Color.White.copy(alpha = 0.16f))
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

                    ThemedText(
                        text = h,
                        style = headerStyleCfg,
                        theme = theme,
                        modifier = cellModifier,
                        textAlign = headerTextAlign,
                        maxLines = if (allowWrap) Int.MAX_VALUE else 1,
                        softWrap = allowWrap,
                    )
                }

            }


            @Composable
            fun TableBody(bodyRows: List<List<String>>) {
                val bodyFontSizeStr = cfg.fontSize ?: bodyStyleBase.fontSize
                val bodyStyle = bodyStyleBase.copy(fontSize = bodyFontSizeStr)

                val alternateRowHighlight = cfg.alternateRowHighlight == true

                bodyRows.forEachIndexed { rowIndex, rowValues ->
                    val rowBgColour: Color =
                        if (alternateRowHighlight && rowIndex % 2 == 0) {
                            // lighter than header (header is alpha 0.15f)
                            Color.Transparent

                        } else {
                            Color.White.copy(alpha = 0.06f)
                        }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(rowBgColour)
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

                            ThemedText(
                                text = cellText,
                                style = bodyStyle,
                                theme = theme,
                                modifier = cellModifier,
                                textAlign = textAlign,
                                maxLines = if (allowWrap) Int.MAX_VALUE else 1,
                                softWrap = allowWrap,
                            )
                        }
                    }
                }
            }


            val dividerThickness = cfg.headerDividerThicknessDp?.dp ?: 0.dp
            if (dividerThickness != 0.dp) {
                ThemedDivider(
                    color = cfg.cellBorderColor,
                    theme = theme,
                    thickness = dividerThickness
                )

            }

            val shouldScroll = cfg.allowScroll == true && maxBodyRows != null && rows.size > maxBodyRows
            val bodyRows =
                if (maxBodyRows != null && rows.size > maxBodyRows)
                    rows.takeLast(maxBodyRows)
                else
                    rows

            if (shouldScroll) {
                val scrollState = rememberScrollState()
                val density = androidx.compose.ui.platform.LocalDensity.current

                val rowVerticalPadding = 4.dp // you use padding(vertical = 2.dp)
                val lineHeightSpInt = parseSpToInt(bodyStyleBase.lineHeight ?: bodyStyleBase.fontSize, 14)
                val lineHeightDp = with(density) { lineHeightSpInt.sp.toDp() }
                val estimatedRowHeightDp = lineHeightDp + rowVerticalPadding + 2.dp

                val bodyMaxHeight = estimatedRowHeightDp * maxBodyRows!!

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = bodyMaxHeight)
                        .verticalScroll(scrollState)
                ) {
                    Column { TableBody(bodyRows) }   // <-- keep ALL rows
                }
            } else {
                TableBody(bodyRows)
            }



//            if (maxBodyRows != null && effectiveRows.size >= maxBodyRows) {
//                val scrollState = rememberScrollState()
//
//                LaunchedEffect(effectiveRows.size) {
//                    scrollState.scrollTo(Int.MAX_VALUE)
//                }
//
//                Box(
//                    modifier = Modifier
//                        .fillMaxWidth()
//                        .verticalScroll(scrollState)
//                ) {
//                    Column {
//                        TableBody(effectiveRows)
//                    }
//                }
//            } else {
//                TableBody(effectiveRows)
//            }
        }
    }

    @Composable
    fun renderImageNode(node: RenderNode) {
        val imageCfg = node.imageConfig
        val raw = imageCfg?.file ?: return
        // Heuristic: if it looks like an asset path (contains '/' or '.'), treat as image asset,
        // otherwise treat as an emoji/text icon rendered at the requested size.
        val looksLikePath = raw.contains('/') || raw.contains('.')


        val shape = when (imageCfg.shape) {
            "CIRCLE"  -> androidx.compose.foundation.shape.CircleShape
            "ROUNDED" -> RoundedCornerShape((imageCfg.cornerRadiusDp ?: 8).dp)
            else       -> null
        }

        val scale = when (imageCfg.contentScale?.name?.uppercase()) {
            "CROP"        -> ContentScale.Crop
            "FILL_WIDTH"  -> ContentScale.FillWidth
            "FILL_HEIGHT" -> ContentScale.FillHeight
            "FILL_BOUNDS" -> ContentScale.FillBounds
            else           -> ContentScale.Fit
        }

     //   val widthMode = imageCfg.widthMode ?: "ICON"

        val fullWidth = imageCfg.fullWidth ?: false


        val baseClickable: Modifier.() -> Modifier = {
            if (node.onClick != null) {
                this.clickable { dispatch(node.onClick) }
            } else this
        }

        // Banner / non-icon image: fill width of the parent and use an explicit height.
        //if (widthMode == "BANNER" || widthMode == "FULL_WIDTH") {

        if (fullWidth) {
            val bannerHeight = (imageCfg?.heightDp ?: 120).dp
            val base = Modifier
                .fillMaxWidth()
                .height(bannerHeight)
                .baseClickable()
            val modifier = if (shape != null) base.clip(shape) else base

            if (looksLikePath) {
                val path = asset(raw)
                if (path != null) {
                    AsyncImage(
                        model = path,
                        contentDescription = null,
                        modifier = modifier,
                        // Default to Crop for banners when contentScale not explicitly set
                        contentScale = if (imageCfg?.contentScale == ImageContentScale.FIT || imageCfg?.contentScale == null)
                            ContentScale.Crop
                        else
                            scale
                    )
                } else {
                    // Asset couldn't be resolved; render a visible placeholder instead of a blank box.
                    Box(modifier = modifier, contentAlignment = Alignment.Center) {
                        Text(
                            text = "[missing image]",
                            color = Color.White.copy(alpha = 0.7f)
                        )
                    }
                }
            } else {
                // Treat as a large emoji/text icon centered in the banner box.
                Box(modifier = modifier, contentAlignment = Alignment.Center) {
                    SimpleIconOrEmoji(
                        iconValue = raw,
                        size = bannerHeight,
                    )
                }
            }
        }
        else {
            // ICON-style image: prefer explicit dp hints for size when present.
            val sz: Dp = (imageCfg.size ?: 32.dp) as Dp
            val iconModifier = Modifier.baseClickable()

            Box(modifier = iconModifier) {

                if (looksLikePath) {
                    val path = asset(raw)
                    if (path != null) {
                        AsyncImage(
                            model = path,
                            contentDescription = null,
                            modifier = iconModifier.size(sz),
                            contentScale = scale
                        )
                    } else {
                        // Asset couldn't be resolved; placeholder
                        Text(
                            text = "[img]",
                            color = Color.White.copy(alpha = 0.7f)
                        )
                    }
                } else {
                    SimpleIconOrEmoji(
                        iconValue = raw,
                        size = sz,
                    )

                }

            }
        }
    }

    @Composable
    fun renderProgressBarNode(node: RenderNode) {

        val pbCfg = node.progressBarConfig
        val raw = pbCfg?.value ?: 0.0
        val min = pbCfg?.minValue ?: 0.0
        val max = pbCfg?.maxValue ?: 100.0
        val fraction = if (max > min) {
            ((raw - min) / (max - min)).coerceIn(0.0, 1.0).toFloat()
        } else 0f

        Column {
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
            val wantLabels = pbCfg?.showRangeLabels ?: true
            if (wantLabels && max > min) {

                val labelsStyle = pbCfg?.labelTextStyleRef ?.let { ref -> theme.resolveTextStyle(ref) } ?: getDefaultTextStyle()

                Spacer(Modifier.height(2.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ThemedText(
                        text = min.toInt().toString(),
                        style = labelsStyle,
                        theme = theme,
                    )
                    ThemedText(
                        text = raw.coerceIn(min, max).toInt().toString(),
                        style = labelsStyle,
                        theme = theme,
                    )
                    ThemedText(
                        text = max.toInt().toString(),
                        style = labelsStyle,
                        theme = theme,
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
        val iconSize = metricCfg?.iconSizeDp?.dp ?: 24.dp

        val labelStyle: TextStyle = resolveTextStyleRef(metricCfg?.labelTextStyleRef, ts)
        val valueStyle: TextStyle = resolveTextStyleRef(metricCfg?.valueTextStyleRef, ts)

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Optional icon or emoji on the left
            metricCfg?.icon?.let { iconValue ->
                SimpleIconOrEmoji(
                    iconValue = iconValue,
                    size = iconSize,
                )
                Spacer(Modifier.width(8.dp))
            }

            // Label on the left
            metricCfg?.label?.let { label ->
                ThemedText(
                    text = label,
                    style = labelStyle,
                    theme = theme,
                )
            }

            Spacer(Modifier.weight(1f))

            // Value on the right
            metricCfg?.value?.let { v ->
                ThemedText(
                    text = v,
                    style = valueStyle,
                    theme = theme,
                )
            }
        }
    }

    @Composable
    fun renderToggleRow(node: RenderNode) {
        val cfg = node.toggle ?: return
        val labelStyle: TextStyle = resolveTextStyleRef(cfg.labelTextStyleRef)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            ThemedText(
                text = cfg.label,
                style = labelStyle,
                theme = theme,
                modifier = Modifier.weight(1f),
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

    @Composable
    fun renderIconChooserRow(node: RenderNode) {
        val cfg = node.iconChooser ?: return
        val iconSize = (cfg.iconSizeDp ?: 32).dp
        val gap = (cfg.gapDp ?: 8).dp

        // Resolve label text style for choices, if provided; otherwise fall back to default.

        val labelStyle: TextStyle = resolveTextStyleRef(cfg.textStyleRef)

//        val labelStyle: TextStyle = cfg.textStyleRef?.let { ref ->
//            theme.resolveTextStyle(ref)
//        } ?: getDefaultTextStyle()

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
                                ThemedText(
                                    text = lbl,
                                    style = labelStyle,
                                    theme = theme,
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
    }

    @Composable
    fun renderBadgeList(node: RenderNode){
        // Render a list of AppLineBadge entries inside a widget using the shared BadgeIconGrid.
        val badges = node.badges.orEmpty()
        if (badges.isNotEmpty()) {
            // If node.badgeIconSizeDp is provided, use it; otherwise fall back to 24.dp.
            val iconSizeDp = (node.badgeIconSizeDp ?: 24).dp

            // Resolve the badge text style from the theme instead of casting the ref string.
            val textStyleRef = theme.style.badgeBar?.badge?.textStyleRef
            val textStyle = resolveTextStyleRef(textStyleRef)
            // Resolve dot style for badges inside widgets from the theme if available.
            val themeDotStyle: BadgeDotStyle? = theme.style.badgeDot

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

    @Composable
    fun CarouselNodeView(
        node: RenderNode,
        theme: IdleScreenLayout,
        asset: (String?) -> String?,
        dispatch: (Action?) -> Unit,
    ) {
        val cfg = node.carousel
        val slides: List<RenderNode> = cfg?.slides?.takeIf { it.isNotEmpty() }
            ?: node.children.orEmpty()

        if (slides.isEmpty()) return

        val initial = (cfg?.initialIndex ?: 0).coerceIn(0, slides.lastIndex)
        var currentIndex by remember { mutableStateOf(initial) }

        // Optional auto-scroll: when autoScrollMs > 0, advance to the next slide on a timer.
        val autoScrollMs = cfg?.autoScrollMs?.takeIf { it > 0 }
        if (autoScrollMs != null && slides.size > 1) {
            LaunchedEffect(slides.size, autoScrollMs) {
                while (true) {
                    kotlinx.coroutines.delay(autoScrollMs)
                    currentIndex = (currentIndex + 1) % slides.size
                }
            }
        }

        // Height behaviour:
        // - heightDp > 0  -> use that fixed height for all slides.
        // - heightDp == 0 -> approximate tallest slide height (e.g. 120.dp).
        // - heightDp null -> no explicit height; size follows current slide.
        val targetHeightDp: Dp? = when (cfg?.heightDp) {
            null -> null
            in Int.MIN_VALUE..-1 -> null
            0 -> remember(slides) { 120.dp }
            else -> (cfg.heightDp!!.coerceAtLeast(0)).dp
        }

        Column(modifier = Modifier.fillMaxWidth()) {
            val contentModifier = if (targetHeightDp != null) {
                Modifier
                    .fillMaxWidth()
                    .height(targetHeightDp)
            } else {
                Modifier.fillMaxWidth()
            }

            // IMPORTANT: do not wrap this Box in a clickable for the carousel node
            // when we want per-slide click actions. RenderNodeView will honour
            // each slide's own onClick.
            Box(modifier = contentModifier) {
                RenderNodeView(slides[currentIndex], theme, asset, dispatch)
            }

            if (cfg?.showIndicators == true && slides.size > 1) {
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    slides.indices.forEach { i ->
                        val isActive = i == currentIndex
                        val size = if (isActive) 8.dp else 6.dp
                        val color = if (isActive) Color.White else Color.White.copy(alpha = 0.4f)
                        Box(
                            modifier = Modifier
                                .size(size)
                                .clip(CircleShape)
                                .background(color)
                        )
                        if (i != slides.lastIndex) Spacer(Modifier.width(4.dp))
                    }
                }
            }
        }
    }

    @Composable
    fun renderQrCodeNode(node: RenderNode) {
        val cfg = node.qrCode ?: return
        val url = cfg.url
        if (url.isBlank()) return

        val sizeDp = (cfg.sizeDp ?: 160).dp

        // Alignment behaviour: default CENTER when block-level, START when inline.
        val isInline = cfg.inline == true
        val horizAlign = cfg.horizontalAlignment ?: if (isInline) TextAlignment.START else TextAlignment.CENTER

        val arrangement = when (horizAlign) {
            TextAlignment.START  -> Arrangement.Start
            TextAlignment.CENTER -> Arrangement.Center
            TextAlignment.END    -> Arrangement.End
        }

        if (isInline) {
            // Inline QR: parent row/flow controls placement; QRCode just draws the box.
            QRCode(
                url = url,
                size = sizeDp,
                contentDescription = cfg.url,
                inline = true,
            )
        } else {
            // Block-level QR: we wrap in a Row to control left/center/right alignment.
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = arrangement,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                QRCode(
                    url = url,
                    size = sizeDp,
                    contentDescription = cfg.url,
                    inline = false,
                )
            }
        }
    }

    @Composable
    fun RenderDivider(node: RenderNode) {
        val cfg: RenderDividerConfig = node.divider ?: RenderDividerConfig()
        val thickness: Dp = cfg.thicknessDp.coerceAtLeast(1).dp
        val startInset: Dp = (cfg.startInsetDp ?: 0).dp
        val endInset: Dp = (cfg.endInsetDp ?: 0).dp
        val dc = cfg.color ?: "white"
        ThemedDivider(
            thickness = thickness,
            color = dc,
            startInset = startInset,
            endInset = endInset,
            paddingTopDp = cfg.paddingTopDp.dp,
            paddingBottomDp = cfg.paddingBottomDp.dp,
            theme = theme
        )
    }

    when (node.type) {
        RenderType.TEXT -> {
            renderTextNode(node)
        }
        RenderType.IMAGE -> {
            renderImageNode(node)
        }
        RenderType.DIVIDER ->{
            RenderDivider(node)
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
            IconRowRenderer(node) { iconPath -> asset(iconPath) }
        }
        RenderType.BADGE_LIST -> {

            renderBadgeList(node)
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
        RenderType.CAROUSEL -> {
            CarouselNodeView(node, theme, asset, dispatch)
        }
        RenderType.QR_CODE -> {
            renderQrCodeNode(node)
        }
    }
}

@Composable
fun WidgetGrid(
    theme: IdleScreenLayout,
    widgets: List<WidgetPayload>,
    asset: (String?) -> String?,
    dispatch: (Action?) -> Unit,
    useSecondaryScreen: Boolean = false,
    ) {
    val section = theme.style.secondaryScreen
        ?.takeIf { useSecondaryScreen }
        ?.widgetSectionContainer
        ?: theme.style.widgetSectionContainer
    val outerPadding = (section.paddingDp?.dp) ?: 2.dp
    val gap = (section.gapDp?.dp) ?: 4.dp


    var ws = theme.style.widgets
    if (useSecondaryScreen) {
        ws = theme.style.secondaryScreen?.widgets ?: ws
    }

    // Use widget card style from theme so cards stand out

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
