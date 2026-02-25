package com.linkly.idlescreen.phone.app

import android.R
import android.util.Log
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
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
import com.linkly.idlescreen.phone.app.DateConfig
import com.linkly.idlescreen.phone.app.TimeConfig
import com.linkly.idlescreen.phone.components.resolveThemeColor
import com.linkly.idlescreen.phone.components.toColor
import com.linkly.idlescreen.phone.components.toCompose
import com.linkly.idlescreen.phone.plugin.BaseModule.Companion.LocalDispatch
import com.linkly.idlescreen.phone.plugin.PluginManager
import kotlin.collections.forEach
import kotlin.collections.forEachIndexed
import kotlin.collections.orEmpty
import kotlin.compareTo
import kotlin.text.get
import kotlin.text.orEmpty


private val targetWidgetWidth: Dp = 110.dp
fun getWidgetWidth(): Dp = targetWidgetWidth

//--- Helper to apply alpha and rotation modifiers based on widget configuration
private fun getIconModifierForWidgets(alpha: Float?, rotationDegrees: Float?, greyedOut: Boolean?): Modifier{

    val effectiveAlpha: Float? = when {
        alpha != null -> alpha
        greyedOut == true -> 0.35f
        else -> null
    }

   return Modifier
        .then(if (effectiveAlpha != null) Modifier.alpha(effectiveAlpha) else Modifier)
        .then(if (rotationDegrees != null) Modifier.rotate(rotationDegrees) else Modifier)

}



@Composable
fun rememberWidgetGridAutoColumns( ): Int {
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
    RenderNodeView(node = node, theme = theme)
}

