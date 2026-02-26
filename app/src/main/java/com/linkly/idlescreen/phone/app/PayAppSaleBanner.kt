package com.linkly.idlescreen.phone.app

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.linkly.idlescreen.phone.PayApp.TransRec
import com.linkly.idlescreen.phone.plugin.BaseModule
import com.linkly.idlescreen.phone.plugin.BaseModule.Companion.LocalTheme
import com.linkly.idlescreen.phone.plugin.PluginManager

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

    actionText: String? = null,

    spacing: Dp = 8.dp,
) {

    val theme = LocalTheme.current
    val dividerWidthDp = theme.style.payScreen?.saleBanner?.dividerWidthDp ?: 0
    val dividerColor = theme.style.payScreen?.saleBanner?.dividerColor ?: "white"
    val singleLineAmountAndType = theme.style.payScreen?.saleBanner?.singleLineAmountAndType ?: false

    // Shared amount strings/styles.
    val amountText = "$amountPrefix$" + "%.2f".format(transRec.tamounts.amount / 100.0)
    val amountTs = theme.resolveTextStyle(amountTextStyleRef) ?: getDefaultTextStyle()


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

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        val bannerName =
            theme.style.payScreen?.saleBanner?.banner?.name
                ?.takeIf { it.isNotBlank() }
                ?: theme.style.banner?.bannerName
                ?: ""
        val showBanner = theme.style.payScreen?.saleBanner?.banner?.show ?: false
        val cancelButtonPosition = theme.style.payScreen?.saleBanner?.cancelButtonPosition ?: "NONE"
        val showCancelButton = cancelButtonPosition!= "NONE" && cancelButtonPosition != "BOTTOM"

        val cardLogoAtTop = theme.style.payScreen?.saleBanner?.cardLogo?.top ?: false
        val cardLogoIconSizeDp = theme.style.payScreen?.saleBanner?.cardLogo?.iconSizeDp ?:  36
        val cardLogoAllowScroll = theme.style.payScreen?.saleBanner?.cardLogo?.scroll ?: true
        val cardLogoBackgroundColor = theme.style.payScreen?.saleBanner?.cardLogo?.backgroundColor ?: "#00000000"

        if (showCardLogo && cardLogoAtTop)
            DrawPayScreenCardLogo(
                iconSizeDp = cardLogoIconSizeDp,
                allowScroll =   cardLogoAllowScroll,
                backgroundColor = cardLogoBackgroundColor
        )
        if (showBanner) {
            DrawPayScreenBanner(
                bannerName = bannerName,
                bannerHeightDp = 50,
                bannerWidthDp = 250,
                contentScale = ContentScale.FillWidth,
                drawMenuButton = showCancelButton,
                centerBanner = true,
                // cancel button is now always on the far right inside StatusBarBanner2
                onCancel = onCancel
            )
        }
        // Reuse the exact banner drawing logic from the Idle status bar
     //  StatusBarBanner(theme = theme, ignoreMenuButton = true)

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
                    )

                    if (singleLineAmountAndType && showAmount) {
                        // Keep them close together with a small gap.
                        Spacer(modifier = Modifier.width(8.dp))
                        ThemedText(
                            text = amountText,
                            style = amountTs,
                            textAlign = TextAlign.Center,
                            overrideColor = "#FFFFFFFF",
                        )
                    }
                }
            }
        }

        if (!singleLineAmountAndType && showAmount) {
            showAmountStandalone()
        }

        if (showCardLogo && !cardLogoAtTop)
            DrawPayScreenCardLogo(
                iconSizeDp = cardLogoIconSizeDp,
                allowScroll =   cardLogoAllowScroll,
                backgroundColor = cardLogoBackgroundColor
            )

        // Draw Widget Row here for languages and Accessibility Mode if enabled.


        if (cancelButtonPosition == "BOTTOM") {
            Box(modifier = Modifier.fillMaxWidth()) {
                val cancelAlignment = Alignment.Center
                DrawPayScreenCancelButton(cancelAlignment, onCancel)
            }

//            Button(
//                onClick = onCancel,
//                modifier = theme.getButtonModifierFromStyle("danger")
//            ) {
//                ThemedText( text  = "Cancel" )
//            }

        }

        if (dividerWidthDp>0) {
            ThemedDivider(color = dividerColor, thickness = dividerWidthDp.dp )
        }

        if (actionText != null) {

            val actionTextStyleRef = theme.style.payScreen?.saleBanner?.actionTextStyleRef ?: "header"
            val actionTextPaddingDp = theme.style.payScreen?.saleBanner?.actionTextPaddingDp ?: 4


            val ts = theme.resolveTextStyle(actionTextStyleRef) ?: getDefaultTextStyle()
            Box(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = actionTextPaddingDp.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ThemedText(
                        text = actionText,
                        style = ts,
                        textAlign = TextAlign.Center,
                        overrideColor = "white",
                    )
                }
            }

            if (dividerWidthDp>0) {
                ThemedDivider(color = dividerColor,thickness = dividerWidthDp.dp )
            }

        }


        val gapAfterDividerDp = theme.style.payScreen?.saleBanner?.gapAfterDividerDp ?: 0
        if (gapAfterDividerDp>0){
            Spacer(modifier = Modifier.height(gapAfterDividerDp.dp))
        }


    }
}


@Composable
fun DrawPayScreenCardLogo(
    iconSizeDp:Int = 36,
    allowScroll:Boolean = true,
    widgetSpan: Int = -1,
    backgroundColor:String = "#00000000"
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
            render = cardLogoRender
        )
    }
    RenderWidget(
        widget = demoWidget,
        contentPadding = 0.dp

    )
}

@Composable
fun DrawPayScreenBanner(
    bannerName: String,
    bannerHeightDp: Int = 0,
    bannerWidthDp: Int = 0,
    drawMenuButton: Boolean = false,
    /** When true, center the banner area horizontally in the available space (excluding the cancel button slot). */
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

        if (drawMenuButton) {
            // Always keep the cancel button on the FAR RIGHT.
            // Layout: [ bannerArea (fills remaining width) ][ cancelButton ]
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = if (centerBanner) Alignment.Center else Alignment.CenterStart
                ) {
                    val bannerAreaModifier = if (hasExplicitWidth) {
                        Modifier.width(bannerWidthDp.dp).fillMaxHeight()
                    } else {
                        Modifier.fillMaxSize()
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

                Box(
                    modifier = Modifier
                        .wrapContentWidth()
                        .fillMaxHeight(),
                    contentAlignment = Alignment.Center
                ) {
                    DrawPayScreenCancelButton(Alignment.Center, onCancel)
                }
            }
        }
        else {
            // No button: center a fixed-width banner, or fill width.
            Box(
                //modifier = Modifier.fillMaxSize(),
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = if (centerBanner) Alignment.Center else Alignment.Center
            ) {
                Box(
                    modifier = if (hasExplicitWidth) {
                        Modifier.width(bannerWidthDp.dp).fillMaxHeight()
                    } else {
                       // Modifier.fillMaxSize()
                        Modifier.fillMaxWidth()
                    },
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
        }
    }
}
