package com.linkly.idlescreen.phone.modules.multiacquirer

import android.util.Log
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
        // Request a full-screen UI for this event using the helper.
        // Under the hood this just sets the same flag PayAppScreen already uses,
        // and our composable is invoked via FullScreenDisplay.
        return showScreen(fullScreen = true) { tr, modifier, onFinished ->
            MultiAcquirerFullScreen(
                transRec = tr,
                modifier = modifier,
            ) { result ->
                onFinished(result)
            }
        }
    }

    override fun onHealthMessageBuild(): Map.Entry<String, JsonObject>? {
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
        onFinished: (PluginResult) -> Unit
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
            onFinished(PluginResult.Continue)
        }
    }

    @Composable
    override fun GetCardOverlay(
        transRec: TransRec,
        modifier: Modifier,
        onDismissed: () -> Unit
    ) {
        val popup = pendingPopup
        if (popup != null) {
            pendingPopup = null
            popup(transRec, modifier) {
                useNoUi()
                onDismissed()
            }
        } else {
            onDismissed()
        }
    }

    override val pluginUiLaunchable: PluginUiLaunchable?
        get() = null




}