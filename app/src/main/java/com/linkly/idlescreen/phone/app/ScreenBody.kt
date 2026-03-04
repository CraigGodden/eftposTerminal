package com.linkly.idlescreen.phone.app

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.linkly.idlescreen.phone.components.resolveThemeColor
import com.linkly.idlescreen.phone.components.toColor
import com.linkly.idlescreen.phone.plugin.BaseModule.Companion.LocalTheme

/*

Screen Layout Options
- Portrait ( Do no use LEFT and RIGHT)
- Landscape ( Use LEFT and RIGHT for spacers or content)

┌─────────────────────────────────────────────────────┐
│             HEADER(always full width)               │
├─────────────────┬──────────────────┬────────────────┤
│                 │                  │                │
│   LEFT_PANE     │       BODY       │ RIGHT_PANE     │
│ (default to off)│                  │(default to off)│
│                 │                  │                │
├─────────────────┴──────────────────┴────────────────┤
│             FOOTER(always full width)               │
└─────────────────────────────────────────────────────┘

 */

enum class ScreenSection {
    HEADER,
    BODY,
    FOOTER,
    LEFT_PANE,
    RIGHT_PANE,
    NONE
}

typealias ScreenDrawCallback = @Composable (section: ScreenSection, modifier: Modifier, w: Dp?, h: Dp?) -> Unit
typealias ScreenSectionContent = @Composable (modifier: Modifier, availableWidth: Dp?, availableHeight: Dp?) -> Unit

