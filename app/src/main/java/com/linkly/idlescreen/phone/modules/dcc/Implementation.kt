package com.linkly.idlescreen.phone.modules.dcc

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.linkly.idlescreen.phone.PayApp.PayState
import com.linkly.idlescreen.phone.PayApp.ReceiptContent
import com.linkly.idlescreen.phone.PayApp.ReceiptFontSize
import com.linkly.idlescreen.phone.PayApp.ReceiptLine
import com.linkly.idlescreen.phone.PayApp.TransRec
import com.linkly.idlescreen.phone.modules.dcc.ui.DccScreen
import com.linkly.idlescreen.phone.plugin.BaseModule
import com.linkly.idlescreen.phone.plugin.ModuleManifestInterface
import com.linkly.idlescreen.phone.plugin.ModuleResult
import com.linkly.idlescreen.phone.plugin.PluginManager
import kotlinx.serialization.json.JsonObject
import java.text.NumberFormat
import java.util.Locale


class DccModule : BaseModule() {

    override val manifest: ModuleManifestInterface = DccManifest()

    var dccWasUsed: Boolean = false
    var dccAmount: Double = 0.0

    override fun onModuleEnabled() {
        debug("DCC module enabled")
    }
    override fun onModuleDisabled() {
        debug("DCC module disabled")
    }

    override fun onCardRead(transRec: TransRec): ModuleResult {

        debug("DCC onCardRead: cardType=${transRec.cardType} amount=${transRec.tamounts.amount}")

        dccWasUsed = false;
        if (transRec.cardType != "INTERNATIONAL")
            return ModuleResult.Continue


        // Show a getting rates screen --> no block
        // Get rates from Orbit --> block
        // Show the Rate select screen --> block
        showScreen(asDialog = false, blocked = false ) { modifier, onFinished ->
            DccScreen(
                transRec = transRec,
                modifier = modifier,
                onChoice = { useUsd ->

                    if (useUsd) {

                        // signal to the PayApp to use US EMV tags if chio.
                  //      tr.FixForeignCardForDCC()
                   //     PluginManager.payCfg

                        transRec.requestedNextState = PayState.PROCESSING;
                        dccWasUsed = true;
                        dccAmount = transRec.tamounts.amount * 0.65 // mock conversion rate
                    }
                    // Persist the choice so the engine/host can see it.
                    transRec.hostExtensionData.put("dccCurrency", if (useUsd) "USD" else "AUD")
                    debug("DCC choice: currency=${if (useUsd) "USD" else "AUD"}")
                    onFinished(true)
                },
                onCancel = {
                    debug("DCC cancelled by user")
                    onFinished(true)
                }
            )
        }
        return ModuleResult.Continue
    }


    override fun onPrint(transRec: TransRec): ModuleResult {
        debug("DCC onPrint: receipt printing for txnType=${transRec.txnType}")

        // Change the receipt if the sale is using the DCC currency.
        if (dccWasUsed) {
            // Format the DCC amount as a USD currency string.
            val usdFormatter = NumberFormat.getCurrencyInstance(Locale.US)
            val usdText = usdFormatter.format(dccAmount / 100.0)

            transRec.receiptPatch.replaceAmounts(
                listOf(
                    // build a USD amount line using the actual dccAmount value
                    ReceiptLine(
                        ReceiptContent.Text("DCC Amount: $usdText"),
                        fontSize = ReceiptFontSize.LARGE
                    )
                )
            )
            debug("DCC printing receipt in DCC currency: $usdText")
        }
        return ModuleResult.Continue
    }

}
