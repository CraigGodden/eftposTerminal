package com.linkly.idlescreen.phone.app

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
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
    when (node.type) {
        RenderType.TEXT -> {
            Text(
                node.text.orEmpty(),
                fontSize = 14.sp,
                fontWeight = FontWeight.Normal,
                color = Color.White
            )
        }
        RenderType.IMAGE -> {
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
            val raw = node.value ?: 0.0
            val min = node.minValue ?: 0.0
            val max = node.maxValue ?: 100.0
            val fraction = if (max > min) {
                ((raw - min) / (max - min)).coerceIn(0.0, 1.0).toFloat()
            } else 0f

            Column {
                // Main label above the bar (optional)
                node.text?.takeIf { it.isNotBlank() }?.let { label ->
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
        RenderType.METRIC_ROW -> {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Optional icon on the left
                node.metricIcon?.let { iconPath ->
                    val resolved = asset(iconPath)
                    if (resolved != null) {
                        SimpleSquareImage(resolved, 24.dp)
                        Spacer(Modifier.width(8.dp))
                    }
                }

                // Label on the left
                node.metricLabel?.let { label ->
                    Text(
                        text = label,
                        color = Color.White,
                        fontSize = 12.sp
                    )
                }

                Spacer(Modifier.weight(1f))

                // Value on the right
                node.metricValue?.let { v ->
                    Text(
                        text = v,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
        RenderType.SECTION_HEADER -> {
            val ws = theme.style.widgets
            val tsRef = ws.sectionHeaderTextStyleRef
            val ts = tsRef
                ?.let { TextStyleKey.fromRef(it) }
                ?.let { key -> theme.style.textStyles.forKey(key) }
                ?: theme.style.textStyles.default

            Text(
                text = node.text.orEmpty(),
                fontSize = ts.fontSizeSp.sp,
                fontWeight = ts.fontWeight.toCompose(),
                color = ts.color.toColor().copy(alpha = ts.alpha.toFloat())
            )
            Spacer(Modifier.height(4.dp))
        }
        RenderType.ICON_ROW -> {
            // Reuse the shared IconRowRenderer from RenderHelpers for consistency.
            IconRowRenderer(node) { iconPath -> asset(iconPath) }
        }
        RenderType.BADGE_LIST -> {
            // Render a list of AppLineBadge entries inside a widget using the shared FlowingBadgeColumn.
            val badges = node.badges.orEmpty()
            if (badges.isNotEmpty()) {
                FlowingBadgeColumn(
                    badges = badges,
                    iconSize = 24.dp,
                    asset = asset,
                    dispatch = dispatch
                )
            }
        }
        RenderType.TABLE -> {
            val headers = node.tableHeaders.orEmpty()
            val rows = node.tableRows.orEmpty()
            val showBorders = node.tableShowBorders == true

            if (headers.isEmpty()) {
                return
            }

            // Compute column weights: use tableColumnWeights if provided and sized correctly,
            // otherwise default to equal weights (1f) for all columns.
            val weights: List<Float> = node.tableColumnWeights
                ?.takeIf { it.size == headers.size }
                ?.map { w -> if (w > 0f) w else 1f }
                ?: List(headers.size) { 1f }

            val cellBorderColor = Color.White.copy(alpha = 0.4f)
            val cellBorderWidth = 0.5.dp

            // Optional max visible body rows before we start scrolling the body.
            val maxBodyRows = node.tableMaxBodyRows?.takeIf { it > 0 }

            // Resolve text styles from theme using optional refs. We reuse the same
            // mapping as SECTION_HEADER, falling back to statusValue when unknown.
            fun resolveTextStyleRef(ref: String?) = theme.style.textStyles.forKey(TextStyleKey.fromRef(ref))

            val headerStyleCfg = resolveTextStyleRef(node.tableHeaderTextStyleRef)
            val bodyStyleCfg = resolveTextStyleRef(node.tableBodyTextStyleRef)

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

                        Text(
                            text = h,
                            fontSize = headerStyleCfg.fontSizeSp.sp,
                            fontWeight = headerStyleCfg.fontWeight.toCompose(),
                            color = headerStyleCfg.color.toColor().copy(alpha = headerStyleCfg.alpha.toFloat()),
                            modifier = cellModifier
                        )
                    }
                }

                @Composable
                fun TableBody(bodyRows: List<List<String>>) {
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

                                Text(
                                    text = cellText,
                                    fontSize = bodyStyleCfg.fontSizeSp.sp,
                                    fontWeight = bodyStyleCfg.fontWeight.toCompose(),
                                    color = bodyStyleCfg.color.toColor().copy(alpha = bodyStyleCfg.alpha.toFloat()),
                                    modifier = cellModifier
                                )
                            }
                        }
                    }
                }

                if (maxBodyRows != null && rows.size > maxBodyRows) {
                    val scrollState = rememberScrollState()
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(scrollState)
                    ) {
                        Column {
                            TableBody(rows)
                        }
                    }
                } else {
                    TableBody(rows)
                }
            }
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
    val defaultCardBg = ws.cardBackground.toColor()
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
                    val cardBg = widget.backgroundColor?.toColor() ?: defaultCardBg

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
