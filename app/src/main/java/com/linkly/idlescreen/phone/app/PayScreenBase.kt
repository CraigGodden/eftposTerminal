package com.linkly.idlescreen.phone.app

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.linkly.idlescreen.phone.PayApp.TransRec
import com.linkly.idlescreen.phone.plugin.BaseModule.Companion.LocalTheme


class PayScreenBase(
   // val theme: IdleScreenLayout,
    val transRec: TransRec,    // used to get the amount and TxnType

    //--- Boolean options that the Screen can set to change the default behavior
    val showDefaultBanner: Boolean = true,
    val showCardLogoOnBanner: Boolean? = null,
    val showCancelButton: Boolean = true,
    // --- Text and Icons to describe the action of the screen ( Present Card etc)
    val actionText: String? = null,
    val actionTextLeftIcon: String? = null,
    val actionTextRightIcon: String? = null,

    ): ScreenBase() {

    init {
        //---- Set up the Default Banner to be called back to the owner when it needs to be drawn
        if (showDefaultBanner) {
    //        val payScreenLayout = theme.style.payScreen?.layout
 //           val bannerTarget = parseToSection(payScreenLayout?.bannerSection, ScreenSection.HEADER)
            addToRenderList(ScreenSection.HEADER) { section, m, w, h ->
                DrawDefaultSalesBanner(
                    theme = LocalTheme.current,
                    transRec = transRec,
                    inner = m,
                    showCardLogo = showCardLogoOnBanner,
                    showCancelButton = showCancelButton,
                    onCancel = onCancelCb,
                    actionText = actionText,
                    actionTextLeftIcon = actionTextLeftIcon,
                    actionTextRightIcon = actionTextRightIcon,
                )
            }
        }

        // We could set up a default Footer here. (if the theme defined one) and it would show on every screen that derives this


    }

    @Composable
    fun RenderBody(modifier: Modifier = Modifier, onCancel: () -> Unit) {
        //--- Use the PayScreen Themeto draw this screen.
        val screenStyle = LocalTheme.current.style.payScreen ?: return
        RenderScreenBody(
            screenStyle = screenStyle,
            modifier = modifier,
            onCancel = onCancel
        )
    }
}


@Composable
fun DrawDefaultSalesBanner(
    theme: IdleScreenLayout,
    transRec: TransRec,
    inner: Modifier = Modifier,
    showCardLogo: Boolean? = null,
    showCancelButton: Boolean = true,
    onCancel: () -> Unit = {},
    actionText: String? = null,
    actionTextLeftIcon: String? = null,
    actionTextRightIcon: String? = null,
) {
    PayAppSaleBanner(
        transRec = transRec,
        modifier = inner,
        amountPrefix = "",
        amountTextStyleRef = theme.style.payScreen?.saleBanner?.amountTextStyleRef ?: "header",
        showCardLogo = showCardLogo ?: theme.style.payScreen?.saleBanner?.cardLogo?.show ?: true,
        showCancelButton = showCancelButton,
        txnTypeTextStyleRef = theme.style.payScreen?.saleBanner?.txnTypeTextStyleRef ?: "header1",
        onCancel = onCancel,
        actionText = actionText,
        actionTextLeftIcon = actionTextLeftIcon,
        actionTextRightIcon = actionTextRightIcon,
    )
}
