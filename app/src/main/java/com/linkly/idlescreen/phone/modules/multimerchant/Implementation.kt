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
import com.linkly.idlescreen.phone.plugin.ModuleManifestInterface
import com.linkly.idlescreen.phone.plugin.ModuleResult
import com.linkly.idlescreen.phone.plugin.PayAppBaseModule

class MultiMerchantModule : PayAppBaseModule() {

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
            ),
            removeOnExit = true
        )

        return showScreen { tr: TransRec, modifier: Modifier, onFinished: (ModuleResult) -> Unit ->
            MultiMerchantScreen(
                transRec = tr,
                modifier = modifier,
                onMerchantSelected = { index ->
                    // Persist merchant choice so the core or host can see it.
                    tr.hostExtensionData.put("merchantIndex", index)
                    debug("MultiMerchant selected merchant index=$index")

                    tr.receiptPatch.addAfterHeaderMerchant(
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
    }

    // Without this, screens won't draw due to the current PayAppBaseModule
    // usage pattern; keep the boilerplate FullScreenDisplay override.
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
}
