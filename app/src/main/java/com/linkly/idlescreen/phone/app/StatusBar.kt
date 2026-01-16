package com.linkly.idlescreen.phone.app

import android.annotation.SuppressLint
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.linkly.idlescreen.phone.components.toColor
import com.linkly.idlescreen.phone.components.toCompose
import com.linkly.idlescreen.phone.idle.*
import com.linkly.idlescreen.phone.plugin.CardLogo
import kotlinx.coroutines.delay
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.BoxWithConstraints


@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StatusBar(
    theme: IdleScreenLayout,
    statusBar: StatusBarPayload,
    asset: (String?) -> String?,
    dispatch: (Action?) -> Unit,
    cardLogos: List<CardLogo>
) {
    val sb = theme.style.statusBar
    val qlBarStyle = theme.style.quickLaunchBar
    val badgeBarStyle = theme.style.badgeBar
    val bg = sb.background.toColor()
    val iconSize = sb.iconSizeDp.dp
    val padding = sb.paddingDp.dp
    val rowGap = sb.rowGapDp.dp

    // If per-edge radii are provided, use them; otherwise fall back to uniform cornerRadiusDp
    val topRadius = (sb.topCornerRadiusDp ?: sb.cornerRadiusDp).dp
    val bottomRadius = (sb.bottomCornerRadiusDp ?: sb.cornerRadiusDp).dp
    val shape = RoundedCornerShape(
        topStart = topRadius,
        topEnd = topRadius,
        bottomStart = bottomRadius,
        bottomEnd = bottomRadius
    )

    val borderColor = sb.borderColor?.toColor()
    val borderWidth = sb.borderWidthDp.dp

    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .let { base ->
                if (borderColor != null && borderWidth > 0.dp) {
                    base.border(borderWidth, borderColor, shape)
                } else base
            }
            .background(bg)
            .padding(padding)
    ) {
        val cardLogoCfg = statusBar.cardLogos

        @SuppressLint("UnusedBoxWithConstraintsScope")
        @Composable
        fun RenderStatusBarCardLogosIf(position: CardLogoPosition) {
            val cfg = cardLogoCfg ?: return
            if (cfg.position != position) return
            val logos = cfg.items
            if (logos.isEmpty()) return

            val hGap = (cfg.horizontalGapDp ?: 6).dp
            val vGap = (cfg.verticalGapDp ?: 4).dp

            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val contentWidthDp = maxWidth - padding * 2
                val count = logos.size

                val configuredSize = (cfg.iconSizeDp ?: sb.iconSizeDp).dp

                val baseIconSize: Dp = if (cfg.iconSizeDp == 0 && count > 0) {
                    val totalGap = if (count > 1) hGap * (count - 1) else 0.dp
                    val candidate = (contentWidthDp - totalGap) / count
                    candidate.coerceIn(12.dp, 64.dp)
                } else {
                    configuredSize
                }

                val totalLogosWidth = baseIconSize * count
                val totalGapWidth = if (count > 1) hGap * (count - 1) else 0.dp
                val totalNeeded = totalLogosWidth + totalGapWidth
                val overflow = totalNeeded > contentWidthDp

                Spacer(Modifier.height(vGap))

                if (overflow && cfg.scrollIfOverflow) {
                    // Continuous marquee: duplicate the logo row and scroll across one full set.
                    val scrollState = rememberScrollState()
                    var singleSetWidthPx by remember { mutableStateOf(0) }
                    var viewportWidthPx by remember { mutableStateOf(0) }

                    // Determine scroll duration from config or default (ms)
                    val baseSpeedMs = (cfg.scrollSpeedMs ?: 12000).coerceIn(2000, 60000)

                    LaunchedEffect(singleSetWidthPx, viewportWidthPx, baseSpeedMs) {
                        if (singleSetWidthPx == 0 || viewportWidthPx == 0) return@LaunchedEffect
                        // Only animate if a full set is wider than the viewport.
                        if (singleSetWidthPx <= viewportWidthPx) return@LaunchedEffect

                        val totalScrollDistance = singleSetWidthPx
                        while (true) {
                            scrollState.animateScrollTo(
                                value = totalScrollDistance,
                                animationSpec = tween(durationMillis = baseSpeedMs, easing = LinearEasing)
                            )
                            // Immediately jump back to the start for a seamless loop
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
                            // First copy: we measure this width to know the loop distance.
                            Row(
                                modifier = Modifier.onSizeChanged { singleSetWidthPx = it.width },
                                horizontalArrangement = Arrangement.Start,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                logos.forEachIndexed { index, logo ->
                                    if (index > 0) Spacer(Modifier.width(hGap))
                                    SimpleImage(asset(logo.icon), baseIconSize)
                                }
                            }
                            // Second copy: placed immediately after the first so the loop is continuous.
                            Row(
                                horizontalArrangement = Arrangement.Start,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                logos.forEachIndexed { index, logo ->
                                    if (index > 0) Spacer(Modifier.width(hGap))
                                    SimpleImage(asset(logo.icon), baseIconSize)
                                }
                            }
                        }
                    }
                } else {
                    // Default behaviour: FlowRow that may wrap to multiple lines
                    FlowRow(
                        modifier = Modifier.wrapContentHeight(),
                        horizontalArrangement = Arrangement.spacedBy(hGap),
                        verticalArrangement = Arrangement.spacedBy(vGap),
                        maxItemsInEachRow = Int.MAX_VALUE
                    ) {
                        logos.forEach { logo ->
                            SimpleImage(asset(logo.icon), baseIconSize)
                        }
                    }
                }
            }
        }
        // BEFORE_BANNER slot
        RenderStatusBarCardLogosIf(CardLogoPosition.BEFORE_BANNER)

        // Optional configurable top banner, if provided in the payload
        statusBar.topBanner?.let { banner ->
            val resolved = asset(banner.file)
            if (resolved != null) {
                val hasExplicitHeight = banner.heightDp > 0
                val cs = when (banner.contentScale.uppercase()) {
                    "CROP"        -> androidx.compose.ui.layout.ContentScale.Crop
                    "FILL_WIDTH"  -> androidx.compose.ui.layout.ContentScale.FillWidth
                    "FILL_HEIGHT" -> androidx.compose.ui.layout.ContentScale.FillHeight
                    "FILL_BOUNDS" -> androidx.compose.ui.layout.ContentScale.FillBounds
                    else           -> androidx.compose.ui.layout.ContentScale.Fit
                }

                val boxModifierBase = Modifier
                    .fillMaxWidth()
                    .let { m -> if (hasExplicitHeight) m.height(banner.heightDp.dp) else m }
                    .padding(bottom = 4.dp)
                    .let { base ->
                        if (banner.clickable && banner.action != null) {
                            base.clickable { dispatch(banner.action) }
                        } else base
                    }

                Box(
                    modifier = boxModifierBase,
                    contentAlignment = Alignment.Center
                ) {
                    val imageModifier = if (hasExplicitHeight) {
                        Modifier.fillMaxSize()
                    } else {
                        // No explicit height: fill width, let height be intrinsic
                        Modifier.fillMaxWidth()
                    }
                    coil.compose.AsyncImage(
                        model = resolved,
                        contentDescription = null,
                        modifier = imageModifier,
                        contentScale = cs
                    )
                }
            }

            Spacer(Modifier.height(sb.afterBannerPaddingDp.dp))

        }

        // AFTER_BANNER slot
        RenderStatusBarCardLogosIf(CardLogoPosition.AFTER_BANNER)

        statusBar.systemLine?.let { sys ->
            // --- First line: system icons only ---
            if (sys.systemIcons.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Start,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    sys.systemIcons.forEachIndexed { idx, icon ->
                        SimpleImage(asset(icon.icon), iconSize)
                        if (idx != sys.systemIcons.lastIndex) {
                            Spacer(Modifier.width(10.dp))
                        }
                    }
                }

                Spacer(Modifier.height(4.dp))
            }

            // --- Second line: time centered across the row, menu button overlaid on the right ---
            val menuStyle = sb.menuButton
            val menuIconSize = (menuStyle?.iconSizeDp ?: sb.iconSizeDp).dp
            val menuPadding = (menuStyle?.paddingDp ?: 6).dp
            val menuCornerRadius = (menuStyle?.cornerRadiusDp ?: 10).dp

            Box(
                modifier = Modifier.fillMaxWidth()
            ) {
                // Centered time text (ignores menu button width)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.Center),
                    contentAlignment = when (sb.timeDateLine.alignment) {
                        IdleAlignment.START -> Alignment.CenterStart
                        IdleAlignment.CENTER -> Alignment.Center
                        IdleAlignment.END -> Alignment.CenterEnd
                    }
                ) {
                    sys.time?.takeIf { it.show }?.let { timeCfg ->
                        val ts = theme.style.textStyles.timeText
                        var currentTime by remember { mutableStateOf("") }

                        LaunchedEffect(Unit) {
                            val fmtPattern = timeCfg.format ?: "HH:mm"
                            val formatter = java.text.SimpleDateFormat(fmtPattern, java.util.Locale.getDefault())
                            while (true) {
                                currentTime = formatter.format(java.util.Date())
                                delay(1000L)
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            timeCfg.icon?.let { iconPath ->
                                if (sb.timeDateLine.iconPosition == IconPosition.LEFT) {
                                    SimpleImage(asset(iconPath), iconSize)
                                    Spacer(Modifier.width(sb.timeDateLine.iconSpacingDp.dp))
                                }
                            }

                            // Split out AM/PM suffix (for formats like "HH:mm a") and render it smaller.
                            val (timeMain, timeSuffix) = remember(currentTime) {
                                val trimmed = currentTime.trim()
                                // Heuristic: if there is a last space and a short trailing token, treat it as suffix (AM/PM)
                                val lastSpace = trimmed.lastIndexOf(' ')
                                if (lastSpace > 0 && lastSpace < trimmed.lastIndex) {
                                    val head = trimmed.substring(0, lastSpace)
                                    val tail = trimmed.substring(lastSpace + 1)
                                    if (tail.length in 1..3) head to tail else trimmed to ""
                                } else trimmed to ""
                            }

                            Text(
                                timeMain,
                                fontSize = ts.fontSizeSp.sp,
                                fontWeight = ts.fontWeight.toCompose(),
                                color = ts.color.toColor().copy(alpha = ts.alpha.toFloat())
                            )
                            if (timeSuffix.isNotEmpty()) {
                                Spacer(Modifier.width(2.dp))
                                Text(
                                    timeSuffix,
                                    fontSize = (ts.fontSizeSp * 0.5f).sp,  // half the main time size
                                    fontWeight = ts.fontWeight.toCompose(),
                                    color = ts.color.toColor().copy(alpha = ts.alpha.toFloat())
                                )
                            }

                        }
                    }
                }

                // Menu button anchored to the right edge, not affecting time centering
                sys.menuButton?.let {
                    Box(
                        Modifier
                            .align(Alignment.CenterEnd)
                            .clip(RoundedCornerShape(menuCornerRadius))
                            .clickable { dispatch(it.action) }
                            .padding(menuPadding)
                    ) {
                        SimpleImage(asset(it.icon), menuIconSize)
                    }
                }
            }

            // --- Third line: optional smaller date under the time ---
            sys.date?.takeIf { it.show }?.let { dateCfg ->
                val ts = theme.style.textStyles.dateText

                val formatter = remember {
                    java.text.SimpleDateFormat(
                        dateCfg.format ?: "yyyy-MM-dd",
                        java.util.Locale.getDefault()
                    )
                }
                val currentDate = remember { formatter.format(java.util.Date()) }

                Spacer(Modifier.height(2.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = when (sb.timeDateLine.alignment) {
                        IdleAlignment.START -> Arrangement.Start
                        IdleAlignment.CENTER -> Arrangement.Center
                        IdleAlignment.END -> Arrangement.End
                    }
                ) {
                    Text(
                        currentDate,
                        fontSize = ts.fontSizeSp.sp,
                        fontWeight = ts.fontWeight.toCompose(),
                        color = ts.color.toColor().copy(alpha = ts.alpha.toFloat())
                    )
                }
            }
        }

        // AFTER_DATE slot
        RenderStatusBarCardLogosIf(CardLogoPosition.AFTER_DATE)

        Spacer(Modifier.height(rowGap))

        // --- Badges (from appLine) ---
        if (statusBar.showBadges) {
            statusBar.appLine?.let { app ->
                if (badgeBarStyle != null && (badgeBarStyle.borderWidthDp > 0 || !badgeBarStyle.borderColor.isNullOrBlank())) {
                    val badgeBorderColor = badgeBarStyle.borderColor?.toColor()
                    val badgeBorderWidth = badgeBarStyle.borderWidthDp.dp
                    val badgeShape = RoundedCornerShape(badgeBarStyle.cornerRadiusDp.dp)
                    val badgeBackgroundColor = badgeBarStyle.background?.toColor()

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .let { base ->
                                if (badgeBorderColor != null && badgeBorderWidth > 0.dp) {
                                    base.border(badgeBorderWidth, badgeBorderColor, badgeShape)
                                } else base
                            }
                            .let { base ->
                                if (badgeBackgroundColor != null) {
                                    base.background(badgeBackgroundColor, badgeShape)
                                } else base
                            }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        FlowingBadgeColumn(app.badges, iconSize, asset, dispatch)
                    }
                } else {
                    FlowingBadgeColumn(app.badges, iconSize, asset, dispatch)
                }
            }
        }

        // AFTER_BADGES slot
        RenderStatusBarCardLogosIf(CardLogoPosition.AFTER_BADGES)

        // --- QuickLaunch row now comes from statusBar.quickLaunch ---
        if (statusBar.showQuickLaunch && statusBar.quickLaunch.isNotEmpty()) {
            Spacer(Modifier.height(4.dp))

            if (qlBarStyle != null && (qlBarStyle.borderWidthDp > 0 || !qlBarStyle.borderColor.isNullOrBlank() || !qlBarStyle.background.isNullOrBlank())) {
                val qlBorderColor = qlBarStyle.borderColor?.toColor()
                val qlBorderWidth = qlBarStyle.borderWidthDp.dp
                val qlShape = RoundedCornerShape(qlBarStyle.cornerRadiusDp.dp)
                val qlBackgroundColor = qlBarStyle.background?.toColor()

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .let { base ->
                            if (qlBorderColor != null && qlBorderWidth > 0.dp) {
                                base.border(qlBorderWidth, qlBorderColor, qlShape)
                            } else base
                        }
                        .let { base ->
                            if (qlBackgroundColor != null) {
                                base.background(qlBackgroundColor, qlShape)
                            } else base
                        }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    QuickLaunchRow(statusBar, iconSize, asset, dispatch, theme)
                }
            } else {
                QuickLaunchRow(statusBar, iconSize, asset, dispatch, theme)
            }
        }

        // After rendering quickLaunch/badges, show global card logos row if any
        if (cardLogos.isNotEmpty()) {
            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                cardLogos.forEachIndexed { index, logo ->
                    if (index > 0) Spacer(Modifier.width(6.dp))
                    SimpleImage(asset(logo.icon), iconSize)
                }
            }
        }
    }
}

