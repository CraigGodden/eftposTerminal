package com.linkly.idlescreen.phone.modules.multiacquirer

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.linkly.idlescreen.phone.PayApp.TransRec
import com.linkly.idlescreen.phone.modules.multiacquirer.ui.MultiAcquirerFullScreen
import com.linkly.idlescreen.phone.plugin.PayAppBasePlugin
import com.linkly.idlescreen.phone.plugin.PluginManifestInterface
import com.linkly.idlescreen.phone.plugin.PluginResult
import com.linkly.idlescreen.phone.plugin.PluginUiLaunchable
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class MultiAcquirer : PayAppBasePlugin() {
    override val pluginManifest: PluginManifestInterface = MultiAcquirerManifest()

    private var saCount: Int = 0
    private var allowAnz: Boolean = false

    override fun onModuleEnabled() {
        // get vars sent from TMS for our module.
        saCount = getConfigVar("saCount", saCount)
        allowAnz = getConfigVar("allowAnz", allowAnz)

        setConfigVar("saCount", saCount)
        addToLauncher(false)
    }

    override fun onAfterPowerUp(): PluginResult {
        debug("onAfterPowerUp: saCount=$saCount allowAnz=$allowAnz")
        return PluginResult.Continue
    }

    override fun onTxnStart(transRec: TransRec): PluginResult {
        debug("onTxnStart: amount=${'$'}{transRec.tamounts.amount}")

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
        onFinished: (PluginResult) -> Unit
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