@Composable
fun ScreenBody(
    header: ScreenSectionContent = { _, _, _ -> },

    body: ScreenSectionContent,
    footer: ScreenSectionContent = { _, _, _ -> },
    leftPaneContent: ScreenSectionContent = { _, _, _ -> },
    rightPaneContent: ScreenSectionContent = { _, _, _ -> },
    modifier: Modifier = Modifier,
    screenStyle: ScreenStyle
)
{
    val theme = LocalTheme.current
    val config = LocalConfiguration.current
    val screenTheme = screenStyle

    // This should cover the full screen so overlays (e.g. saleBanner) can show their own background on top.
    val screenStyle = screenTheme.style
    val bgRaw = screenStyle.background.trim().takeIf { it.isNotBlank() }
    val containerBg: Color = bgRaw
        ?.let { raw -> theme.resolveThemeColor(raw) ?: raw.toColor() }
        ?: Color.Transparent

    // Wallpaper from screen style
    val wallpaper = screenStyle.wallpaper.trim()

    val leftPaneStyle = screenTheme?.leftPane
    val rightPaneStyle = screenTheme?.rightPane
    val screenWidthDp = config.screenWidthDp.toFloat().takeIf { it > 0f } ?: 1f

    // widthDp wins, else widthPercent; clamp combined percent widths to max 80%
    fun resolvePaneWidthDp(style: ScreenSidePane?): Float? {
        if (style == null) return null
        val fixed = style.widthDp?.takeIf { it > 0 }
        if (fixed != null) return fixed.toFloat()
        val p = style.widthPercent?.takeIf { it > 0f }
        if (p != null) {
            val clamped = p.coerceIn(0f, 1f)
            return clamped * screenWidthDp
        }
        return null
    }

    val rawLeftWidthDp = resolvePaneWidthDp(leftPaneStyle)
    val rawRightWidthDp = resolvePaneWidthDp(rightPaneStyle)

    val leftIsPercent = (leftPaneStyle?.widthDp ?: 0) <= 0 && (leftPaneStyle?.widthPercent ?: 0f) > 0f
    val rightIsPercent = (rightPaneStyle?.widthDp ?: 0) <= 0 && (rightPaneStyle?.widthPercent ?: 0f) > 0f

    val maxPercentTotal = 0.80f

    val (finalLeftWidthDp, finalRightWidthDp) = if (leftIsPercent || rightIsPercent) {
        val leftP = (leftPaneStyle?.widthPercent ?: 0f).coerceIn(0f, 1f)
        val rightP = (rightPaneStyle?.widthPercent ?: 0f).coerceIn(0f, 1f)
        val sum = leftP + rightP

        if (sum > maxPercentTotal) {
            val scale = maxPercentTotal / sum
            (leftP * scale * screenWidthDp) to (rightP * scale * screenWidthDp)
        } else {
            (rawLeftWidthDp ?: 0f) to (rawRightWidthDp ?: 0f)
        }
    } else {
        (rawLeftWidthDp ?: 0f) to (rawRightWidthDp ?: 0f)
    }

    val footerStyle = screenTheme.footer
    // When true, reserve a fixed footer height (using forceHeightDp if set else maxHeightDp)
    //val footerForceMaxHeight = footerStyle?.forceMaxHeight == true

    // Enforce this so that we have an anchor for height at the bottom of the screen.
    val footerForceMaxHeight = true

    val reservedFooterDp: Dp? =
        if (footerForceMaxHeight) {
            val forced = (footerStyle?.forceHeightDp ?: 0).takeIf { it > 0 }
            val legacy = (footerStyle?.maxHeightDp ?: 0).takeIf { it > 0 }
            (forced ?: legacy)?.dp
        } else null

    // If forceMaxHeight=true but no positive height is configured, behave as not forced (no reservation).
    val effectiveReservedFooterDp: Dp? = reservedFooterDp

    val footerMaxDp: Dp? = if (!footerForceMaxHeight || effectiveReservedFooterDp == null) {
        (footerStyle?.maxHeightDp ?: 0).takeIf { it > 0 }?.dp
    } else null


    // Use a Box so we can pin the footer to the bottom of the available screen.
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(containerBg)
    ) {
        // Draw wallpaper image behind everything, if configured.
        if (wallpaper.isNotEmpty()) {
            AsyncImage(
                model = asset(wallpaper),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )

            // Reuse global dim overlay so wallpapers don't wash out text.
            val dim = theme.style.background.dimOverlay.toFloat().coerceIn(0f, 0.85f)
            if (dim > 0f) {
                Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = dim)))
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .let { m -> if (effectiveReservedFooterDp != null) m.padding(bottom = effectiveReservedFooterDp) else m }
                .fillMaxHeight()
        ) {
            val headerStyle = screenTheme?.header
            val headerMaxH = (headerStyle?.maxHeightDp ?: 0).takeIf { it > 0 }?.dp

            // Header
            BoxWithConstraints(
                Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .let { m ->
                        when {
                            headerMaxH != null -> m.heightIn(max = headerMaxH)
                            else -> m
                        }
                    }
            ) {
               //  header(Modifier.fillMaxWidth().wrapContentHeight(), this@BoxWithConstraints.maxWidth, headerMaxH)
                header(Modifier.fillMaxWidth().wrapContentHeight(), this@BoxWithConstraints.maxWidth, this@BoxWithConstraints.maxHeight )
            }

            // Left Pane
            Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                if (finalLeftWidthDp > 0f && leftPaneStyle != null) {
                    ScreenSidePane(
                        theme = theme,
                        style = leftPaneStyle,
                        overrideWidth = finalLeftWidthDp.dp,
                        content = leftPaneContent,
                    )
                }
                // Body
                Column(Modifier.weight(1f).fillMaxSize()) {
                    BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
                        body(Modifier.fillMaxSize(), this.maxWidth, this.maxHeight)
                    }
                }

                // Right Pane
                if (finalRightWidthDp > 0f && rightPaneStyle != null) {
                    ScreenSidePane(
                        theme = theme,
                        style = rightPaneStyle,
                        overrideWidth = finalRightWidthDp.dp,
                        content = rightPaneContent,
                    )
                }
            }
        }

        // Footer pinned to the bottom of the screen area.
        BoxWithConstraints(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .let { m ->
                    when {
                        effectiveReservedFooterDp != null -> m.height(effectiveReservedFooterDp)
                        footerMaxDp != null -> m.heightIn(max = footerMaxDp)
                        else -> m.wrapContentHeight()
                    }
                }
        ) {
            val h = effectiveReservedFooterDp ?: footerMaxDp
            footer(Modifier.fillMaxSize(), this@BoxWithConstraints.maxWidth, h)
        }
    }
}