@Composable
private fun RenderNodeView(
    node: RenderNode,
    theme: IdleScreenLayout,
) {
    val dispatch = LocalDispatch.current//  PluginManager.dispatch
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
    fun renderDateTimeNode(cfg: RenderDateTimeConfig?) {
        TimeDateBlock(
            theme = theme,
            // Define Possible Overrides to the theme
            dateFormat = cfg?.timeFormat,
            timeFormat = cfg?.timeFormat,
            dateAboveTime = cfg?.dateAboveTime,
            showDate = cfg?.showDate,
            showTime = cfg?.showTime
        )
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

            // Draw a Header To Body Divider if required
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
        }
    }


    @Composable
    fun renderIconOrEmoji(node: RenderIconEmojiConfig) {
        val icon = node.icon?.takeIf { it.isNotBlank() } ?: return

        val iconSize = node.iconSizeDp.dp

        val alignment: Alignment =
            if (node.centred) Alignment.Center else Alignment.CenterStart

        val iconModifier = getIconModifierForWidgets(node.alpha, node.rotationDegrees, node.greyedOut)

        val clickableModifier = if (node.onClick != null) {
            Modifier.clickable { dispatch(node.onClick) }
        } else {
            Modifier
        }

        Box(
            modifier = clickableModifier,
            contentAlignment = alignment
        ) {
            SimpleIconOrEmoji(
                iconValue = icon,
                size = iconSize,
                modifier = iconModifier
            )
        }
    }

    @Composable
    fun renderImageNode(node: RenderNode) {
        val cfg = node.imageConfig ?: return
        val raw = cfg.file?.trim().orEmpty()
        if (raw.isBlank()) return

        val looksLikePath = raw.contains('/') || raw.contains('.')

        val shape = when (cfg.shape) {
            "CIRCLE"  -> androidx.compose.foundation.shape.CircleShape
            "ROUNDED" -> RoundedCornerShape((cfg.cornerRadiusDp ?: 8).dp)
            else      -> null
        }

        val scale = when (cfg.contentScale?.name?.uppercase()) {
            "CROP"        -> ContentScale.Crop
            "FILL_WIDTH"  -> ContentScale.FillWidth
            "FILL_HEIGHT" -> ContentScale.FillHeight
            "FILL_BOUNDS" -> ContentScale.FillBounds
            else          -> ContentScale.Fit
        }

        fun Modifier.clickIfNeeded(): Modifier =
            if (node.onClick != null) clickable { dispatch(node.onClick) } else this

        fun Modifier.clipIfNeeded(): Modifier =
            if (shape != null) clip(shape) else this

        @Composable
        fun RenderImage(mod: Modifier, contentScale: ContentScale) {
            if (looksLikePath) {
                val path = asset(raw)
                if (path != null) {
                    AsyncImage(
                        model = path,
                        contentDescription = null,
                        modifier = mod,
                        contentScale = contentScale
                    )
                } else {
                    Box(mod, contentAlignment = Alignment.Center) {
                        Text("[missing image]", color = Color.White.copy(alpha = 0.7f))
                    }
                }
            }
            else
            {
                val iconSize = (cfg.heightDp ?: 24).dp
                // Emoji / text icon
                Box(mod, contentAlignment = Alignment.Center) {
                    SimpleIconOrEmoji(iconValue = raw, size = iconSize) // overwritten by parent size visually
                }
            }
        }

        if (cfg.fullWidth == true) {
            val h = (cfg.heightDp ?: 120).dp

            val mod = Modifier
                .fillMaxWidth()
                .height(h)
                .clickIfNeeded()
                .clipIfNeeded()

            // Default banners to Crop unless explicitly set
            val bannerScale =
                if (cfg.contentScale == null || cfg.contentScale == ImageContentScale.FIT) ContentScale.Crop
                else scale

            RenderImage(mod, bannerScale)
        }
        else
        {
            val h = (cfg.heightDp ?: 120).dp
            val w = (cfg.widthDp ?: 120).dp

            val mod = Modifier
                    .height(h)
                    .width(w)
                    .clickIfNeeded()
                    .clipIfNeeded()

            RenderImage(mod, scale)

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
        Column(modifier = Modifier.fillMaxWidth()) {
            val items = cfg.items
            if (items.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items.forEachIndexed { index, choice ->
                        if (index > 0) Spacer(modifier = Modifier.width(gap))

                        val iconModifier = getIconModifierForWidgets(choice.alpha, choice.rotationDegrees, choice.greyedOut)
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                        dispatch(choice.onClick)
                                }
                        ) {
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                SimpleIconOrEmoji(
                                    modifier = iconModifier,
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

            val textPosition = theme.style.badgeBar?.textPosition ?: IconTextPosition.BELOW

            BadgeIconGrid(
                badges = badges,
                iconSize = iconSizeDp,
                idleTextStyle = textStyle,
                textPosition = textPosition,
                theme = theme,
                themeDotStyle = themeDotStyle,
                centerRows = true
            )
        }
    }

    @Composable
    fun CarouselNodeView(
        node: RenderNode,
        theme: IdleScreenLayout,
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
                RenderNodeView(slides[currentIndex], theme)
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
        RenderType.ICON ->{
            renderIconOrEmoji(node.icon ?: return)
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
                    RenderNodeView(child, theme)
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
                    RenderNodeView(child, theme)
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
                node.header?.let { RenderNodeView(it, theme) }
                node.rows.orEmpty().forEach { row ->
        //            Spacer(Modifier.height(4.dp))
                    RenderNodeView(row, theme)
                }
                node.footer?.let {
              //     Spacer(Modifier.height(4.dp))
                    RenderNodeView(it, theme)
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
            IconRowRenderer(node)
        }
        RenderType.BADGE_LIST -> {
            renderBadgeList(node)
        }
        RenderType.TABLE -> {
            renderTableNode(node)
        }
        RenderType.DATE_TIME -> {
            renderDateTimeNode(node.dateTime)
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
          //  node.carousel?.let { CarouselNodeView(it, theme, asset, dispatch) }
           CarouselNodeView(node, theme, dispatch)
        }
        RenderType.QR_CODE -> {
            renderQrCodeNode(node)
        }
        RenderType.CARD_LOGO_SECTION->{
            val cfg = node.cardLogo ?: return

            Log.d("WidgetGrid", "Rendering CARD_LOGO_SECTION with ${cfg.iconSizeDp}")

            val items: List<IconText> = cfg.icons.orEmpty()
            if (items.isEmpty()) return

            CardLogoSection(
                theme = theme,
                statusBar = StatusBarPayload(
                    cardLogos = StatusBarCardLogos( items = items)
                ),
                position = CardLogoPosition.NONE,  // Not used in this...
                padding = 2.dp,
                forcedDraw = true,
                forcedSize = cfg.iconSizeDp,
                autoScroll = cfg.scroll,
            )
        }
    }
}

@Composable
fun WidgetGrid(
    theme: IdleScreenLayout,
    widgets: List<WidgetPayload>,
    useSecondaryScreen: Boolean = false,
    columnsOverride: Int? = null,
) {
    val section = theme.style.secondaryScreen
        ?.takeIf { useSecondaryScreen }
        ?.widgetSectionContainer
        ?: theme.style.widgetSectionContainer
    val outerPadding = (section.paddingDp?.dp) ?: 2.dp
    val gap = (section.gapDp?.dp) ?: 4.dp


    val sectionBg = section.background
        .let { raw -> theme.resolveThemeColor(raw) ?: raw.toColor() }
    val sectionTopRadius = (section.topCornerRadiusDp ?: section.cornerRadiusDp).dp
    val sectionBottomRadius = (section.bottomCornerRadiusDp ?: section.cornerRadiusDp).dp
    val sectionShape = RoundedCornerShape(
        topStart = sectionTopRadius,
        topEnd = sectionTopRadius,
        bottomStart = sectionBottomRadius,
        bottomEnd = sectionBottomRadius
    )
    val sectionBorderColor = section.borderColor?.let { raw -> theme.resolveThemeColor(raw) ?: raw.toColor() }
    val sectionBorderWidth = section.borderWidthDp.dp

    var ws = theme.style.widgets
    if (useSecondaryScreen) {
        ws = theme.style.secondaryScreen?.widgets ?: ws
    }

    // --- Columns ---
    // Behaviour:
    // - Each column is at least targetWidgetWidth.
    // - If the container has extra width, columns expand evenly to fill it.
    // - Side panes can force a column count via columnsOverride.
    val minCellWidth = getWidgetWidth()

    // Normalize spans: -1 means full-width (columns), otherwise clamp to [1, columns]
    data class NormalizedWidget(
        val payload: WidgetPayload,
        val span: Int
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .clip(sectionShape)
            .let { base ->
                if (sectionBorderColor != null && sectionBorderWidth > 0.dp) {
                    base.border(sectionBorderWidth, sectionBorderColor, sectionShape)
                } else base
            }
            .background(sectionBg)
    ) {
        val availableWidth = this.maxWidth

        val columns = remember(availableWidth, columnsOverride) {
            val raw = columnsOverride?.coerceAtLeast(1)
                ?: (availableWidth / minCellWidth).toInt().coerceAtLeast(1)
            raw
        }

        val normalized = widgets.map { w ->
            val requested = if (w.spanColumns == -1) columns else w.spanColumns
            val span = requested.coerceIn(1, columns)

            NormalizedWidget(
                payload = if (span != w.spanColumns) w.copy(spanColumns = span) else w,
                span = span
            )
        }

        fun buildPackedRows(items: List<NormalizedWidget>): List<List<NormalizedWidget>> {
            val remaining = items.toMutableList()
            val rows = mutableListOf<List<NormalizedWidget>>()
            while (remaining.isNotEmpty()) {
                var used = 0
                val row = mutableListOf<NormalizedWidget>()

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

        // Compute the actual cell width:
        // - at least minCellWidth
        // - expand to fill availableWidth (minus outerPadding and per-item gaps)
        val effectiveInnerWidth = (availableWidth - (outerPadding * 2)).coerceAtLeast(0.dp)

        // Total horizontal gap inside a full row (columns widgets => columns * (gap) from padding(left+right)).
        // Each widget has padding(horizontal = gap/2) on both sides => total gap per widget = gap.
        val totalGapWidth = gap * columns
        val widthForCells = (effectiveInnerWidth - totalGapWidth).coerceAtLeast(0.dp)

        val cellWidth = (widthForCells / columns).coerceAtLeast(minCellWidth)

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
                    rowWidgets.forEach { item ->
                        val widget = item.payload
                        val span = item.span
                        val w = cellWidth * span

                        RenderWidget(
                            widget = widget,
                            theme = theme,
                            modifier = Modifier
                                .width(w)
                                .padding(horizontal = gap / 2),
                            contentPadding = 8.dp,
                            clickable = true,
                            widgetStyle = ws,
                        )
                    }
                }
            }
        }
    }
}



@Composable
fun RenderWidget(
    widget: WidgetPayload,
    theme: IdleScreenLayout,
    modifier: Modifier = Modifier,
    contentPadding: Dp = 8.dp,
    clickable: Boolean = true,
    widgetStyle: WidgetsStyle = theme.style.widgets,
) {
    val ws = widgetStyle


    val defaultCardBg =
        ws.background?.let { raw -> theme.resolveThemeColor(raw) ?: raw.toColor() }
            ?: Color.Transparent

    val cardBg = widget.backgroundColor
        ?.let { raw -> theme.resolveThemeColor(raw) ?: raw.toColor() }
        ?: defaultCardBg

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

    // Per-widget border override logic (same as your grid)
    val widgetWantsBorder = widget.showBorder
    val effectiveBorderColor = when (widgetWantsBorder) {
        false -> null
        true, null -> themeBorderColor
    }
    val effectiveBorderWidth = when (widgetWantsBorder) {
        false -> 0.dp
        true, null -> themeBorderWidth
    }

    val clickMod =
        if (clickable && widget.onClick != null) Modifier.clickable { PluginManager.dispatch(widget.onClick) }
        else Modifier

    Box(
        modifier = modifier
            .clip(cardShape)
            .let { base ->
                if (effectiveBorderColor != null && effectiveBorderWidth > 0.dp) {
                    base.border(effectiveBorderWidth, effectiveBorderColor, cardShape)
                } else base
            }
            .background(cardBg)
            .then(clickMod)
            .padding(contentPadding)
    ) {
        RenderNodeView(widget.render, theme) // <- see note below
    }
}

