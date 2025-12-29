package com.linkly.idlescreen.phone.PayApp.plugin

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.linkly.idlescreen.phone.PayApp.TransRec
import com.linkly.idlescreen.phone.idle.ModuleUiConfig

/**
 * Base interface for modules that participate in the PayApp transaction flow.
 */
interface PayAppModule {

    /** Optional engine-level plugin backing this module, if any. */
    val enginePlugin: BasePlugin?
        get() = null

    /**
     * Default UI decision: defer to the engine plugin's UI intent flags.
     */
    fun shouldShowFullScreen(transRec: TransRec): Boolean =
        enginePlugin?.wantsFullScreenUi == true

    fun shouldShowGetCardOverlay(transRec: TransRec): Boolean =
        enginePlugin?.wantsPopupUi == true

    /**
     * Optional full-screen UI this module wants to show during TxnStart
     * or any other event. Default is no-op.
     */
    @Composable
    fun FullScreenDisplay(
        transRec: TransRec,
        modifier: Modifier,
        onFinished: (PluginResult) -> Unit
    ) {
        // default: no custom screen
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

/**
 * Optional extension for modules that want to receive their ModuleUiConfig
 * directly from the IdlePayload.modules[].config block.
 */
//interface PayAppModuleWithConfig : PayAppModule {
//    fun applyModuleConfig(config: ModuleUiConfig?)
//}
