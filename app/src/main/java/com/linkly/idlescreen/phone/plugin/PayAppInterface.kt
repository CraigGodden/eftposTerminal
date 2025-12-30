package com.linkly.idlescreen.phone.plugin

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.linkly.idlescreen.phone.PayApp.TransRec

/**
 * Base interface for modules that participate in the PayApp transaction flow.
 */
interface PayAppInterface {

    /** Optional engine-level plugin backing this module, if any. */
    val enginePlugin: BaseModule?
        get() = null


    /**
     * Default UI decision: defer to the engine plugin's UI intent flags.
     */
    fun shouldShowFullScreen(transRec: TransRec): Boolean =
        enginePlugin?.wantsFullScreenUi == true

    fun shouldShowGetCardOverlay(transRec: TransRec): Boolean =
        enginePlugin?.wantsPopupUi == true


    @Composable
    fun FullScreenDisplay(
        transRec: TransRec,
        modifier: Modifier,
        onFinished: (ModuleResult) -> Unit
    ) {
    }
    /**
     * Optional overlay UI that can be shown on the Get Card screen.
     * Default implementation does nothing.
     */
    @Composable
    fun GetCardOverlay(
        transRec: TransRec,
        modifier: Modifier,
        onDismissed: () -> Unit
    ) {
        // default: no overlay
    }
}

