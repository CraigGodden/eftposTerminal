package com.linkly.idlescreen.phone.app

import android.content.res.Configuration
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.linkly.idlescreen.phone.PayApp.TransRec
import com.linkly.idlescreen.phone.plugin.BaseModule.Companion.LocalTheme
import androidx.compose.ui.layout.SubcomposeLayout

enum class PayScreenSection {
    HEADER,
 //   BODY_TOP,
    BODY,
    FOOTER,
    LEFT_PANE,
    RIGHT_PANE,
    NONE
}

typealias PayScreenDrawCallback = @Composable (section: PayScreenSection, modifier: Modifier, w: Dp?, h: Dp?) -> Unit


class PayScreenBase(
    val theme: IdleScreenLayout,
    val transRec: TransRec,
    val useDefaultBanner: Boolean = false,
    val showCardLogoOnBanner: Boolean? = null,
    val showCancelButton: Boolean = true,
    val actionText: String? = null,
) {
    private val headerList: MutableList<PayScreenDrawCallback> = mutableListOf()
    private val bodyTopList: MutableList<PayScreenDrawCallback> = mutableListOf()
    private val bodyList: MutableList<PayScreenDrawCallback> = mutableListOf()
    private val leftPaneList: MutableList<PayScreenDrawCallback> = mutableListOf()
    private val rightPaneList: MutableList<PayScreenDrawCallback> = mutableListOf()
    private val footerList: MutableList<PayScreenDrawCallback> = mutableListOf()

    var onCancelCb: () -> Unit = {}

    init {
        if (useDefaultBanner){
            val payScreenLayout = theme.style.payScreen?.layout
            val bannerTarget = parseSlotOrDefault(payScreenLayout?.bannerSection, PayScreenSection.HEADER)
            addToRenderList(bannerTarget) { section, m, w, h ->
                DrawDefaultSalesBanner(
                    theme = theme,
                    transRec = transRec,
                    inner = m,
                    showCardLogo = showCardLogoOnBanner,
                    onCancel = onCancelCb,
                    actionText = actionText
                )
            }
        }
    }
    private fun addToRenderList(slot: PayScreenSection, renderer: PayScreenDrawCallback) {
        when(slot) {
            PayScreenSection.HEADER -> headerList.add(renderer)
            PayScreenSection.FOOTER -> footerList.add(renderer)
            PayScreenSection.LEFT_PANE -> leftPaneList.add(renderer)
            PayScreenSection.RIGHT_PANE -> rightPaneList.add(renderer)
            PayScreenSection.BODY -> bodyList.add(renderer)
         //   PayScreenSection.BODY_TOP -> bodyTopList.add(renderer)
            else -> {}
        }
    }
    private fun parseSlotOrDefault(value: String?, default: PayScreenSection): PayScreenSection {
        if (value.isNullOrBlank()) return default
        return runCatching { PayScreenSection.valueOf(value) }.getOrElse { default }
    }

    fun addSection(themeKey: String, renderer: PayScreenDrawCallback, defaultSection: PayScreenSection = PayScreenSection.BODY) {
        addToRenderList(parseSlotOrDefault(themeKey, defaultSection), renderer)
    }

    @Composable
    fun isActualLandscape() : Boolean {
        return LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    }

//    @Composable
//    fun isLandScapeFromTheme(): Boolean
//    {
//        val theme = LocalTheme.current
//        val payScreenTheme = theme.style.payScreen
//        val leftPaneStyle = payScreenTheme?.leftPane
//        val rightPaneStyle = payScreenTheme?.rightPane
//
//        val themeWantsSidePanes =
//            ((leftPaneStyle?.widthDp ?: 0) > 0) || ((rightPaneStyle?.widthDp ?: 0) > 0) ||
//                    ((leftPaneStyle?.widthPercent ?: 0f) > 0f) || ((rightPaneStyle?.widthPercent ?: 0f) > 0f)
//        return themeWantsSidePanes
//    }

    @Composable
    private fun DebugSection(
        name: String,
        modifier: Modifier,
        color: Color,
        availableWidth: Dp?,
        availableHeight: Dp?,
        content: @Composable (Modifier, Dp?, Dp?) -> Unit
    ) {
        val showDebugBorder = false
        if (!showDebugBorder) {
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
    private fun DrawSection(slot: PayScreenSection, modifier: Modifier, w: Dp?, h: Dp?) {
        val colorMap = mapOf(
            PayScreenSection.HEADER to Color.Green,
         //   PayScreenSection.BODY_TOP to Color.Cyan,
            PayScreenSection.BODY to Color.Red,
            PayScreenSection.FOOTER to Color.Yellow,
            PayScreenSection.LEFT_PANE to Color.Magenta,
            PayScreenSection.RIGHT_PANE to Color.Blue
        )
        val cbList: List<PayScreenDrawCallback> = when (slot) {
            PayScreenSection.HEADER -> headerList
           // PayScreenSection.BODY_TOP -> bodyTopList
            PayScreenSection.BODY -> bodyList
            PayScreenSection.FOOTER -> footerList
            PayScreenSection.LEFT_PANE -> leftPaneList
            PayScreenSection.RIGHT_PANE -> rightPaneList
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
    fun RenderPayScreenBody(modifier: Modifier = Modifier, onCancel: () -> Unit) {

        onCancelCb = onCancel

        PayScreenBody(
            modifier = modifier.fillMaxSize(),
            header = { m, w, h -> DrawSection(PayScreenSection.HEADER, m, w, h) },
//            banner = { m, w, h -> DrawSection(PayScreenSection.BODY_TOP, m, w, h) },
            body = { m, w, h -> DrawSection(PayScreenSection.BODY, m, w, h) },
            footer = { m, w, h -> DrawSection(PayScreenSection.FOOTER, m, w, h) },
            leftPaneContent = { m, w, h -> DrawSection(PayScreenSection.LEFT_PANE, m, w, h) },
            rightPaneContent = { m, w, h -> DrawSection(PayScreenSection.RIGHT_PANE, m, w, h) },

            showCancelButton = showCancelButton,
            onCancel = onCancel

        )
    }
}