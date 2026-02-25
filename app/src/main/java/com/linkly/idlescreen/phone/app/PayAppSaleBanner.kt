package com.linkly.idlescreen.phone.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
    theme: IdleScreenLayout,
    transRec: TransRec,
    modifier: Modifier = Modifier,
    onCancel: () -> Unit = {},


    amountTextStyleRef: String? = null,
    amountPrefix: String = "Amount",
    txnTypeTextStyleRef: String? = null,



    showTxnType: Boolean = true,
    showAmount: Boolean = true,
    showCardLogo: Boolean = true,
    spacing: Dp = 8.dp,
) {

    @Composable
    fun showAmount()
    {
            //    Spacer(Modifier.height(spacing))

            val amountText = "$amountPrefix$" + "%.2f".format(transRec.tamounts.amount / 100.0)
            val ts = theme.resolveTextStyle(amountTextStyleRef) ?: getDefaultTextStyle()

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ThemedText(
                    text = amountText,
                    style = ts,
                    theme = theme,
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


        if (showBanner) {
            StatusBarBanner2(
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

        val singleLineAmountAndType = theme.style.payScreen?.saleBanner?.singleLineAmountAndType ?: false
        if (showTxnType) {
            val ts = theme.resolveTextStyle(txnTypeTextStyleRef) ?: getDefaultTextStyle()

            Spacer(Modifier.height(spacing))
            // Cancel overlay must be invoked from within a BoxScope (it uses Modifier.align).
            Box(modifier = Modifier.fillMaxWidth()) {

//                val cancelAlignment = Alignment.TopEnd
//                DrawPayScreenCancelButton(cancelAlignment, onCancel)

                // Draw Txn Type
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
                        theme = theme,
                        textAlign = TextAlign.Center,
                        overrideColor = "#FFFFFFFF",
                    )
                    if (singleLineAmountAndType && showAmount) {
                        showAmount()
                    }
                }
            }
        }
        if (!singleLineAmountAndType && showAmount) showAmount()

        if (showCardLogo) {
            showCardLogo(
                iconSizeDp = theme.style.payScreen?.saleBanner?.cardLogo?.iconSizeDp ?:  36,
                allowScroll = theme.style.payScreen?.saleBanner?.cardLogo?.scroll ?: true,
                backgroundColor = theme.style.payScreen?.saleBanner?.cardLogo?.backgroundColor ?: "#00000000"
            )
        }

        if (cancelButtonPosition == "BOTTOM")
        {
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

    }
}


@Composable
fun showCardLogo(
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
        theme = PluginManager.getTheme()!!
    )
    Spacer(modifier = Modifier.height(12.dp))

}