@Composable
private fun QuickLaunchRow(
    statusBar: StatusBarPayload,
    iconSize: Dp,
    asset: (String?) -> String?,
    dispatch: (Action?) -> Unit,
    theme: IdleScreenLayout
) {
    val qlBarStyle = theme.style.quickLaunchBar
    val buttonStyle = qlBarStyle?.button
    val buttonCornerRadius = (buttonStyle?.cornerRadiusDp ?: 16).dp
    val buttonPaddingH = (buttonStyle?.paddingHorizontalDp ?: 12).dp
    val buttonPaddingV = (buttonStyle?.paddingVerticalDp ?: 6).dp
    val buttonBackgroundColor = buttonStyle?.background?.toColor()
    val buttonBorderColor = buttonStyle?.borderColor?.toColor()
    val buttonBorderWidth = (buttonStyle?.borderWidthDp ?: 0).dp
    val buttonElevated = buttonStyle?.elevated ?: false
    val buttonElevation = (buttonStyle?.elevationDp ?: 4).dp

    val shape = RoundedCornerShape(buttonCornerRadius)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {
        statusBar.quickLaunch.forEachIndexed { index, ql ->
            if (index > 0) Spacer(Modifier.width(12.dp))
            Box(
                modifier = Modifier
                    .let { base ->
                        if (buttonElevated && buttonElevation > 0.dp) {
                            base.shadow(buttonElevation, shape, clip = false)
                        } else base
                    }
                    .clip(shape)
                    .let { base ->
                        if (buttonBorderColor != null && buttonBorderWidth > 0.dp) {
                            base.border(buttonBorderWidth, buttonBorderColor, shape)
                        } else base
                    }
                    .clickable { dispatch(ql.action) }
                    .let { base ->
                        if (buttonBackgroundColor != null) {
                            base.background(buttonBackgroundColor, shape)
                        } else {
                            base.background(Color.White.copy(alpha = 0.1f), shape)
                        }
                    }
                    .padding(horizontal = buttonPaddingH, vertical = buttonPaddingV)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val iconPath = asset(ql.icon)
                    if (iconPath != null) {
                        SimpleImage(iconPath, iconSize)
                        Spacer(Modifier.width(8.dp))
                    }
                    Text(
                        ql.label,
                        fontSize = 14.sp,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
fun FlowingBadgeColumn(
    badges: List<AppLineBadge>,
    iconSize: Dp,
    asset: (String?) -> String?,
    dispatch: (Action?) -> Unit
) {
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val maxWidthDp = maxWidth
        // Choose a target width per badge, including its own internal padding.
        // This roughly matches three badges on a typical 360dp width screen,
        // but will automatically increase/decrease with screen width.
        val targetBadgeWidth = 110.dp
        val minBadgeWidth = 80.dp
        // Use a small horizontal spacing between badges
        val gap = 4.dp

        // Compute how many badges we can fit per row.
        // We approximate by dividing available width by (badgeWidth + gap).
        val rawPerRow = maxWidthDp / (targetBadgeWidth + gap)
        val maxPerRow = rawPerRow.toInt().coerceAtLeast(1)

        Column(modifier = Modifier.fillMaxWidth()) {
            badges.chunked(maxPerRow).forEachIndexed { rowIndex, rowBadges ->
                if (rowIndex > 0) Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    rowBadges.forEach { badge ->
                        val clickableModifier = if (badge.onClick != null) {
                            Modifier
                                .widthIn(min = minBadgeWidth)
                                .weight(1f)
                                .wrapContentHeight()
                                .clickable { dispatch(badge.onClick) }
                        } else {
                            Modifier
                                .widthIn(min = minBadgeWidth)
                                .weight(1f)
                                .wrapContentHeight()
                        }
                        Box(
                            modifier = clickableModifier
                        ) {
                            IconWithText(asset(badge.icon), badge.text, iconSize)
                        }
                    }
                    val missing = (maxPerRow - rowBadges.size).coerceAtLeast(0)
                    repeat(missing) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}