@Composable
private fun ScreenSidePane(
    theme: IdleScreenLayout,
    style: ScreenSidePane,
    overrideWidth: Dp,
    content: ScreenSectionContent,
) {
    val width = overrideWidth
    val defaultBg = "transparent"
    val bg: Color = style.background
        ?.let { raw -> theme.resolveThemeColor(raw) ?: raw.toColor() }
        ?: defaultBg.let { raw -> theme.resolveThemeColor(raw) ?: raw.toColor() }

    val borderColor: Color? = style.borderColor?.let { raw -> theme.resolveThemeColor(raw) ?: raw.toColor() }
    val borderWidth = style.borderWidthDp.dp
    val shape = RoundedCornerShape(style.cornerRadiusDp.dp)

    BoxWithConstraints(
        modifier = Modifier
            .width(width)
            .fillMaxHeight()
            .clip(shape)
            .background(bg)
            .let { base ->
                if (borderColor != null && borderWidth > 0.dp) base.border(borderWidth, borderColor, shape) else base
            }
            .padding(style.paddingDp.dp)
    ) {
        content(Modifier.fillMaxSize(), this.maxWidth, this.maxHeight)
    }
}

abstract class ScreenBase {
    val headerList: MutableList<ScreenDrawCallback> = mutableListOf()
    val bodyList: MutableList<ScreenDrawCallback> = mutableListOf()
    val leftPaneList: MutableList<ScreenDrawCallback> = mutableListOf()
    val rightPaneList: MutableList<ScreenDrawCallback> = mutableListOf()
    val footerList: MutableList<ScreenDrawCallback> = mutableListOf()

    var ourScreenStyle: ScreenStyle = ScreenStyle()
    var onCancelCb: () -> Unit = {}
    var debugBox = false
    fun setDebugBoxEnabled(value: Boolean) { debugBox = value }

    fun addToRenderList(slot: ScreenSection, renderer: ScreenDrawCallback) {
        when(slot) {
            ScreenSection.HEADER -> headerList.add(renderer)
            ScreenSection.FOOTER -> footerList.add(renderer)
            ScreenSection.LEFT_PANE -> leftPaneList.add(renderer)
            ScreenSection.RIGHT_PANE -> rightPaneList.add(renderer)
            ScreenSection.BODY -> bodyList.add(renderer)
            //   PayScreenSection.BODY_TOP -> bodyTopList.add(renderer)
            else -> {}
        }
    }
    fun parseToSection(value: String?, default: ScreenSection = ScreenSection.BODY): ScreenSection {
        if (value.isNullOrBlank()) return default
        return runCatching { ScreenSection.valueOf(value) }.getOrElse { default }
    }
    fun addSection(sectionName: ScreenSection, renderer: ScreenDrawCallback, defaultSection: ScreenSection = ScreenSection.BODY) {
        addToRenderList(parseToSection(sectionName.name, defaultSection), renderer)
    }
    @Composable
    fun isActualLandscape() : Boolean {
        return LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    }
    fun getScreenTheme(): ScreenStyle= ourScreenStyle

    @Composable
    fun DebugSection(
        name: String,
        modifier: Modifier,
        color: Color,
        availableWidth: Dp?,
        availableHeight: Dp?,
        content: @Composable (Modifier, Dp?, Dp?) -> Unit
    ) {
        //  val showDebugBorder = false
        if (!debugBox) {
            content(Modifier.fillMaxWidth(), availableWidth, availableHeight)
            return
        }

        Box(
            modifier = modifier
                .padding(2.dp)
                .border(2.dp, color, RoundedCornerShape(8.dp))
                .padding(2.dp)
        ) {
            Column(Modifier.fillMaxWidth()) {
                Text(
                    text = "$name  (${availableWidth ?: 0.dp} x ${availableHeight ?: 0.dp})",
                    style = MaterialTheme.typography.labelMedium,
                    color = color
                )
                Spacer(Modifier.height(1.dp))
                content(Modifier.fillMaxWidth(), availableWidth, availableHeight)
            }
        }
    }

