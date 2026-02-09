package com.linkly.idlescreen.phone.modules.multimerchant

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.linkly.idlescreen.phone.PayApp.ReceiptAlign
import com.linkly.idlescreen.phone.PayApp.ReceiptContent
import com.linkly.idlescreen.phone.PayApp.ReceiptFontSize
import com.linkly.idlescreen.phone.PayApp.ReceiptLine
import com.linkly.idlescreen.phone.PayApp.TransRec
import com.linkly.idlescreen.phone.app.RenderNode
import com.linkly.idlescreen.phone.app.RenderTextConfig
import com.linkly.idlescreen.phone.app.RenderType
import com.linkly.idlescreen.phone.modules.multimerchant.ui.MultiMerchantScreen
import com.linkly.idlescreen.phone.plugin.BaseModule
import com.linkly.idlescreen.phone.plugin.ModuleManifestInterface
import com.linkly.idlescreen.phone.plugin.ModuleResult
import com.linkly.idlescreen.phone.plugin.PayAppBaseModule

class MultiMerchantModule : BaseModule() {

    override val manifest: ModuleManifestInterface = MultiMerchantManifest()

    override fun onModuleEnabled() {
    }

    override fun onModuleDisabled() {
    }

    /**
     * OnTxnStart: show the MultiMerchant screen to choose a merchant.
     * Selecting a merchant ends the screen; the choice is stored on TransRec
     * (for now in hostExtensionData under "merchantIndex").
     */
    override fun onTxnStart(transRec: TransRec): ModuleResult {

        debug("MultiMerchant onTxnStart")

        addSecondaryScreen(
            node = RenderNode(
                type = RenderType.TEXT,
                textConfig = RenderTextConfig(
                    text = "Waiting For Merchant Selection",
                    textStyleRef = "header1",
                )
            )
        )

        showScreen {  modifier: Modifier, onFinished: (ModuleResult) -> Unit ->
            MultiMerchantScreen(
                transRec = transRec,
                modifier = modifier,
                onMerchantSelected = { index ->
                    // Persist merchant choice so the core or host can see it.
                    transRec.hostExtensionData.put("merchantIndex", index)
                    debug("MultiMerchant selected merchant index=$index")

                    transRec.receiptPatch.addAfterHeaderMerchant(
                        listOf(
                            ReceiptLine(
                                content = ReceiptContent.Text("Merchant $index"),
                                fontSize = ReceiptFontSize.LARGE,
                                align = ReceiptAlign.CENTER
                            )
                        )
                    )

                    removeSecondaryScreen()
                    onFinished(ModuleResult.Continue)
                },
                onCancel = {
                    debug("MultiMerchant selection cancelled")
                    onFinished(ModuleResult.EndCancel)
                }
            )
        }
        return ModuleResult.Continue
    }


}
