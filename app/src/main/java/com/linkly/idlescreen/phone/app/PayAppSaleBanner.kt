package com.linkly.idlescreen.phone.app

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.linkly.idlescreen.phone.PayApp.TransRec
import com.linkly.idlescreen.phone.components.resolveThemeColor
import com.linkly.idlescreen.phone.components.toColor
import com.linkly.idlescreen.phone.plugin.BaseModule
import com.linkly.idlescreen.phone.plugin.BaseModule.Companion.LocalTheme

/**
 * Generic sale banner for PayApp screens.
 *
 * - Reuses the same banner image rendering as the Idle StatusBar (theme.style.banner).
 * - Also shows the transaction amount derived from [transRec].
 *
 * This composable is designed to be dropped into any PayScreenBody slot
 * (header/banner/body/footer) without owning the surrounding layout.
 */
@Composable
fun PayAppSaleBanner(
    transRec: TransRec,
    modifier: Modifier = Modifier,
    onCancel: () -> Unit = {},

    amountTextStyleRef: String? = null,
    amountPrefix: String = "Amount",
    txnTypeTextStyleRef: String? = null,

    showTxnType: Boolean = true,
    showAmount: Boolean = true,
    showCardLogo: Boolean = true,
    showCancelButton: Boolean = true,

    actionText: String? = null,
    actionTextLeftIcon: String? = null,
    actionTextRightIcon: String? = null,

    spacing: Dp = 8.dp,
) {

    val theme = LocalTheme.current
    val saleBannerStyle = theme.style.payScreen?.saleBanner

    val dividerWidthDp = saleBannerStyle?.dividerWidthDp ?: 0
    val dividerColor = saleBannerStyle?.dividerColor ?: "white"
    val dividerAtBottom = saleBannerStyle?.dividerAtBottom ?: false
    val singleLineAmountAndType = saleBannerStyle?.singleLineAmountAndType ?: false

    // Shared amount strings/styles.
    val amountText = "$amountPrefix$" + "%.2f".format(transRec.tamounts.amount / 100.0)
    val amountTs = theme.resolveTextStyle(amountTextStyleRef) ?: getDefaultTextStyle()

    val borderWidthDp = saleBannerStyle?.borderWidthDp ?: 0
    val borderColor = saleBannerStyle?.borderColor ?: "white"

    val baseCornerRadiusDp = saleBannerStyle?.cornerRadiusDp ?: 0
    val topCornerRadiusDp = saleBannerStyle?.topCornerRadiusDp ?: baseCornerRadiusDp
    val bottomCornerRadiusDp = saleBannerStyle?.bottomCornerRadiusDp ?: baseCornerRadiusDp

    val containerBgRaw: String? = saleBannerStyle?.background
    val containerBg: Color? = containerBgRaw
        ?.takeIf { it.isNotBlank() }
        ?.let { raw -> theme.resolveThemeColor(raw) ?: raw.toColor() }

    val borderWidth = borderWidthDp.dp
    val borderColorResolved: Color? = borderColor
        .takeIf { it.isNotBlank() }
        ?.let { raw -> theme.resolveThemeColor(raw) ?: raw.toColor() }

    val borderShape = RoundedCornerShape(
        topStart = topCornerRadiusDp.dp,
        topEnd = topCornerRadiusDp.dp,
        bottomStart = bottomCornerRadiusDp.dp,
        bottomEnd = bottomCornerRadiusDp.dp,
    )

    val elevationDp = saleBannerStyle?.elevationDp ?: 0

    @Composable
    fun showAmountStandalone() {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ThemedText(
                text = amountText,
                style = amountTs,
                textAlign = TextAlign.Center,
                overrideColor = "#FFFFFFFF",
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .let { base ->
                if (elevationDp > 0) {
                    base.graphicsLayer {
                        shadowElevation = elevationDp.dp.toPx()
                        shape = borderShape
                        clip = false
                        // Compose default shadow colors can be subtle, especially over dark backgrounds.
                        ambientShadowColor = Color.Black.copy(alpha = 0.35f)
                        spotShadowColor = Color.Black.copy(alpha = 0.45f)
                    }
                } else base
            }
            .clip(borderShape)
            .let { base -> if (containerBg != null) base.background(containerBg) else base }
            .let { base ->
                if (borderColorResolved != null && borderWidth > 0.dp) base.border(borderWidth, borderColorResolved, borderShape) else base
            },
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            val bannerName =
                theme.style.payScreen?.saleBanner?.banner?.name
                    ?.takeIf { it.isNotBlank() }
                    ?: theme.style.banner?.bannerName
                    ?: ""
            val showBanner = theme.style.payScreen?.saleBanner?.banner?.show ?: false
            val cancelButtonPosition = theme.style.payScreen.saleBanner.cancelButtonPosition

            val cardLogoPosition = theme.style.payScreen.saleBanner.cardLogo?.position
            val cardLogoIconSizeDp = theme.style.payScreen.saleBanner.cardLogo?.iconSizeDp ?:  36
            val cardLogoAllowScroll = theme.style.payScreen.saleBanner.cardLogo?.scroll ?: true
            val cardLogoBackgroundColor = theme.style.payScreen.saleBanner.cardLogo?.backgroundColor ?: "#00000000"

            @Composable
            fun showCardLogoIfRequired(position: SalesBannerCardLogoPosition){
                if (showCardLogo && cardLogoPosition == position) {

                    DrawPayScreenCardLogo(
                        iconSizeDp = cardLogoIconSizeDp,
                        allowScroll = cardLogoAllowScroll,
                        backgroundColor = cardLogoBackgroundColor
                    )
                }


            }

            // Not supporting this as it moves the Cancel Button Down
            // and it painful to fix that here!!
          //  showCardLogoIfRequired("TOP")


            if (showBanner) {
                DrawPayScreenBanner(
                    bannerName = bannerName,
                    bannerHeightDp = 50,
                    bannerWidthDp = 250,
                    contentScale = ContentScale.FillWidth,
                    drawCancelButton = showCancelButton,
                    cancelButtonPosition = cancelButtonPosition,
                    centerBanner = true,
                    onCancel = onCancel
                )
            }
            showCardLogoIfRequired(SalesBannerCardLogoPosition.BELOW_BANNER)

            if (showTxnType) {
                val ts = theme.resolveTextStyle(txnTypeTextStyleRef) ?: getDefaultTextStyle()

                Box(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ThemedText(
                            text = "Purchase",
                            style = ts,
                            textAlign = TextAlign.Center,
                            overrideColor = "#FFFFFFFF",
                            maxLines = 1,
                        )

                        if (singleLineAmountAndType && showAmount) {
                            Spacer(modifier = Modifier.width(8.dp))
                            ThemedText(
                                text = amountText,
                                style = amountTs,
                                textAlign = TextAlign.Center,
                                overrideColor = "#FFFFFFFF",
                                maxLines = 1,
                            )
                        }
                    }
                }
            }

            if (!singleLineAmountAndType && showAmount) {
                showAmountStandalone()
            }
            showCardLogoIfRequired(SalesBannerCardLogoPosition.BELOW_AMOUNT)

            if (dividerWidthDp>0) {
                ThemedDivider(color = dividerColor, thickness = dividerWidthDp.dp )
            }

            if (actionText != null) {
                val actionTextStyleRef = theme.style.payScreen.saleBanner.actionTextStyleRef
                val actionTextPaddingBeforeDp = theme.style.payScreen.saleBanner.actionTextPaddingBeforeDp
                val actionTextPaddingAfterDp = theme.style.payScreen.saleBanner.actionTextPaddingAfterDp
                val ts = theme.resolveTextStyle(actionTextStyleRef) ?: getDefaultTextStyle()

                @Composable
                fun ActionTextIcon(icon: String) {
                    if (icon.isBlank()) return

                    // Icon size should track the action text font size.
                    // Our TextStyle.fontSize is stored as a Material-style string like "16sp".
                    // Fall back to 16dp if parsing fails.
                    val iconSizeDp: Dp = runCatching {
                        ts.fontSize
                            .trim()
                            .removeSuffix("sp")
                            .toFloat()
                            .dp
                    }.getOrElse { 16.dp }

                    SimpleIconOrEmoji(
                        iconValue = icon,
                        size = iconSizeDp,
                        iconOverlay = null,
                    )
                }

                Column(modifier = Modifier.fillMaxWidth()) {
                    if (actionTextPaddingBeforeDp > 0) {
                        Spacer(modifier = Modifier.height(actionTextPaddingBeforeDp.dp))
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (actionTextLeftIcon?.isNotEmpty() == true) {
                            ActionTextIcon(actionTextLeftIcon)
                        }

                        ThemedText(
                            text = actionText,
                            style = ts,
                            textAlign = TextAlign.Center,
                            overrideColor = "white",
                        )

                        if (actionTextRightIcon?.isNotEmpty() == true) {
                            ActionTextIcon(actionTextRightIcon)
                        }
                    }

                    if (actionTextPaddingAfterDp > 0) {
                        Spacer(modifier = Modifier.height(actionTextPaddingAfterDp.dp))
                    }
                }
            }
            showCardLogoIfRequired(SalesBannerCardLogoPosition.BOTTOM)
            if (actionText != null && dividerAtBottom && dividerWidthDp>0) {
                ThemedDivider(color = dividerColor,thickness = dividerWidthDp.dp )
            }
            val endGap = theme.style.payScreen.saleBanner.gapAtEndDp
            if (endGap>0){
                Spacer(modifier = Modifier.height(endGap.dp))
            }
        }
    }
}


