package com.linkly.idlescreen.phone.modules.AliPay

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.linkly.idlescreen.phone.PayApp.ReceiptAlign
import com.linkly.idlescreen.phone.PayApp.ReceiptContent
import com.linkly.idlescreen.phone.PayApp.ReceiptFontSize
import com.linkly.idlescreen.phone.PayApp.ReceiptLine
import com.linkly.idlescreen.phone.PayApp.TransRec
import com.linkly.idlescreen.phone.modules.AliPay.ui.AliPayFullScreen
import com.linkly.idlescreen.phone.plugin.PayAppBaseModule
import com.linkly.idlescreen.phone.plugin.ModuleManifestInterface
import com.linkly.idlescreen.phone.plugin.ModuleResult
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject

class AliPay : PayAppBaseModule() {
    override val manifest: ModuleManifestInterface = AliPayManifest()

    val aliPayCardType = "AliPay"

    override fun onModuleEnabled() {
        addCardLogo( icon = "icons/cards/alipay.png"  )
    }

    override fun onModuleDisabled() {

    }

    override fun onPowerUp(): ModuleResult {
        return ModuleResult.Continue
    }

    override fun onTxnStart(transRec: TransRec): ModuleResult {

        if (transRec.txnType == "PURCHASE") {
            addGetCardButton(
                label = "AliPay",
                icon = "icons/alipay",
                cardType = aliPayCardType
            )
        } else {
            removeGetCardButton(aliPayCardType)
        }
        return ModuleResult.Continue
    }

    override fun onCardRead(transRec: TransRec): ModuleResult {
        if (transRec.cardType == aliPayCardType) {

            debug("AliPay onCardRead: cardType=${'$'}{transRec.cardType} amount=${'$'}{transRec.tamounts.amount}")

            // Change Receipt to be AliPay specific
            transRec.receiptPatch.replaceCardData(
                listOf(
                    ReceiptLine(
                        ReceiptContent.Text("AliPay"),
                        fontSize = ReceiptFontSize.MEDIUM,
                        align = ReceiptAlign.CENTER
                    ),
                    ReceiptLine(
                        ReceiptContent.Text("CustomerId"), fontSize = ReceiptFontSize.MEDIUM,
                        align = ReceiptAlign.CENTER
                    )
                )
            )


            transRec.cardEntryMode = "QR";
            transRec.standardCard = false;
            showScreen { rec, modifier, onFinished ->
                AliPayFullScreen(rec, modifier) { result: ModuleResult ->
                    useNoUi()
                    onFinished(result)
                }
            }

        }
        return ModuleResult.Continue
    }


    override fun onHealthMessage(): Map.Entry<String, JsonObject>? {
        val json = buildJsonObject { }
        return buildHealthEntry(json)
    }

    @Composable
    override fun FullScreenDisplay(
        transRec: TransRec,
        modifier: Modifier,
        onFinished: (ModuleResult) -> Unit
    ) {
        val custom = pendingFullScreen
        if (custom != null) {
            pendingFullScreen = null
            custom(transRec, modifier) { result ->
                useNoUi()
                onFinished(result)
            }
        } else {
            onFinished(ModuleResult.Continue)
        }
    }

    // No launcher UI for AliPay at the moment.
}