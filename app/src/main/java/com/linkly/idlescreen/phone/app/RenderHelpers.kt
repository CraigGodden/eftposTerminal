package com.linkly.idlescreen.phone.app

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.shape.RoundedCornerShape
import com.linkly.idlescreen.phone.idle.RenderNode
import com.linkly.idlescreen.phone.idle.RenderType
import com.linkly.idlescreen.phone.idle.IconText
import com.linkly.idlescreen.phone.idle.AppLineBadge

/**
 * Shared small rendering helpers used across IdleRenderer, StatusBar, WidgetGrid, Toasts, etc.
 */
@Composable
fun SimpleImage(
    path: String?,
    size: Dp,
    contentScale: ContentScale = ContentScale.Fit,
    clipShape: androidx.compose.ui.graphics.Shape? = null
) {
    if (path == null) return
    val base = Modifier.size(size)
    val modifier = if (clipShape != null) base.clip(clipShape) else base
    AsyncImage(
        model = path,
        contentDescription = null,
        modifier = modifier,
        contentScale = contentScale
    )
}

@Composable
fun IconWithText(iconPath: String?, text: String?, iconSize: Dp) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (iconPath != null) {
            SimpleImage(iconPath, iconSize)
            if (!text.isNullOrBlank()) {
                Spacer(Modifier.width(4.dp))
            }
        }
        if (!text.isNullOrBlank()) {
            Text(
                text,
                color = Color.White,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
fun BadgeDot(text: String) {
    Box(
        modifier = Modifier
            .size(16.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color.Red),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text,
            color = Color.White,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun RenderNodeView(
    node: RenderNode,
    asset: (String?) -> String?,
    // ...existing parameters...
) {
    when (node.type) {
        RenderType.CARD -> {
            // CARD nodes are rendered elsewhere (e.g., in IdleRenderer/WidgetGrid) or can be handled here if needed.
            // For now, do nothing to avoid duplicate card rendering.
        }
        RenderType.TEXT -> {
            // Simple text rendering is handled in other composables; no-op here.
        }
        RenderType.KV -> {
            // Key/value rows rendered elsewhere.
        }
        RenderType.ROW -> {
            // Generic ROW container handled by higher-level layout.
        }
        RenderType.FLOWROW -> {
            // Generic FLOWROW container handled by higher-level layout.
        }
        RenderType.IMAGE -> {
            // IMAGE nodes are usually rendered via SimpleImage at call sites.
        }
        RenderType.PROGRESS_BAR -> {
            // Progress bar rendering lives in the main renderer.
        }
        RenderType.METRIC_ROW -> {
            // Metric row rendering lives in the main renderer.
        }
        RenderType.SECTION_HEADER -> {
            // Section headers handled where cards/sections are built.
        }
        RenderType.ICON_ROW -> {
            IconRowRenderer(node, asset)
        }
        RenderType.BADGE_LIST -> {
            val badges: List<AppLineBadge> = node.badges.orEmpty()
            if (badges.isNotEmpty()) {
                // Reuse the same flowing layout used for status-bar badges.
                FlowingBadgeColumn(
                    badges = badges,
                    iconSize = 24.dp,
                    asset = asset,
                    dispatch = { /* badge clicks in this widget can be wired later if needed */ }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun IconRowRenderer(
    node: RenderNode,
    asset: (String?) -> String?
) {
    val items: List<IconText> = node.iconRowItems.orEmpty()
    if (items.isEmpty()) return

    val hGap = (node.iconRowHorizontalGapDp ?: 6).dp
    val vGap = (node.iconRowVerticalGapDp ?: 4).dp
    val scrollIfOverflow = node.iconRowScrollIfOverflow ?: false
    val baseSpeedMs = (node.iconRowScrollSpeedMs ?: 12000).coerceIn(2000, 60000)

    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val maxWidth = maxWidth
        val count = items.size

        val requestedSize = node.iconRowIconSizeDp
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
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Start,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // First copy: measured for width
                    Row(
                        modifier = Modifier.onSizeChanged { singleSetWidthPx = it.width },
                        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Start,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        items.forEachIndexed { index, iconText ->
                            if (index > 0) Spacer(Modifier.width(hGap))
                            SimpleImage(asset(iconText.icon), baseIconSize)
                        }
                    }
                    // Second copy
                    Row(
                        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Start,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        items.forEachIndexed { index, iconText ->
                            if (index > 0) Spacer(Modifier.width(hGap))
                            SimpleImage(asset(iconText.icon), baseIconSize)
                        }
                    }
                }
            }
        } else {
            // Simple non-scrolling row of icons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEachIndexed { index, iconText ->
                    if (index > 0) Spacer(Modifier.width(hGap))
                    SimpleImage(asset(iconText.icon), baseIconSize)
                }
            }
        }
    }
}
