package com.linkly.idlescreen.phone.modules.multiacquirer

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.linkly.idlescreen.phone.PayApp.HostExtensionData
import com.linkly.idlescreen.phone.PayApp.PayState
import com.linkly.idlescreen.phone.PayApp.ReceiptAlign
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

    override fun onPowerUp(): ModuleResult {
        debug("onAfterPowerUp: saCount=$saCount allowAnz=$allowAnz")
        return ModuleResult.Continue
    }

    override fun onHostMessageSend(transRec: TransRec): ModuleResult {

        // Not a standard card, so dont try for New engine.
        if (!transRec.standardCard) {
            return ModuleResult.Continue
        }

        // Is the Primary Acquirer down???
        val primaryDown: Boolean = kotlin.random.Random.nextFloat() < 0.3f

        if (primaryDown) {
            // Remove the existing footer and append our custom footer lines.
            transRec.receiptPatch.removeFooter()
            val newFooter = listOf(
                blankReceiptLink(),
                ReceiptLine(ReceiptContent.Text("FOOTER FROM MACQ"), fontSize = ReceiptFontSize.SMALL),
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
                    onFinished = { result, selectedName ->
                        // Add the Acquirer Name before Card
                        val aline =
                            ReceiptLine(ReceiptContent.Text(selectedName ?: ""), fontSize = ReceiptFontSize.MEDIUM)
                        transRec.receiptPatch.addBeforeCardSection(aline)
                        onFinished(result)
                    }
                )
            }
        }
        return ModuleResult.Continue
    }

    override fun onHealthMessage(): Map.Entry<String, JsonObject>? {
        val json = buildJsonObject {
            put("saCount", saCount)
            put("allowAnz", allowAnz)
        }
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


    override val pluginUiLaunchable: PluginUiLaunchable?
        get() = null

}