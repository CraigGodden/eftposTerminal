package com.linkly.idlescreen.phone.plugin

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.linkly.idlescreen.phone.PayApp.TransRec

/**
 * Convenience base class for PayApp modules that are also engine plugins.
 */
abstract class PayAppBaseModule : BaseModule(), PayAppInterface {

    override val enginePlugin: BaseModule
        get() = this

    // Separate composable holders used only by PayAppBasePlugin; we do NOT
    // override BasePlugin's pendingFullScreen/pendingPopup so we avoid the
    // "final and cannot be overridden" error.
    protected var pendingFullScreenComposable:
        (@Composable (TransRec, Modifier, (ModuleResult) -> Unit) -> Unit)? = null
    protected var pendingPopupComposable:
        (@Composable (TransRec, Modifier, () -> Unit) -> Unit)? = null


    @Composable
    override fun FullScreenDisplay(
        transRec: TransRec,
        modifier: Modifier,
        onFinished: (ModuleResult) -> Unit
    ) {
        val custom = pendingFullScreenComposable
        if (custom != null) {
            // one-shot: clear before invoking so we don't loop
            pendingFullScreenComposable = null
            wantsFullScreenUi = false
            custom(transRec, modifier) { result ->
                useNoUi()
                onFinished(result)
            }
        } else {
            onFinished(ModuleResult.Continue)
        }
    }

    @Composable
    override fun GetCardOverlay(
        transRec: TransRec,
        modifier: Modifier,
        onDismissed: () -> Unit
    ) {
        val popup = pendingPopupComposable
        if (popup != null) {
            pendingPopupComposable = null
            wantsPopupUi = false
            popup(transRec, modifier) {
                useNoUi()
                onDismissed()
            }
        } else {
            onDismissed()
        }
    }
}
