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
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.linkly.idlescreen.phone.components.toColor
import com.linkly.idlescreen.phone.components.toCompose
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
    val timeDateLineStyle = theme.style.timeDateLine
    val systemLineStyle = theme.style.systemLine
    val menuButtonStyle = theme.style.menuButton
    val qlBarStyle = theme.style.quickLaunchBar
    val badgeBarStyle = theme.style.badgeBar
    val cardLogoBarStyle = theme.style.cardLogoBar
    val bg = sb.background.toColor()

    // Base icon size for generic system icons and bottom card logos.
    // With statusBar.iconSizeDp removed, fall back to cardLogoBar.iconSizeDp or a sensible default.
    val baseIconSize = (cardLogoBarStyle?.iconSizeDp ?: 24).dp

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

                // Determine default icon size for card logos:
                // 1) Use payload cfg.iconSizeDp if > 0
                // 2) Else use theme.style.cardLogoBar.iconSizeDp if set
                // 3) Else fall back to a sensible default (24dp)
                val themeLogoSize = (cardLogoBarStyle?.iconSizeDp ?: 0)
                    .takeIf { it > 0 } ?: (cardLogoBarStyle?.iconSizeDp ?: 24)
                val configuredSize = ((cfg.iconSizeDp ?: 0).takeIf { it > 0 } ?: themeLogoSize).dp

                val logoIconSize: Dp = if ((cfg.iconSizeDp ?: 0) == 0 && count > 0 && cfg.scrollIfOverflow) {
                    // For scrolling marquee with auto-width, we still size to fill evenly.
                    val totalGap = if (count > 1) hGap * (count - 1) else 0.dp
                    val candidate = (contentWidthDp - totalGap) / count
                    candidate.coerceIn(12.dp, 64.dp)
                } else {
                    configuredSize
                }

                val totalLogosWidth = logoIconSize * count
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
                                    SimpleSquareImage(asset(logo.icon), logoIconSize)
                                }
                            }
                            // Second copy: placed immediately after the first so the loop is continuous.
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
                    // Default behaviour when logos fit without scrolling: center them across the bar.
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
                        SimpleSquareImage(asset(icon.icon), baseIconSize)
                        if (idx != sys.systemIcons.lastIndex) {
                            Spacer(Modifier.width(10.dp))
                        }
                    }
                }

                Spacer(Modifier.height(4.dp))
            }

            // --- Second line: time centered across the row, menu button overlaid on the right ---
            val menuStyle = menuButtonStyle
            // Menu icon size comes from menuButton.iconSizeDp, with a fallback default
            val menuIconSize = (menuStyle?.iconSizeDp ?: 24).dp
            val menuPadding = (menuStyle?.paddingDp ?: 6).dp
            val menuCornerRadius = (menuStyle?.cornerRadiusDp ?: 10).dp

            // Alignment can come from systemLine style; falls back to timeDateLine style alignment
            val sysAlign = systemLineStyle?.alignment ?: timeDateLineStyle.alignment

            Box(
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.Center),
                    contentAlignment = when (sysAlign) {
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
                            val (timeMain, timeSuffix) = remember(currentTime) {
                                val trimmed = currentTime.trim()
                                val lastSpace = trimmed.lastIndexOf(' ')
                                if (lastSpace > 0 && lastSpace < trimmed.lastIndex) {
                                    val head = trimmed.substring(0, lastSpace)
                                    val tail = trimmed.substring(lastSpace + 1)
                                    if (tail.length in 1..3) head to tail else trimmed to ""
                                } else trimmed to ""
                            }

                            // Build a single AnnotatedString so the suffix shares the same baseline
                            val annotated = remember(timeMain, timeSuffix, ts.fontSizeSp, ts.color, ts.alpha, ts.fontWeight) {
                                AnnotatedString.Builder().apply {
                                    append(timeMain)
                                    if (timeSuffix.isNotEmpty()) {
                                        append(" ")
                                        pushStyle(
                                            SpanStyle(
                                                fontSize = (ts.fontSizeSp * 0.5f).sp,
                                                fontWeight = ts.fontWeight.toCompose(),
                                                color = ts.color.toColor().copy(alpha = ts.alpha.toFloat())
                                            )
                                        )
                                        append(timeSuffix)
                                        pop()
                                    }
                                }.toAnnotatedString()
                            }

                            Text(
                                annotated,
                                fontSize = ts.fontSizeSp.sp,
                                fontWeight = ts.fontWeight.toCompose(),
                                color = ts.color.toColor().copy(alpha = ts.alpha.toFloat())
                            )
                        }
                    }
                }

                // Menu button anchored to the right edge, not affecting time centering
                sys.menuButton?.let { payloadMenu ->
                    // Prefer the theme-defined icon if provided; otherwise, use the payload icon
                    val resolvedIconPath = menuStyle?.icon ?: payloadMenu.icon
                    Box(
                        Modifier
                            .align(Alignment.CenterEnd)
                            .clip(RoundedCornerShape(menuCornerRadius))
                            .clickable { dispatch(payloadMenu.action) }
                            .padding(menuPadding)
                    ) {
                        SimpleSquareImage(asset(resolvedIconPath), menuIconSize)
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
                    horizontalArrangement = when (sysAlign) {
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
                // Choose icon size: badgeBar.iconSizeDp if > 0 else fall back to baseIconSize
                val badgeIconSize = ((badgeBarStyle?.iconSizeDp ?: 0).takeIf { it > 0 } ?: (cardLogoBarStyle?.iconSizeDp ?: 24)).dp

                // Resolve badge text style from theme if specified, else null
                val badgeTextStyle = badgeBarStyle?.textStyleRef?.let { refName ->
                    val styles = theme.style.textStyles
                    when (refName) {
                        "timeText"       -> styles.timeText
                        "dateText"       -> styles.dateText
                        "statusValue"    -> styles.statusValue
                        "muted"          -> styles.muted
                        "errorText"      -> styles.errorText
                        "launchBarLabel" -> styles.launchBarLabel
                        else              -> null
                    }
                }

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
                        FlowingBadgeColumn(app.badges, badgeIconSize, asset, dispatch, badgeTextStyle)
                    }
                } else {
                    FlowingBadgeColumn(app.badges, badgeIconSize, asset, dispatch, badgeTextStyle)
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
                    QuickLaunchRow(statusBar, asset, dispatch, theme)
                }
            } else {
                QuickLaunchRow(statusBar, asset, dispatch, theme)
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
                    SimpleSquareImage(asset(logo.icon), baseIconSize)
                }
            }
        }
    }
}

