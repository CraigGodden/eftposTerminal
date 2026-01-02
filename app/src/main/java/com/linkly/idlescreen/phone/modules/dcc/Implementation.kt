package com.linkly.idlescreen.phone.modules.dcc

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.linkly.idlescreen.phone.PayApp.TransRec
import com.linkly.idlescreen.phone.modules.dcc.ui.DccScreen
import com.linkly.idlescreen.phone.plugin.ModuleManifestInterface
import com.linkly.idlescreen.phone.plugin.ModuleResult
import com.linkly.idlescreen.phone.plugin.PayAppBaseModule

/**
 * DCC module: intercepts OnCardRead and shows a simple rates screen.
 */
class DccModule : PayAppBaseModule() {

    override val manifest: ModuleManifestInterface = DccManifest()

    var dccWasUsed: Boolean = false

    override fun onModuleEnabled() {
        debug("DCC module enabled")
    }

    override fun onModuleDisabled() {
        debug("DCC module disabled")
    }

    /**
     * Intercept OnCardRead: request a full-screen UI to offer DCC choice.
     */
    override fun onCardRead(transRec: TransRec): ModuleResult {

        debug("DCC onCardRead: cardType=${transRec.cardType} amount=${transRec.tamounts.amount}")

        dccWasUsed = false;
        if (transRec.cardType != "INTERNATIONAL")
            return ModuleResult.Continue

        return showScreen() { tr, modifier, onFinished ->
            DccScreen(
                transRec = tr,
                modifier = modifier,
                onChoice = { useUsd ->

                    if (useUsd) {
                        dccWasUsed = true;
                    }
                    // Persist the choice so the engine/host can see it.
                    tr.hostExtensionData.put("dccCurrency", if (useUsd) "USD" else "AUD")
                    debug("DCC choice: currency=${if (useUsd) "USD" else "AUD"}")
                    onFinished(ModuleResult.Continue)
                },
                onCancel = {
                    debug("DCC cancelled by user")
                    onFinished(ModuleResult.EndCancel)
                }
            )
        }
    }


    override fun onPrint(transRec: TransRec): ModuleResult {
        debug("DCC onPrint: receipt printing for txnType=${transRec.txnType}")

        // Change the receipt if the sale is using the DCC currency.
        if (dccWasUsed)
        {
            debug("DCC printing receipt in DCC currency")
        }
        return ModuleResult.Continue
    }


    @Composable
    override fun FullScreenDisplay(
        transRec: TransRec,
        modifier: Modifier,
        onFinished: (ModuleResult) -> Unit
    ) {
        val custom = pendingFullScreen
        if (custom != null) {
            // one-shot: clear before invoking so we don't loop
            pendingFullScreen = null
            custom(transRec, modifier) { result ->
                useNoUi()
                onFinished(result)
            }
        } else {
            onFinished(ModuleResult.Continue)
        }
    }

}
