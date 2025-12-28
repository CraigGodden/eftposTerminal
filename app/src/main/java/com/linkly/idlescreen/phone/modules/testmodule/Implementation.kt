package com.linkly.idlescreen.phone.modules.testmodule

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.linkly.idlescreen.phone.PayApp.PayState
import com.linkly.idlescreen.phone.PayApp.TransRec
import com.linkly.idlescreen.phone.PayApp.plugin.GetCardButton
import com.linkly.idlescreen.phone.PayApp.plugin.PayAppBasePlugin
import com.linkly.idlescreen.phone.PayApp.plugin.PluginManager.addGetCardButton
import com.linkly.idlescreen.phone.PayApp.plugin.PluginManager.removeGetCardButton
import com.linkly.idlescreen.phone.PayApp.plugin.PluginManifestInterface
import com.linkly.idlescreen.phone.PayApp.plugin.PluginResult
import com.linkly.idlescreen.phone.PayApp.plugin.PluginUiLaunchable
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class TestModule : PayAppBasePlugin() {

    init {
        Log.d("TestModule", "constructed instance=${System.identityHashCode(this)}")
    }

    override val pluginManifest: PluginManifestInterface = TestModuleManifest()

    // Example of module-specific vars
    private var internationalCardReadCount: Int = 0

    fun updateInternationalCardBadge() {
        val key = "intlCards"
        val icon = "icons/pay.png"
        val text = "Intl cards: $internationalCardReadCount"
        updateStatusBarBadge(key, icon, text)
    }


    override fun extractVarsFromConfig() {
        val vars: JsonObject? = currentVars
        Log.d(
            "TestModule",
            "extractVarsFromConfig: instance=${System.identityHashCode(this)} vars=$vars"
        )
        if (vars != null) {
            internationalCardReadCount =
                vars["internationalCardReadCount"]?.toString()?.toIntOrNull() ?: 0
        }

        updateInternationalCardBadge()
    }

    override fun onAfterPowerUp(): PluginResult {
        Log.d("TestModule", "onAfterPowerUp: currentVars=$currentVars")
        // Ensure we are launchable by default for demo
        addToLauncher(allowLaunch)

        // Clear any old TestModule buttons then register fresh ones
        removeGetCardButton(cardType = "WeChat")
        removeGetCardButton(cardType = "INTERNATIONAL")
        addGetCardButton(GetCardButton(label = "WeChat", cardType = "WeChat"))
        addGetCardButton(GetCardButton(label = "International Card", cardType = "INTERNATIONAL"))

        addToSystemBar(
            appId = pluginManifest.pluginId,
            label = "TestModule",
            icon = "icons/pay.png",
            hint = "Hello from TestModule"
        )

        // display a screen on power up....
       useFullScreenUi()
     //   usePopupUi()

        return PluginResult.Continue
    }

    override fun onAfterNewConfig(): PluginResult {
        Log.d("TestModule", "onAfterNewConfig: currentVars=$currentVars")
        return PluginResult.Continue
    }
    
    override fun onTxnStart(transRec: TransRec): PluginResult {

        Log.d("TestModule", "onTxnStart: instance=${System.identityHashCode(this)} currentVars=$currentVars" )
        useFullScreenUi()
        return PluginResult.Continue
    }

    override fun onCardRead(transRec: TransRec): PluginResult {
        Log.d("TestModule", "onCardRead CardType = ${transRec.cardType}")

        if (transRec.cardType == "INTERNATIONAL") {
            internationalCardReadCount++
            Log.d("TestModule", "onCardRead: internationalCardReadCount=$internationalCardReadCount")
            updateStoredVar("internationalCardReadCount", internationalCardReadCount)
            updateInternationalCardBadge()
            transRec.requestedNextState = PayState.RESULT
            return PluginResult.Continue

        }
        if (transRec.cardType == "WeChat") {
            useFullScreenUi()
        }
        else
           usePopupUi()
     //  usePopupUi()
        return PluginResult.Continue
    }

    override fun onSelectAccount(transRec: TransRec): PluginResult {
        // ...existing code...
        Log.d("TestModule", "onSelectAccount called")
        useFullScreenUi()
        return PluginResult.Continue
    }

    override fun onPinEntry(transRec: TransRec): PluginResult {
        Log.d("TestModule", "onPinEntry called")
        useFullScreenUi()
        return PluginResult.Continue
    }

    override fun onProcessing(transRec: TransRec): PluginResult {
        Log.d("TestModule", "onProcessing called")
        // Example: ask PayApp to go straight to RESULT after processing
        // instead of whatever the default next state would be.

        useFullScreenUi()
        return PluginResult.Continue
    }

    override fun onTxnComplete(transRec: TransRec): PluginResult {
        Log.d("TestModule", "onTxnComplete called")
        usePopupUi()
        return PluginResult.Continue
    }

    override fun onHealthMessageBuild(): Map.Entry<String, JsonObject>? {
        val json = buildJsonObject {
            put("someCounter", internationalCardReadCount)
            put("address", "43 Great St")
        }
        return buildHealthEntry(json)
    }

    // --- UI hooks for PayApp events
    @Composable
    override fun FullScreenDisplay(
        transRec: TransRec,
        modifier: Modifier,
        onFinished: (PluginResult) -> Unit
    ) {
        TestModuleFullScreen(
            transRec = transRec,
            modifier = modifier,
            internationalCardReadCount = internationalCardReadCount,
            wechat = transRec.cardType == "WeChat",
            onFinished = { result ->
                // Clear our UI intent so we don't keep grabbing the screen,
                // then propagate the result back to PayAppScreen. If the
                // result is Continue, PayAppScreen will advance off GET_CARD.
                useNoUi()
                onFinished(result)
            }
        )
    }

    @Composable
    override fun GetCardOverlay(
        transRec: TransRec,
        modifier: Modifier,
        onDismissed: () -> Unit
    ) {
        TestModuleGetCardOverlay(
            transRec = transRec,
            modifier = modifier,
            internationalCardReadCount = internationalCardReadCount,
            onDismissed = {
                useNoUi()
                onDismissed()
            }
        )
    }

    // Launchable UI from AppLauncher/LaunchBar
    override val pluginUiLaunchable: PluginUiLaunchable?
        get() = object : PluginUiLaunchable {
            @Composable
            override fun Content(onExit: () -> Unit) {
                TestModuleAppUi(onExit = onExit)
            }
        }
}
