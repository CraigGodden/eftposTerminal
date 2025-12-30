package com.linkly.idlescreen.phone.plugin

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.linkly.idlescreen.phone.PayApp.TransRec

/**
 * Convenience base class for PayApp modules that are also engine plugins.
 */
abstract class PayAppBasePlugin : BasePlugin(), PayAppModule {

    override val enginePlugin: BasePlugin
        get() = this

    // Separate composable holders used only by PayAppBasePlugin; we do NOT
    // override BasePlugin's pendingFullScreen/pendingPopup so we avoid the
    // "final and cannot be overridden" error.
//    protected var pendingFullScreenComposable:
//        (@Composable (TransRec, Modifier, (PluginResult) -> Unit) -> Unit)? = null
//    protected var pendingPopupComposable:
//        (@Composable (TransRec, Modifier, () -> Unit) -> Unit)? = null

    /**
     * Helper for modules to request UI for the current event.
     *
     * Example usage from a module:
     *   return showScreen { tr, modifier, onFinished ->
     *       MyFullScreen(tr, modifier) { result -> onFinished(result) }
     *   }
     */
//    protected fun showScreen(
//        fullScreen: Boolean = true,
//        screen: @Composable (TransRec, Modifier, (PluginResult) -> Unit) -> Unit
//    ): PluginResult {
//        if (fullScreen) {
//            pendingFullScreenComposable = screen
//            wantsFullScreenUi = true
//        } else {
//            pendingPopupComposable = { transRec, modifier, onDismissed ->
//                screen(transRec, modifier) { _ -> onDismissed() }
//            }
//            wantsPopupUi = true
//        }
//        return PluginResult.Continue
//    }

//    /** Convenience helper for flag-only full-screen requests. */
//    protected fun showScreen(): PluginResult {
//        wantsFullScreenUi = true
//        return PluginResult.Continue
//    }
//
//    /** Convenience helper for flag-only popup requests. */
//    protected fun showPopup(): PluginResult {
//        wantsPopupUi = true
//        return PluginResult.Continue
//    }

    @Composable
    override fun FullScreenDisplay(
        transRec: TransRec,
        modifier: Modifier,
        onFinished: (PluginResult) -> Unit
    ) {
//        val custom = pendingFullScreenComposable
//        if (custom != null) {
//            // one-shot: clear before invoking so we don't loop
//            pendingFullScreenComposable = null
//            wantsFullScreenUi = false
//            custom(transRec, modifier) { result ->
//                useNoUi()
//                onFinished(result)
//            }
//        } else {
//            onFinished(PluginResult.Continue)
//        }
    }

    @Composable
    override fun GetCardOverlay(
        transRec: TransRec,
        modifier: Modifier,
        onDismissed: () -> Unit
    ) {
//        val popup = pendingPopupComposable
//        if (popup != null) {
//            pendingPopupComposable = null
//            wantsPopupUi = false
//            popup(transRec, modifier) {
//                useNoUi()
//                onDismissed()
//            }
//        } else {
//            onDismissed()
//        }
    }
}
