package com.linkly.idlescreen.phone.modules.testmodule

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.linkly.idlescreen.phone.PayApp.PayState
import com.linkly.idlescreen.phone.PayApp.TransRec
import com.linkly.idlescreen.phone.plugin.GetCardButton
import com.linkly.idlescreen.phone.plugin.PayAppBasePlugin
import com.linkly.idlescreen.phone.plugin.PluginManager.addGetCardButton
import com.linkly.idlescreen.phone.plugin.PluginManifestInterface
import com.linkly.idlescreen.phone.plugin.PluginResult
import com.linkly.idlescreen.phone.plugin.PluginUiLaunchable
import com.linkly.idlescreen.phone.modules.testmodule.ui.TestModuleAppUi
import com.linkly.idlescreen.phone.modules.testmodule.ui.TestModuleFullScreen
import com.linkly.idlescreen.phone.modules.testmodule.ui.TestModuleFullScreen2
import com.linkly.idlescreen.phone.modules.testmodule.ui.TestModuleGetCardOverlay
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class TestModule : PayAppBasePlugin() {

    override val pluginManifest: PluginManifestInterface = TestModuleManifest()

    // Example of module-specific vars
    private var internationalCardReadCount: Int = 0

    fun updateInternationalCardBadge() {
        val key = "intlCards"
        val icon = "icons/pay.png"
        val text = "Intl cards: $internationalCardReadCount"
        updateStatusBarBadge(key, icon, text)
    }
    fun testScreen(wechat: Boolean= false): PluginResult {
        return showScreen(fullScreen = true) { tr, modifier, onFinished ->
            TestModuleFullScreen(
                transRec = tr,
                modifier = modifier,
                internationalCardReadCount = internationalCardReadCount,
                wechat = wechat,
                onFinished = { result -> onFinished(result) }
            )
        }
    }


    override fun onModuleEnabled() {
        internationalCardReadCount = getConfigVar("internationalCardReadCount", 0)
        addToLauncher(allowLaunch)
        addGetCardButton(GetCardButton(label = "WeChat", cardType = "WeChat"))
        addGetCardButton(GetCardButton(label = "International Card", cardType = "INTERNATIONAL"))

        addToSystemBar(
            appId = pluginManifest.pluginId,
            label = "TestModule",
            icon = "icons/pay.png",
            hint = "Hello from TestModule"
        )
        updateInternationalCardBadge()
    }

    override fun onModuleDisabled() {
        removeStatusBarBadge("intlCards")
        removeGetCardButton(cardType = "WeChat")
        removeGetCardButton(cardType = "INTERNATIONAL")
    }
    override fun onAfterPowerUp(): PluginResult {
        debug("onAfterPowerUp: currentVars=$currentVars")
        // Use composable-based showScreen helper for power-up
        return showScreen(fullScreen = true) { tr, modifier, onFinished ->
            TestModuleFullScreen2(
                transRec = tr,
                modifier = modifier,
                internationalCardReadCount = internationalCardReadCount,
                wechat = false,
                onFinished = { result -> onFinished(result) }
            )
        }
    }

    override fun onAfterNewConfig(config: JsonObject): PluginResult {
        debug("onAfterNewConfig: currentVars=$currentVars")
        return PluginResult.Continue
    }

    override fun onTxnStart(transRec: TransRec): PluginResult {
        debug("onTxnStart: instance=${System.identityHashCode(this)} currentVars=$currentVars")
        updatePosDialog("checking Stuff")
        // Use composable-based showScreen helper for txn start
        return showScreen(fullScreen = true) { tr, modifier, onFinished ->
            TestModuleFullScreen(
                transRec = tr,
                modifier = modifier,
                internationalCardReadCount = internationalCardReadCount,
                wechat = false,
                onFinished = { result -> onFinished(result) }
            )
        }
    }

    override fun onCardRead(transRec: TransRec): PluginResult {
        debug("onCardRead CardType = ${transRec.cardType}")

        if (transRec.cardType == "INTERNATIONAL") {
            internationalCardReadCount++
            Log.d("TestModule", "onCardRead: internationalCardReadCount=$internationalCardReadCount")
            setConfigVar("internationalCardReadCount", internationalCardReadCount)
            updateInternationalCardBadge()
            transRec.requestedNextState = PayState.RESULT
            return PluginResult.Continue

        }
        if (transRec.cardType == "WeChat") {
            return testScreen(true);
        } else {
            return testScreen(false);

        }
    }

    override fun onSelectAccount(transRec: TransRec): PluginResult {
        debug( "onSelectAccount called")
        return testScreen()
    }

    override fun onPinEntry(transRec: TransRec): PluginResult {
        debug( "onPinEntry called")
        return testScreen()
    }

    override fun onProcessing(transRec: TransRec): PluginResult {
        debug( "onProcessing called")
        return testScreen()
    }

    override fun onTxnComplete(transRec: TransRec): PluginResult {
        debug("onTxnComplete called")
        return testScreen()
    }

    override fun onHealthMessageBuild(): Map.Entry<String, JsonObject>? {
        val json = buildJsonObject {
            put("someCounter", internationalCardReadCount)
            put("address", "43 Great St")
        }
        return buildHealthEntry(json)
    }



    // ---- Without these, it won't show in the demo system.......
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

    // Launchable UI from AppLauncher/LaunchBar
    override val pluginUiLaunchable: PluginUiLaunchable?
        get() = object : PluginUiLaunchable {
            @Composable
            override fun Content(onExit: () -> Unit) {
                TestModuleAppUi(onExit = onExit)
            }
        }
}
