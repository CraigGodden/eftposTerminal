package com.linkly.idlescreen.phone.modules.multiacquirer

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.linkly.idlescreen.phone.PayApp.HostExtensionData
import com.linkly.idlescreen.phone.PayApp.PayState
import com.linkly.idlescreen.phone.PayApp.ReceiptContent
import com.linkly.idlescreen.phone.PayApp.ReceiptFontSize
import com.linkly.idlescreen.phone.PayApp.ReceiptLine
import com.linkly.idlescreen.phone.PayApp.TransRec
import com.linkly.idlescreen.phone.PayApp.blankReceiptLink
import com.linkly.idlescreen.phone.modules.multiacquirer.ui.MultiAcquirerFullScreen
import com.linkly.idlescreen.phone.plugin.PayAppBaseModule
import com.linkly.idlescreen.phone.plugin.ModuleManifestInterface
import com.linkly.idlescreen.phone.plugin.ModuleResult
import com.linkly.idlescreen.phone.plugin.PluginUiLaunchable
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class MultiAcquirer : PayAppBaseModule() {
    override val manifest: ModuleManifestInterface = MultiAcquirerManifest()

    private var saCount: Int = 0
    private var allowAnz: Boolean = false

    override fun onModuleEnabled() {
        // get vars sent from TMS for our module.
        saCount = getConfigVar("saCount", saCount)
        allowAnz = getConfigVar("allowAnz", allowAnz)

        setConfigVar("saCount", saCount)
        addToLauncher(false)
    }

    override fun onAfterPowerUp(): ModuleResult {
        debug("onAfterPowerUp: saCount=$saCount allowAnz=$allowAnz")
        return ModuleResult.Continue
    }

    override fun onTxnStart(transRec: TransRec): ModuleResult {
        debug("onTxnStart: amount=${'$'}{transRec.tamounts.amount}")

        // Remove the existing footer and append our custom footer lines.
        transRec.receiptPatch.removeFooter()
        val newFooter = listOf(
            blankReceiptLink(),
            ReceiptLine(ReceiptContent.Text("CUSTOM FOOTER LINE1"), fontSize = ReceiptFontSize.SMALL),
            ReceiptLine(ReceiptContent.Text("CUSTOM FOOTER LINE2"), fontSize = ReceiptFontSize.SMALL)
        )
        transRec.receiptPatch.addAfterFooter(newFooter)

        // Example of setting host extension data to pass info to the host
        val multiNode = buildJsonObject {
            put("enabled", true)
            put("saCount", saCount)
            put("allowAnz", allowAnz)
            put("route", "PRIMARY")
            put("engine", "MultiAcquirerV1")
        }
        transRec.hostExtensionData.put("multiAcquirer", multiNode)
        transRec.hostExtensionData.put("random", 43)

        return showScreen() { tr, modifier, onFinished ->
            MultiAcquirerFullScreen(
                transRec = tr,
                modifier = modifier,
                onFinished = { result -> onFinished(result) }
            )
        }
    }


    override fun onHealthMessageBuild(): Map.Entry<String, JsonObject>? {
        val json = buildJsonObject {
            put("saCount", saCount)
            put("allowAnz", allowAnz)
        }
        return buildHealthEntry(json)
    }

    // Full-screen UI hook used by PayAppScreen when this module has
    // requested full-screen via showScreen()/useFullScreenUi().
    @Composable
    override fun FullScreenDisplay(
        transRec: TransRec,
        modifier: Modifier,
        onFinished: (ModuleResult) -> Unit
    ) {
        MultiAcquirerFullScreen(
            transRec = transRec,
            modifier = modifier,
        ) { result ->
            useNoUi()
            onFinished(result)
        }
    }

    // No custom overlay for MultiAcquirer at the moment; just invoke the
    // continuation immediately.
    @Composable
    override fun GetCardOverlay(
        transRec: TransRec,
        modifier: Modifier,
        onDismissed: () -> Unit
    ) {
        onDismissed()
    }

    override val pluginUiLaunchable: PluginUiLaunchable?
        get() = null

}