@Composable
fun DrawPayScreenCardLogo(
    iconSizeDp:Int = 36,
    allowScroll:Boolean = true,
    widgetSpan: Int = -1,
    backgroundColor:String = "transparent"
){
    val cardLogoRender = RenderNode(
        type = RenderType.CARD_LOGO_SECTION,
        cardLogo = RenderCardLogoConfig(
            icons = BaseModule.getInUseLogos(),
            iconSizeDp = iconSizeDp,
            scroll = allowScroll
        ),
    )
    val demoWidget = remember {
        WidgetPayload(
            appId = "PayScreenCardLogo",
            spanColumns = widgetSpan,
            backgroundColor = backgroundColor,
            render = cardLogoRender,
            borderWidthDp = 0
        )
    }
    RenderWidgetHere( widget = demoWidget )
}

@Composable
fun BoxScope.DrawPayScreenCancelButton(
    cancelAlignment: Alignment,
    onCancel: () -> Unit,
) {
    val theme = LocalTheme.current
    val cancelButtonStyle = theme.style.buttons.payScreenCancelButton
    val iconSize = cancelButtonStyle.iconSizeDp.dp
    val iconModifier = theme.getButtonModifierFromStyle(styleName = cancelButtonStyle.buttonStyleRef)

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
fun DrawPayScreenBanner(
    bannerName: String,
    bannerHeightDp: Int = 0,
    bannerWidthDp: Int = 0,
    drawCancelButton: Boolean = false,
    cancelButtonPosition: SalesBannerCancelPosition = SalesBannerCancelPosition.RIGHT,
    /** When true, center the banner relative to the full banner width (independent of cancel button). */
    centerBanner: Boolean = false,
    contentScale: ContentScale = ContentScale.FillWidth,
    onCancel: () -> Unit = {}
) {
    val resolved = asset(bannerName) ?: return
    val hasExplicitHeight = bannerHeightDp > 0
    val hasExplicitWidth = bannerWidthDp > 0

    val boxModifierBase = Modifier
        .fillMaxWidth()
        .let { m -> if (hasExplicitHeight) m.height(bannerHeightDp.dp) else m }
        .padding(bottom = 0.dp)

    // Normalize cancel button position.
 //  val cancelPos = cancelButtonPosition.trim().uppercase()
    val showCancel = drawCancelButton && cancelButtonPosition != SalesBannerCancelPosition.NONE

    Box(
        modifier = boxModifierBase,
        contentAlignment = Alignment.Center
    ) {
        // Size the actual image.
        val imageModifier = if (hasExplicitHeight) {
            Modifier
                .height(bannerHeightDp.dp)
                .fillMaxWidth()
        } else {
            Modifier.fillMaxSize()
        }

        // Reserve space for the cancel button so it never overlaps the banner.
        // Centering should still be based on the full screen width, so we use symmetric padding
        // (both start and end) equal to the reserved width when the cancel button is shown.
        val cancelReserveWidth = 56.dp

        val bannerContainerModifier = Modifier
            .fillMaxSize()
            .let { m ->
                if (!showCancel) return@let m
                // Symmetric padding keeps the visual center stable while guaranteeing space for the button.
                m.padding(start = cancelReserveWidth, end = cancelReserveWidth)
            }

        // Draw banner centered in the full available width (optionally with explicit width),
        // while keeping reserved padding so the cancel button doesn't overlap it.
        Box(
            modifier = bannerContainerModifier,
            contentAlignment = if (centerBanner) Alignment.Center else Alignment.Center
        ) {
            val bannerAreaModifier = if (hasExplicitWidth) {
                Modifier.width(bannerWidthDp.dp).fillMaxHeight()
            } else {
                Modifier.fillMaxWidth().fillMaxHeight()
            }

            Box(
                modifier = bannerAreaModifier,
                contentAlignment = Alignment.Center
            ) {
                coil.compose.AsyncImage(
                    model = resolved,
                    contentDescription = null,
                    modifier = imageModifier,
                    contentScale = contentScale
                )
            }
        }

        // Cancel button overlay pinned to the requested side.
        if (showCancel) {
            val cancelAlignment =
                if (cancelButtonPosition == SalesBannerCancelPosition.LEFT)
                    Alignment.CenterStart
                else
                    Alignment.CenterEnd
            Box(
                modifier = Modifier
                    .align(cancelAlignment)
                    .wrapContentWidth()
                    .fillMaxHeight(),
                contentAlignment = Alignment.Center,
            ) {
                DrawPayScreenCancelButton(Alignment.Center, onCancel)
            }
        }
    }
}
