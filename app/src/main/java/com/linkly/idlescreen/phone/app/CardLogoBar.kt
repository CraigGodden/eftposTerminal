package com.linkly.idlescreen.phone.app

import android.annotation.SuppressLint
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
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
    dispatch: (Action?) -> Unit,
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

    val menuButtonPosition = theme.style.statusBar.menuButtonPosition
    val mb = theme.style.buttons?.menuButton
    val shouldShowMenuRightOfLogos = (menuButtonPosition == MenuIconPosition.RIGHT_OF_CARD_LOGO)
    val menuGap = 4.dp
    val menuButtonSize: Dp = if (shouldShowMenuRightOfLogos && mb != null) {
        mb.iconSizeDp.dp + (mb.paddingDp.dp * 2)
    } else 0.dp
    val trailingReserve: Dp = if (menuButtonSize > 0.dp) menuButtonSize + menuGap else 0.dp

    // Single implementation of the logo drawing logic. If the menu is present,
    // we simply reduce the available width by the reserved trailing space.
    Box(modifier = Modifier.fillMaxWidth()) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val count = logos.size
            val contentWidthDp = (maxWidth - padding * 2 - trailingReserve).coerceAtLeast(0.dp)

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

            // NOTE: Don't add vertical spacing here; it would shift only the logos (not the menu).

            // Scrolling rule:
            // - If theme.iconSizeDp == 0 (auto-fit), we never scroll: we already sized to fit.
            // - If theme.iconSizeDp > 0 (fixed size), we scroll only when content overflows.
            val themeScrollMs = cardLogoBarStyle?.scrollSpeedMs ?: 30000
            val shouldScroll = hasFixedSize && overflow && count > 0

            // Constrain the rendered logo area so it can't draw under the menu button.
            val logoAreaModifier = Modifier.width(contentWidthDp + (padding * 2))

            // Put logos and menu in the same Row so they share identical vertical alignment.
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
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
                        modifier = logoAreaModifier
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
                        modifier = logoAreaModifier,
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

                // Trailing menu button (takes the reserved space)
                if (menuButtonSize > 0.dp && mb != null) {
                    Spacer(Modifier.width(menuGap))
                      Box(
                            modifier = Modifier
                                .size(menuButtonSize)
                                .clip(RoundedCornerShape(mb.cornerRadiusDp.dp))
                                .clickable {
                                    dispatch(
                                        Action(
                                            type = ActionType.OPEN_APP_LAUNCHER,
                                            reason = "menuFromBanner",
                                        )
                                    )
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            var iVal = mb.icon
                            if (mb.icon?.contains('/') == true || mb.icon?.contains('.') == true) {
                                iVal = asset(mb.icon)
                            }
                            SimpleIconOrEmoji(
                                iconValue = iVal,
                                size = cardLogoBarStyle?.iconSizeDp?.dp ?: 24.dp
                            )
                        }
                    }
            }
        }
    }
}
