package com.linkly.idlescreen.phone.app

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.linkly.idlescreen.phone.PayApp.TransRec
import com.linkly.idlescreen.phone.components.resolveThemeColor
import com.linkly.idlescreen.phone.components.toColor
import androidx.compose.foundation.layout.BoxScope
import com.linkly.idlescreen.phone.plugin.BaseModule.Companion.LocalTheme


// Helper: draw content, and optionally overlay a cancel button on top.
@Composable
private fun SectionWithOptionalCancelOverlay(
    modifier: Modifier,
    cancelButtonPosition: String?,
    showCancelButton: Boolean,
    onCancel: () -> Unit,
    content: @Composable BoxScope.() -> Unit,
) {
    val cancelAlignment = when (cancelButtonPosition?.trim()?.lowercase()) {
        "left" -> Alignment.TopStart
        "right" -> Alignment.TopEnd
        else -> null
    }
    Box(modifier) {
        content()
        if (showCancelButton && cancelAlignment != null) {
            DrawPayScreenCancelButton(cancelAlignment, onCancel)
        }
    }
}

@Composable
fun BoxScope.DrawPayScreenCancelButton(
    cancelAlignment: Alignment,
    onCancel: () -> Unit,
) {
    val theme = LocalTheme.current
    val cancelButtonStyle = theme.style.buttons?.payScreenCancelButton
    val iconSize = cancelButtonStyle?.iconSizeDp?.dp ?: 24.dp
    val iconModifier = theme.getButtonModifierFromStyle(styleName = cancelButtonStyle?.buttonStyleRef)

    Box(
        modifier = Modifier
            .padding(6.dp)
            .align(cancelAlignment)
            .clickable(onClick = onCancel),
        contentAlignment = Alignment.Center,
    ) {
        SimpleIconOrEmoji(
            iconValue = cancelButtonStyle?.icon ?: "×",
            size = iconSize,
            modifier = iconModifier,
        )
    }
}

@Composable
fun DrawDefaultSalesBanner(
    theme: IdleScreenLayout,
    transRec: TransRec,
    inner: Modifier = Modifier,
    showCardLogo: Boolean? = null,
    onCancel: () -> Unit = {},
    actionText: String? = null
) {
    PayAppSaleBanner(
        transRec = transRec,
        modifier = inner,
        amountPrefix = "",
        amountTextStyleRef = theme.style.payScreen?.saleBanner?.amountTextStyleRef ?: "header",
        showCardLogo = showCardLogo ?: theme.style.payScreen?.saleBanner?.cardLogo?.show ?: true,
        txnTypeTextStyleRef = theme.style.payScreen?.saleBanner?.txnTypeTextStyleRef ?: "header1",
        onCancel = onCancel,
        actionText = actionText
    )
}

typealias PaySectionContent = @Composable (modifier: Modifier, availableWidth: Dp?, availableHeight: Dp?) -> Unit