@Composable
private fun QuickLaunchRow(
    statusBar: StatusBarPayload,
    asset: (String?) -> String?,
    dispatch: (Action?) -> Unit,
    theme: IdleScreenLayout
) {
    val qlBarStyle = theme.style.quickLaunchBar
    val buttonStyle = qlBarStyle?.button

    // Choose icon size: quickLaunchBar.iconSizeDp if > 0 else fall back to cardLogoBar or a default
    val cardLogoBarStyle = theme.style.cardLogoBar
    val quickLaunchIconSize = ((qlBarStyle?.iconSizeDp ?: 0).takeIf { it > 0 } ?: (cardLogoBarStyle?.iconSizeDp ?: 24)).dp

    val buttonCornerRadius = (buttonStyle?.cornerRadiusDp ?: 16).dp
    val buttonPaddingH = (buttonStyle?.paddingHorizontalDp ?: 12).dp
    val buttonPaddingV = (buttonStyle?.paddingVerticalDp ?: 6).dp
    val buttonBackgroundColor = buttonStyle?.background?.toColor()
    val buttonBorderColor = buttonStyle?.borderColor?.toColor()
    val buttonBorderWidth = (buttonStyle?.borderWidthDp ?: 0).dp
    val buttonElevated = buttonStyle?.elevated ?: false
    val buttonElevation = (buttonStyle?.elevationDp ?: 4).dp

    val shape = RoundedCornerShape(buttonCornerRadius)

    // Resolve text style for quick launch labels if provided
    val labelTextStyle = qlBarStyle?.textStyleRef?.let { refName ->
        val styles = theme.style.textStyles
        when (refName) {
            "timeText"       -> styles.timeText
            "dateText"       -> styles.dateText
            "statusValue"    -> styles.statusValue
            "muted"          -> styles.muted
            "errorText"      -> styles.errorText
            "launchBarLabel" -> styles.launchBarLabel
            else              -> null
        }
    }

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
                        SimpleSquareImage(iconPath, quickLaunchIconSize)
                        Spacer(Modifier.width(8.dp))
                    }
                    if (labelTextStyle != null) {
                        Text(
                            ql.label,
                            fontSize = labelTextStyle.fontSizeSp.sp,
                            fontWeight = labelTextStyle.fontWeight.toCompose(),
                            color = labelTextStyle.color.toColor().copy(alpha = labelTextStyle.alpha.toFloat())
                        )
                    } else {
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
}

@Composable
fun FlowingBadgeColumn(
    badges: List<AppLineBadge>,
    iconSize: Dp,
    asset: (String?) -> String?,
    dispatch: (Action?) -> Unit,
    textStyle: TextStyle? = null,
) {
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val maxWidthDp = maxWidth
        val targetBadgeWidth = 110.dp
        val minBadgeWidth = 80.dp
        val gap = 4.dp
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
                            val ts = textStyle
                            if (ts != null) {
                                IconWithText(
                                    iconPath = asset(badge.icon),
                                    text = badge.text,
                                    iconSize = iconSize,
                                    textStyle = ts,
                                )
                            } else {
                                IconWithText(asset(badge.icon), badge.text, iconSize)
                            }
                        }
                    }
                    val missing = (maxPerRow - rowBadges.size).coerceAtLeast(0)
                    repeat(missing) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}
