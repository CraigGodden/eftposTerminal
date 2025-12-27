package com.linkly.idlescreen.phone.modules.multiacquirer

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.linkly.idlescreen.phone.PayApp.TransRec
import com.linkly.idlescreen.phone.PayApp.plugin.PayAppBasePlugin
import com.linkly.idlescreen.phone.PayApp.plugin.PluginManifestInterface
import com.linkly.idlescreen.phone.PayApp.plugin.PluginResult
import com.linkly.idlescreen.phone.PayApp.plugin.PluginUiLaunchable
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put

class MultiAcquirer : PayAppBasePlugin() {
    override val pluginManifest: PluginManifestInterface = MultiAcquirerManifest()


    private var saCount: Int = 0
    private var allowAnz: Boolean = false

    override fun extractVarsFromConfig() {
        val vars: JsonObject? = currentVars
        if (vars != null) {
            saCount = vars["saCount"]?.jsonPrimitive?.intOrNull ?: saCount
            allowAnz = vars["allowAnz"]?.jsonPrimitive?.booleanOrNull ?: allowAnz
        }
    }

    override fun onAfterPowerUp(): PluginResult {
        Log.d("MultiAcquirer", "onAfterPowerUp: saCount=$saCount allowAnz=$allowAnz")
        addToLauncher(true)
        return PluginResult.Continue
    }

    override fun onTxnStart(transRec: TransRec): PluginResult {
        Log.d("MultiAcquirer", "onTxnStart: amount=${transRec.tamounts.amount}")
        useFullScreenUi()
        return PluginResult.Continue
    }

    override fun onInternationalCardRead(transRec: TransRec): PluginResult {
        Log.d("MultiAcquirer", "onInternationalCardRead")
        usePopupUi()
        return PluginResult.Continue
    }

    override fun onHealthMessageBuild(): Map.Entry<String, JsonObject>? {
        val json = buildJsonObject {
            put("saCount", saCount)
            put("allowAnz", allowAnz)
        }
        return buildHealthEntry(json)
    }

    // Full-screen UI for TxnStart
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

    // Popup for international card read
    @Composable
    override fun GetCardOverlay(
        transRec: TransRec,
        modifier: Modifier,
        onDismissed: () -> Unit
    ) {
        // If you still want a popup composable, implement it here or
        // remove this override to use only FullScreenDisplay.
        onDismissed()
    }

    override val pluginUiLaunchable: PluginUiLaunchable?
        get() = null
}