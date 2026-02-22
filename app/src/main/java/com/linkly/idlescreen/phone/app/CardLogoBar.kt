package com.linkly.idlescreen.phone.app

import android.annotation.SuppressLint
import android.util.Log
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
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
import androidx.compose.ui.input.pointer.pointerInput
import com.linkly.idlescreen.phone.plugin.BaseModule
import com.linkly.idlescreen.phone.plugin.PluginManager


@SuppressLint("UnusedBoxWithConstraintsScope")
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CardLogoSection(
    theme: IdleScreenLayout,
    statusBar: StatusBarPayload,
    position: CardLogoPosition,
    padding: Dp,
    forcedDraw: Boolean = false,  // Force it to draw here.
    forcedSize: Int? = null,      // Force the icon size
    autoScroll: Boolean? = null
) {
    val cardLogoCfg = statusBar.cardLogos ?: return
    val logos = cardLogoCfg.items
    if (logos.isEmpty()) return

    val cardLogoBarStyle = theme.style.cardLogoBar

    val effectivePosition = cardLogoBarStyle?.position ?: CardLogoPosition.NONE
    if (!forcedDraw) {
        if (effectivePosition != position) {
            return
        }
    }

    // Horizontal gap is theme-driven; default to 6dp
    val hGap = (cardLogoBarStyle?.horizontalGapDp ?: 6).dp
    // Vertical gap is fixed for now; can be themed later if needed
    val vGap =   (cardLogoBarStyle?.verticalGapDp ?: 4).dp

    val menuButtonPosition = theme.style.statusBar.menuButtonPosition
    val mb = theme.style.buttons?.menuButton
    val shouldShowMenuRightOfLogos = !forcedDraw && (menuButtonPosition == MenuIconPosition.RIGHT_OF_CARD_LOGO)
    val menuGap = 4.dp
    val menuButtonSize: Dp =
        if (shouldShowMenuRightOfLogos && mb != null) {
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
            val rawThemeSize = forcedSize ?: cardLogoBarStyle?.iconSizeDp ?: 0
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


           // val shouldScroll = hasFixedSize && overflow && count > 0
            val shouldScroll = autoScroll ?: hasFixedSize && overflow && count > 0

            // Constrain the rendered logo area so it can't draw under the menu button.
            val logoAreaModifier = Modifier.width(contentWidthDp + (padding * 2))

            // Hoist marquee state so clicks/recomposition don't restart the scroll.
            val scrollState = rememberScrollState()
            var marqueeSingleSetWidthPx by remember { mutableStateOf(0) }
            var marqueeViewportWidthPx by remember { mutableStateOf(0) }
            val baseSpeedMs = themeScrollMs.coerceIn(2000, 120000)
            val logosSignature = remember(logos) { logos.joinToString("|") { it.icon } }

            LaunchedEffect(shouldScroll, logosSignature, marqueeSingleSetWidthPx, marqueeViewportWidthPx, baseSpeedMs) {
                if (!shouldScroll) return@LaunchedEffect
                if (marqueeSingleSetWidthPx == 0 || marqueeViewportWidthPx == 0) return@LaunchedEffect
                if (marqueeSingleSetWidthPx <= marqueeViewportWidthPx) return@LaunchedEffect

                val totalScrollDistance = marqueeSingleSetWidthPx
                while (true) {
                    scrollState.animateScrollTo(
                        value = totalScrollDistance,
                        animationSpec = tween(durationMillis = baseSpeedMs, easing = LinearEasing)
                    )
                    scrollState.scrollTo(0)
                }
            }

            // Put logos and menu in the same Row so they share identical vertical alignment.
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (shouldScroll) {
                    Box(
                        modifier = logoAreaModifier
                            .onSizeChanged { marqueeViewportWidthPx = it.width }
                    ) {
                        Row(
                            modifier = Modifier.horizontalScroll(scrollState, enabled = false),
                            horizontalArrangement = Arrangement.Start,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.onSizeChanged { marqueeSingleSetWidthPx = it.width },
                                horizontalArrangement = Arrangement.spacedBy(hGap),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                logos.forEach { logo ->
                                    Box(
                                        modifier = Modifier
                                            .size(logoIconSize)
                                            .pointerInput(Unit) {
                                                awaitEachGesture {
                                                    awaitFirstDown(requireUnconsumed = false)
                                                    // swallow touch so it doesn't interrupt the marquee
                                                }
                                            }
                                    ) {
                                        SimpleIconOrEmoji(
                                            iconValue = logo.icon,
                                            size = logoIconSize
                                        )
                                    }
                                }
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(hGap),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                logos.forEach { logo ->
                                    Box(
                                        modifier = Modifier
                                            .size(logoIconSize)
                                            .pointerInput(Unit) {
                                                awaitEachGesture {
                                                    awaitFirstDown(requireUnconsumed = false)
                                                }
                                            }
                                    ) {
                                        SimpleIconOrEmoji(
                                            iconValue = logo.icon,
                                            size = logoIconSize
                                        )

                                    }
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
                                SimpleIconOrEmoji(iconValue = logo.icon, size = logoIconSize)
                            }
                        }
                    }
                }

                // Trailing menu button (takes the reserved space)
                if (menuButtonSize > 0.dp && mb != null) {
                    Spacer(Modifier.width(menuGap))
                    StatusBarMenuButton(
                        theme = theme,
                        menuIconSize = menuButtonSize,
                    )
                }
            }
        }
    }

    Spacer(Modifier.height(vGap))

}


//--- Card Logo as a widget based on the theme.
fun drawCardLogoAsWidget(theme: IdleScreenLayout) {
    val logoSize = theme.style.cardLogoBar?.iconSizeDp ?: 0
    val iconRowSizeDp = if (logoSize > 0) logoSize else null

    var pinToBottom = false
    var pinToTop = false
    val cpos = theme.style.cardLogoBar?.position ?: return
    var autoScroll = true

    // set up special properties for the Widget Section its on.
    val ws = when (cpos) {
        CardLogoPosition.BOTTOM_OF_SCREEN -> {
            pinToBottom = true
            WidgetSection.BOTTOM
        }

        CardLogoPosition.TOP_OF_SCREEN -> WidgetSection.SYSTEM_BAR

        CardLogoPosition.LEFT_PANE -> {
            autoScroll = false
            WidgetSection.LEFT_PANE
        }

        CardLogoPosition.RIGHT_PANE -> {
            autoScroll = false
            WidgetSection.RIGHT_PANE
        }

        else -> WidgetSection.TOP
    }

    if (cpos != CardLogoPosition.BOTTOM_OF_SCREEN) {
        pinToTop = true
    }
    val cardLogoRender = RenderNode(
        type = RenderType.CARD_LOGO_SECTION,
        cardLogo = RenderCardLogoConfig(
            icons = BaseModule.getInUseLogos(),
            iconSizeDp = iconRowSizeDp,
            scroll = autoScroll
        ),
    )

    PluginManager.appCallbacks?.updateWidget(
        appId = "_cardLogoWidget_",
        newRender = cardLogoRender,
        spanColumns = -1,
        section = ws,
        pinToBottom = pinToBottom,
        pinToTop = pinToTop,
        //backgroundColor = "#00000000",
    //    backgroundColor = theme.style.cardLogoBar.background,
        onClick = null,
     //   showBorder = theme.style.cardLogoBar.borderWidthDp >0
    )
}


