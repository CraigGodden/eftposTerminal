package com.linkly.idlescreen.phone.app

import android.annotation.SuppressLint
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.wrapContentHeight
import com.linkly.idlescreen.phone.components.resolveThemeColor
import com.linkly.idlescreen.phone.components.toColor

/**
 * Standalone composables for rendering card logos inside the status bar, in specific
 * slots relative to the banner/date/badges.
 */

@SuppressLint("UnusedBoxWithConstraintsScope")
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CardLogoSection(
    theme: IdleScreenLayout,
    statusBar: StatusBarPayload,
    asset: (String?) -> String?,
    position: CardLogoPosition,
    padding: Dp,
) {
    val cardLogoCfg = statusBar.cardLogos ?: return
    val logos = cardLogoCfg.items
    if (logos.isEmpty()) return

    val cardLogoBarStyle = theme.style.cardLogoBar

    // Determine effective position from theme; default to NONE if not set
    val themePosStr: String = cardLogoBarStyle?.position ?: "NONE"
    val effectivePosition = CardLogoPosition.valueOf(themePosStr)
    if (effectivePosition != position) {
        return
    }

    // Horizontal gap is theme-driven; default to 6dp
    val hGap = (cardLogoBarStyle?.horizontalGapDp ?: 6).dp
    // Vertical gap is fixed for now; can be themed later if needed
    val vGap = 4.dp

    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val contentWidthDp = maxWidth - padding * 2
        val count = logos.size

        // Determine icon size for card logos, driven by theme:
        // 1) Use theme.style.cardLogoBar.iconSizeDp; 0 means "auto-fit"
        // 2) Else fall back to 24dp
        val rawThemeSize = cardLogoBarStyle?.iconSizeDp ?: 0
        val hasFixedSize = rawThemeSize > 0
        val baseSizeDp = if (hasFixedSize) rawThemeSize.dp else 24.dp

        val logoIconSize: Dp = if (!hasFixedSize && count > 0) {
            // Auto-fit: compute a size so all logos fit on one line within the available width.
            val totalGap = if (count > 1) hGap * (count - 1) else 0.dp
            val candidate = (contentWidthDp - totalGap) / count
            // Clamp within a reasonable range around the base size so tiny/huge logos are avoided.
            candidate.coerceIn(baseSizeDp * 0.5f, baseSizeDp * 2f)
        } else {
            // Fixed size from theme
            baseSizeDp
        }

        val totalLogosWidth = logoIconSize * count
        val totalGapWidth = if (count > 1) hGap * (count - 1) else 0.dp
        val totalNeeded = totalLogosWidth + totalGapWidth
        val overflow = totalNeeded > contentWidthDp

        Spacer(Modifier.height(vGap))

        // Scrolling rule:
        // - If theme.iconSizeDp == 0 (auto-fit), we never scroll: we already sized to fit.
        // - If theme.iconSizeDp > 0 (fixed size), we scroll only when content overflows.
        val themeScrollMs = cardLogoBarStyle?.scrollSpeedMs ?: 30000
        val shouldScroll = hasFixedSize && overflow && count > 0

        if (shouldScroll) {
            // Continuous marquee: duplicate the logo row and scroll across one full set.
            val scrollState = rememberScrollState()
            var singleSetWidthPx by remember { mutableStateOf(0) }
            var viewportWidthPx by remember { mutableStateOf(0) }

            val baseSpeedMs = themeScrollMs.coerceIn(2000, 120000)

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
                    Row(
                        modifier = Modifier.onSizeChanged { singleSetWidthPx = it.width },
                        horizontalArrangement = Arrangement.Start,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        logos.forEachIndexed { index, logo ->
                            if (index > 0) Spacer(Modifier.width(hGap))
                            SimpleSquareImage(asset(logo.icon), logoIconSize)
                        }
                    }
                    Row(
                        horizontalArrangement = Arrangement.Start,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        logos.forEachIndexed { index, logo ->
                            if (index > 0) Spacer(Modifier.width(hGap))
                            SimpleSquareImage(asset(logo.icon), logoIconSize)
                        }
                    }
                }
            }
        } else {
            // Default behaviour when logos fit (or auto-fit) without scrolling: center them across the bar.
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FlowRow(
                    modifier = Modifier.wrapContentHeight(),
                    horizontalArrangement = Arrangement.spacedBy(hGap),
                    verticalArrangement = Arrangement.spacedBy(vGap),
                    maxItemsInEachRow = Int.MAX_VALUE
                ) {
                    logos.forEach { logo ->
                        SimpleSquareImage(asset(logo.icon), logoIconSize)
                    }
                }
            }
        }
    }

    // Resolve optional background color for the card-logo bar if configured in theme.
    val barBackgroundColor = cardLogoBarStyle?.background
        ?.let { raw -> theme.resolveThemeColor(raw) ?: raw.toColor() }
}
