package com.linkly.idlescreen.phone.app

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.linkly.idlescreen.phone.components.toColor
import com.linkly.idlescreen.phone.components.toCompose
import com.linkly.idlescreen.phone.idle.*
import com.linkly.idlescreen.phone.plugin.CardLogo
import kotlinx.coroutines.delay

/**
 * Extracted StatusBar composable from IdleRenderer to keep that file smaller.
 */
@Composable
fun StatusBar(
    theme: IdleScreenLayout,
    statusBar: StatusBarPayload,
    asset: (String?) -> String?,
    dispatch: (Action?) -> Unit,
    cardLogos: List<CardLogo>
) {
    val sb = theme.style.statusBar
    val bg = sb.background.toColor()
    val iconSize = sb.iconSizeDp.dp
    val padding = theme.layout.sections.statusBar.paddingDp.dp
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

            // --- Second line: time + menu button on the same row ---
            val menuStyle = sb.menuButton
            val menuIconSize = (menuStyle?.iconSizeDp ?: sb.iconSizeDp).dp
            val menuPadding = (menuStyle?.paddingDp ?: 6).dp
            val menuCornerRadius = (menuStyle?.cornerRadiusDp ?: 10).dp

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Time (left/center/right depending on alignment)
                Box(
                    modifier = Modifier.weight(1f),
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

                            Text(
                                currentTime,
                                fontSize = ts.fontSizeSp.sp,
                                fontWeight = ts.fontWeight.toCompose(),
                                color = ts.color.toColor().copy(alpha = ts.alpha.toFloat())
                            )
                        }
                    }
                }

                sys.menuButton?.let {
                    Box(
                        Modifier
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

        Spacer(Modifier.height(rowGap))

        // --- Badges (from appLine) ---
        statusBar.appLine?.let { app ->
            FlowingBadgeColumn(app.badges, iconSize, asset)
        }

        // --- QuickLaunch row now comes from statusBar.quickLaunch ---
        if (statusBar.quickLaunch.isNotEmpty()) {
            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                statusBar.quickLaunch.forEachIndexed { index, ql ->
                    if (index > 0) Spacer(Modifier.width(12.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { dispatch(ql.action) }
                            .background(Color.White.copy(alpha = 0.1f))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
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

        // After rendering quickLaunch/badges, show card logos row if any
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
fun FlowingBadgeColumn(badges: List<AppLineBadge>, iconSize: Dp, asset: (String?) -> String?) {
    val maxPerRow = 3
    Column(modifier = Modifier.fillMaxWidth()) {
        badges.chunked(maxPerRow).forEachIndexed { rowIndex, rowBadges ->
            if (rowIndex > 0) Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                rowBadges.forEach { badge ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .wrapContentHeight()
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