    @Composable
    fun DrawSection(slot: ScreenSection, modifier: Modifier, w: Dp?, h: Dp?) {
        val colorMap = mapOf(
            ScreenSection.HEADER to Color.Green,
            //   PayScreenSection.BODY_TOP to Color.Cyan,
            ScreenSection.BODY to Color.Red,
            ScreenSection.FOOTER to Color.Yellow,
            ScreenSection.LEFT_PANE to Color.Magenta,
            ScreenSection.RIGHT_PANE to Color.Blue
        )
        val cbList: List<ScreenDrawCallback> = when (slot) {
            ScreenSection.HEADER -> headerList
            // PayScreenSection.BODY_TOP -> bodyTopList
            ScreenSection.BODY -> bodyList
            ScreenSection.FOOTER -> footerList
            ScreenSection.LEFT_PANE -> leftPaneList
            ScreenSection.RIGHT_PANE -> rightPaneList
            else -> emptyList()
        }

        DebugSection(
            name = slot.name,
            modifier = modifier,
            color = colorMap[slot] ?: Color.Gray,
            availableWidth = w,
            availableHeight = h
        ) { inner, _, _ ->
            // Measure callbacks sequentially, passing each one "remaining height".
            // This solves the problem where all callbacks receive the same h even when stacked.
            SubcomposeLayout(modifier = inner.fillMaxWidth()) { constraints ->
                var yUsedPx = 0

                // For each callback, measure all roots and keep their placeables.
                data class CallbackMeasured(
                    val width: Int,
                    val height: Int,
                    val placeables: List<androidx.compose.ui.layout.Placeable>
                )

                val measured = cbList.mapIndexedNotNull { idx, cb ->
                    val remainingMaxHeightPx = (constraints.maxHeight - yUsedPx).coerceAtLeast(0)

                    val remainingHDp: Dp? = if (h != null) {
                        with(this@SubcomposeLayout) { remainingMaxHeightPx.toDp() }
                    } else null

                    val measurables = subcompose("sec_${slot.name}_$idx") {
                        cb(slot, Modifier.fillMaxWidth(), w, remainingHDp)
                    }

                    if (measurables.isEmpty()) return@mapIndexedNotNull null

                    val ps = measurables.map { measurable ->
                        measurable.measure(constraints.copy(minHeight = 0, maxHeight = remainingMaxHeightPx))
                    }

                    val combinedHeight = ps.sumOf { it.height }
                    val combinedWidth = ps.maxOfOrNull { it.width } ?: 0

                    yUsedPx += combinedHeight

                    CallbackMeasured(combinedWidth, combinedHeight, ps)
                }

                val widthPx = measured.maxOfOrNull { it.width } ?: constraints.minWidth
                val heightPx = measured.sumOf { it.height }
                    .coerceIn(constraints.minHeight, constraints.maxHeight)

                layout(widthPx, heightPx) {
                    var y = 0
                    measured.forEach { block ->
                        block.placeables.forEach { p ->
                            // within this scope, placeRelative should exist; if not, Compose will resolve to place().
                            p.placeRelative(0, y)
                            y += p.height
                        }
                    }
                }
            }
        }
    }
    @Composable
    fun RenderScreenBody(screenStyle: ScreenStyle, modifier: Modifier = Modifier, onCancel: () -> Unit) {

        ourScreenStyle = screenStyle
        onCancelCb = onCancel

        ScreenBody(
            screenStyle = ourScreenStyle,
            modifier = modifier.fillMaxSize(),
            header = { m, w, h -> DrawSection(ScreenSection.HEADER, m, w, h) },
            body = { m, w, h -> DrawSection(ScreenSection.BODY, m, w, h) },
            footer = { m, w, h -> DrawSection(ScreenSection.FOOTER, m, w, h) },
            leftPaneContent = { m, w, h -> DrawSection(ScreenSection.LEFT_PANE, m, w, h) },
            rightPaneContent = { m, w, h -> DrawSection(ScreenSection.RIGHT_PANE, m, w, h) }
        )
    }
}
