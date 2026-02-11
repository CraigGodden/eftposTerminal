package com.linkly.idlescreen.phone.modules.purchase


import com.linkly.companion.api.TransactionResponse
import com.linkly.idlescreen.phone.PayApp.TransRec
import com.linkly.idlescreen.phone.app.Action
import com.linkly.idlescreen.phone.plugin.ModuleManifestInterface
import com.linkly.idlescreen.phone.plugin.ModuleResult
import com.linkly.idlescreen.phone.modules.purchase.ui.PurchaseAmountScreen
import com.linkly.idlescreen.phone.plugin.BaseModule
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.put

class Purchase : BaseModule() {

    override val manifest: ModuleManifestInterface = PurchaseManifest()

    override fun onModuleEnabled() {
        // No-op for now; could set up badges later.
     //   addToLaunchBar(true)




    }

    override fun onModuleDisabled() {
    }

    /**
     * Inspect the outgoing MPOS2 JSON. If we decide to tweak it, return a new
     * JsonObject and set changed=true; otherwise, return the original and
     * changed=false so the engine can ignore it.
     */
    override fun onMPOS2TransactionResponse(transactionResponse: TransactionResponse) {

      //  debug("Purchase.onMpos2Response: $mpos2")

//        val amountFromMpos = mpos2["amountCents"]?.jsonPrimitive?.intOrNull
//        if (amountFromMpos != null) {
//            debug("Purchase module saw Mpos2 amountCents=$amountFromMpos")
//        }
//
//        // For now we just observe; no modification.
//        return mpos2 to false
    }

    private var repeat_sale  = false

    override fun onPayAppReturn(transRec: TransRec) {

         // if ( re-display purchase screen on return from PayApp,)
        //    re-draw the purchase screen for 20 seconds

        // test. to allow a Module like Split Bill to keep going.

        debug("Purchase.onAppReturn")

        if (!repeat_sale) return

        debug("Purchase.onAppReturn: repeating sale")
        repeat_sale = false;
        val mpos2 = buildJsonObject {
            put("txnType", "PURCHASE")
            put("amountCents", 9988)
        }
        doMPOS2Request(mpos2)

    }


    override fun onLaunchScreen(action: Action) {
        when(action.reason) {
            manifest.launchableScreens[0].id -> {
                launchScreen { modifier, onExit ->
                            PurchaseAmountScreen(
                                modifier = modifier,
                                onFinished = { result, amountCents, txnType ->
                                    when (result) {
                                        ModuleResult.Continue -> {

                                            val mpos2 = buildJsonObject {
                                                put("txnType", txnType)
                                                put("amountCents", amountCents)
                                            }

                                            // Hand the request off to Idle/PayApp. Do NOT immediately
                                            // call onExit() here; let PayApp take over the UI.
                                            doMPOS2Request(mpos2)

                                            debug("Launchable Purchase completed: type=$txnType amountCents=$amountCents")

                                            // Early-return so we do not fall through to onExit().
                                            return@PurchaseAmountScreen
                                        }
                                        ModuleResult.EndCancel -> {
                                            debug("Launchable Purchase cancelled by user (type=$txnType)")
                                        }
                                        else -> {
                                            debug("Launchable Purchase finished with result=$result type=$txnType amountCents=$amountCents")
                                        }
                                    }
                                    // Only exit the launchable UI when the transaction was not
                                    // handed off to PayApp (e.g. cancelled or error).
                                    onExit(true)
                                }
                            )
                }
            }
        }
    }

}