@Composable
fun PayScreenBody(
   // theme: IdleScreenLayout,
    header: PaySectionContent = { _, _, _ -> },
    banner: PaySectionContent = { _, _, _ -> },
    body: PaySectionContent,
    footer: PaySectionContent = { _, _, _ -> },
    leftPaneContent: PaySectionContent = { _, _, _ -> },
    rightPaneContent: PaySectionContent = { _, _, _ -> },
    modifier: Modifier = Modifier,
    gap: Dp = LocalTheme.current.style.payScreen?.layout?.gapDp?.dp ?: 8.dp,
    showCancelButton: Boolean = true,
    onCancel: () -> Unit
) {
    val theme = LocalTheme.current
    val config = LocalConfiguration.current
    val payScreenTheme = theme.style.payScreen

    // Common container styling for all Pay screens (screen-level)
    val screenStyle = payScreenTheme?.style
    val containerBg: Color? = screenStyle?.background
        ?.let { raw -> theme.resolveThemeColor(raw) ?: raw.toColor() }
    val containerBorderColor: Color? = screenStyle?.borderColor
        ?.let { raw -> theme.resolveThemeColor(raw) ?: raw.toColor() }
    val containerBorderWidth = (screenStyle?.borderWidthDp ?: 0).dp
    val containerCornerRadius = (screenStyle?.cornerRadiusDp ?: 0).dp
    val containerPadding = (screenStyle?.paddingDp ?: 0).dp

    val containerShape = RoundedCornerShape(containerCornerRadius)

    val leftPaneStyle = payScreenTheme?.leftPane
    val rightPaneStyle = payScreenTheme?.rightPane

    val screenWidthDp = config.screenWidthDp.toFloat().takeIf { it > 0f } ?: 1f

    // widthDp wins, else widthPercent; clamp combined percent widths to max 80%
    fun resolvePaneWidthDp(style: PayScreenSidePane?): Float? {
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

    val footerStyle = theme.style.payScreen?.footer
    // When true, reserve a fixed footer height (using forceHeightDp if set else maxHeightDp)
    //val footerForceMaxHeight = footerStyle?.forceMaxHeight == true

    // test... Enforce this so that we have an anchor for height at the bottom of the screen.
    val footerForceMaxHeight = true


    val reservedFooterDp: Dp? = if (footerForceMaxHeight) {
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
            .let { m -> if (containerBg != null) m.clip(containerShape).background(containerBg) else m }
            .let { m ->
                if (containerBorderColor != null && containerBorderWidth > 0.dp)
                    m.border(containerBorderWidth, containerBorderColor, containerShape)
                else m
            }
            .padding(containerPadding)
    ) {
        // Main content gets whatever height remains above the reserved footer.
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .let { m -> if (effectiveReservedFooterDp != null) m.padding(bottom = effectiveReservedFooterDp) else m }
                .fillMaxHeight()
        ) {
            val headerStyle = theme.style.payScreen?.header
            val headerMaxH = (headerStyle?.maxHeightDp ?: 0).takeIf { it > 0 }?.dp

            // Header
            BoxWithConstraints(
                Modifier
                    .fillMaxWidth()
                    // If there's no max height configured, don't let the header greedily
                    // consume vertical space. Let it size to content.
                    .wrapContentHeight()
                    .let { m ->
                        when {
                            headerMaxH != null -> m.heightIn(max = headerMaxH)
                            else -> m
                        }
                    }
            ) {
                // Header cancel is controlled ONLY by header.cancelButtonPosition
                val headerCancelPosition = theme.style.payScreen?.header?.cancelButtonPosition

                SectionWithOptionalCancelOverlay(
                    modifier = Modifier.fillMaxWidth().wrapContentHeight(),
                    cancelButtonPosition = headerCancelPosition,
                    showCancelButton = showCancelButton,
                    onCancel = onCancel,
                ) {
                    // Use wrapContentHeight so empty headers don't expand
                    header(Modifier.fillMaxWidth().wrapContentHeight(), this@BoxWithConstraints.maxWidth, headerMaxH)
                }
            }

            Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                if (finalLeftWidthDp > 0f && leftPaneStyle != null) {
                    PaySidePane(
                        theme = theme,
                        style = leftPaneStyle,
                        overrideWidth = finalLeftWidthDp.dp,
                        content = leftPaneContent,
                    )
                }

                Column(Modifier.weight(1f).fillMaxSize()) {
//                    BoxWithConstraints(Modifier.fillMaxWidth()) {
//                        banner(Modifier.fillMaxWidth(), this.maxWidth, null)
//                    }
                //    Spacer(Modifier.height(gap))

                    // Body
                    BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
                        body(Modifier.fillMaxSize(), this.maxWidth, this.maxHeight)
                    }
                }

                if (finalRightWidthDp > 0f && rightPaneStyle != null) {
                    PaySidePane(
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
                        else -> m.wrapContentHeight() // default: wrap content but stay bottom-aligned
                    }
                }
        ) {
            val h = effectiveReservedFooterDp ?: footerMaxDp

            // Footer cancel is controlled ONLY by footer.cancelButtonPosition
//            val footerCancelPosition = theme.style.payScreen?.footer?.cancelButtonPosition
//
//            SectionWithOptionalCancelOverlay(
//                modifier = Modifier.fillMaxSize(),
//                cancelButtonPosition = footerCancelPosition,
//                showCancelButton = showCancelButton,
//                onCancel = onCancel,
//            ) {
                footer(Modifier.fillMaxSize(), this@BoxWithConstraints.maxWidth, h)
           // }
        }
    }
}

@Composable
private fun PaySidePane(
    theme: IdleScreenLayout,
    style: PayScreenSidePane,
    overrideWidth: Dp,
    content: PaySectionContent,
) {
    val width = overrideWidth

    val defaultBg = "#33000000"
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
