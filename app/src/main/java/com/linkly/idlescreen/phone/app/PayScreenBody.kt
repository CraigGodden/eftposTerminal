package com.linkly.idlescreen.phone.app

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.linkly.idlescreen.phone.PayApp.TransRec
import com.linkly.idlescreen.phone.components.resolveThemeColor
import com.linkly.idlescreen.phone.components.toColor

@Composable
fun drawDefaultSalesBanner(theme: IdleScreenLayout,
                           transRec: TransRec,
                           inner: Modifier = Modifier,
                           showCardLogo: Boolean? = null
)
{
    PayAppSaleBanner(
        theme = theme,
        transRec = transRec,
        modifier = inner,
        amountPrefix = "",
        amountTextStyleRef = theme.style.payScreen?.saleBanner?.amountTextStyleRef ?: "header",
   //     showAmount = true,
        showCardLogo = showCardLogo ?: theme.style.payScreen?.saleBanner?.cardLogo?.show ?: true,
   //     showTxnType = true,
        txnTypeTextStyleRef = theme.style.payScreen?.saleBanner?.txnTypeTextStyleRef ?: "header1"
    )
}

@Composable
fun PayScreenBody(
    theme: IdleScreenLayout,
    leftPaneStyle: PayScreenSidePane? = null,
    rightPaneStyle: PayScreenSidePane? = null,
    header: @Composable (Modifier) -> Boolean = { false },
    banner: @Composable (Modifier) -> Boolean = { false },
    body: @Composable (Modifier) -> Boolean,
    footer: @Composable (Modifier) -> Boolean = { false },
    leftPaneContent: @Composable (Modifier) -> Boolean = { false },
    rightPaneContent: @Composable (Modifier) -> Boolean = { false },
    modifier: Modifier = Modifier,
    gap: Dp = theme.style.payScreen?.layout?.gapDp?.dp ?: 8.dp
) {
    val config = LocalConfiguration.current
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

    // If both are percent-based (i.e., no widthDp), clamp their sum to 80%.
    // We detect percent-based by checking widthDp is null/<=0 and widthPercent set.
    val leftIsPercent = (leftPaneStyle?.widthDp ?: 0) <= 0 && (leftPaneStyle?.widthPercent ?: 0f) > 0f
    val rightIsPercent = (rightPaneStyle?.widthDp ?: 0) <= 0 && (rightPaneStyle?.widthPercent ?: 0f) > 0f

    val maxPercentTotal = 0.80f

    val (finalLeftWidthDp, finalRightWidthDp) = if (leftIsPercent || rightIsPercent) {
        val leftP = (leftPaneStyle?.widthPercent ?: 0f).coerceIn(0f, 1f)
        val rightP = (rightPaneStyle?.widthPercent ?: 0f).coerceIn(0f, 1f)
        val sum = leftP + rightP

        if (sum > maxPercentTotal && sum > 0f) {
            val scale = maxPercentTotal / sum
            Log.w("PayScreenBody", "Clamping payScreen pane widths: left=$leftP right=$rightP sum=$sum -> scale=$scale")
            (leftP * scale * screenWidthDp) to (rightP * scale * screenWidthDp)
        } else {
            (rawLeftWidthDp ?: 0f) to (rawRightWidthDp ?: 0f)
        }
    } else {
        (rawLeftWidthDp ?: 0f) to (rawRightWidthDp ?: 0f)
    }

    Column(modifier.fillMaxSize()) {
        val drewHeader = header(Modifier.fillMaxWidth())
        if (drewHeader) Spacer(Modifier.height(gap))

        Row(Modifier.weight(1f).fillMaxWidth()) {
            if (finalLeftWidthDp > 0f && leftPaneStyle != null) {
                PaySidePane(
                    theme = theme,
                    style = leftPaneStyle,
                    overrideWidth = finalLeftWidthDp.dp,
                    content = leftPaneContent,
                )
            }

            Column(Modifier.weight(1f).fillMaxSize()) {
                val drewBanner = banner(Modifier.fillMaxWidth())
                if (drewBanner) Spacer(Modifier.height(gap))

                Box(Modifier.weight(1f).fillMaxWidth()) {
                    body(Modifier.fillMaxSize())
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

        footer(Modifier.fillMaxWidth())
        // No trailing gap after footer.
    }
}

@Composable
private fun PaySidePane(
    theme: IdleScreenLayout,
    style: PayScreenSidePane,
    overrideWidth: Dp,
    content: @Composable (Modifier) -> Boolean,
) {
    val width = overrideWidth

    val defaultBg = "#33000000"
    val bg: Color = style.background
        ?.let { raw -> theme.resolveThemeColor(raw) ?: raw.toColor() }
        ?: defaultBg.let { raw -> theme.resolveThemeColor(raw) ?: raw.toColor() }

    val borderColor: Color? = style.borderColor?.let { raw -> theme.resolveThemeColor(raw) ?: raw.toColor() }
    val borderWidth = style.borderWidthDp.dp
    val shape = RoundedCornerShape(style.cornerRadiusDp.dp)

    Box(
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
        content(Modifier.fillMaxSize())
    }
}
