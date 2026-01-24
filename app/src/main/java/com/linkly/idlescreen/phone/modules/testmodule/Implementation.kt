package com.linkly.idlescreen.phone.modules.testmodule

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.linkly.idlescreen.phone.PayApp.TransRec
import com.linkly.idlescreen.phone.app.ImageContentScale
import com.linkly.idlescreen.phone.app.RenderNode
import com.linkly.idlescreen.phone.app.RenderType
import com.linkly.idlescreen.phone.app.WidgetSection
import com.linkly.idlescreen.phone.plugin.GetCardButton
import com.linkly.idlescreen.phone.plugin.PayAppBaseModule
import com.linkly.idlescreen.phone.plugin.PluginManager.addGetCardButton
import com.linkly.idlescreen.phone.plugin.ModuleManifestInterface
import com.linkly.idlescreen.phone.plugin.ModuleResult
import com.linkly.idlescreen.phone.plugin.PluginUiLaunchable
import com.linkly.idlescreen.phone.modules.testmodule.ui.TestModuleAppUi
import com.linkly.idlescreen.phone.modules.testmodule.ui.TestModuleFullScreen
import com.linkly.idlescreen.phone.modules.testmodule.ui.TestModulePowerUpScreen
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class TestModule : PayAppBaseModule() {

    override val manifest: ModuleManifestInterface = TestModuleManifest()

    // Example of module-specific vars
    private var internationalCardReadCount: Int = 0

    fun updateInternationalCardBadge() {
        val key = "intlCards"
        val icon = "icons/pay-48.png"
        val text = "Intl cards: $internationalCardReadCount"
        updateStatusBarBadge(key, icon, text)
        val key2 = "intlCards2"
        updateStatusBarBadge(key2, icon, text)
    }
    fun testScreen(wechat: Boolean= false): ModuleResult {



        return showScreen() { tr, modifier, onFinished ->
            TestModuleFullScreen(
                transRec = tr,
                modifier = modifier,
                internationalCardReadCount = internationalCardReadCount,
                wechat = wechat,
                onFinished = { result -> onFinished(result) }
            )
        }
    }

    fun BannerWidget()
    {
        val widgetRender = RenderNode(
            type = RenderType.CARD,

            header = RenderNode(
                type = RenderType.ROW,
                children = listOf(
                    RenderNode(
                        type = RenderType.IMAGE,
                        file = "icons/anzwl.png",
                        // Use the new layout hints to render this as a wide banner
                        widthMode = "BANNER",
                        heightDp = 70,
                        shape = "ROUNDED",
                        contentScale = ImageContentScale.FILL_WIDTH
                    )
                )
            )
        )

        updateWidget(
            widgetAppId = "banner",
            newRender = widgetRender,
            spanColumns = 2,
            section = WidgetSection.SYSTEM_BAR,
           // section = WidgetSection.BOTTOM,
                pinToTop = true,
           // pinToBottom = true,

             backgroundColor = "#00000000",
         //   backgroundColor = "#FFFFFF",
            showBorder = false
        )
    }


    fun cardsWidget()
    {

        val card_size = "SMALL"

        val widgetRender = RenderNode(
            type = RenderType.CARD,

            header = RenderNode(
                type = RenderType.ROW,
                children = listOf(
//                    RenderNode(
//                        type = RenderType.IMAGE,
//                        file = "icons/anzwl.png",
//                        // Use the new layout hints to render this as a wide banner
//                        widthMode = "BANNER",
//                     //   heightDp = 100,
//                        shape = "ROUNDED",
//                        contentScale = "FILL_WIDTH"
//                    )
                )
            ),
            rows = listOf(
                RenderNode(
                    type = RenderType.FLOWROW,
                    children = listOf(
                        RenderNode(
                            type = RenderType.IMAGE,
                            file = "icons/cards/visa.png",
                            size = card_size,
                            shape = "ROUNDED",
                            contentScale = ImageContentScale.FIT
                        ),
                        RenderNode(type = RenderType.IMAGE, file = "icons/cards/amex.png", size = card_size, shape = "ROUNDED", contentScale = ImageContentScale.FIT, ),
                        RenderNode(
                            type = RenderType.IMAGE,
                            file = "icons/cards/mastercard.png",
                            size = card_size,
                            shape = "ROUNDED",
                            contentScale = ImageContentScale.FIT,
                        ),
                        RenderNode(
                            type = RenderType.IMAGE,
                            file = "icons/cards/jcb.png",
                            size = card_size,
                            shape = "ROUNDED",
                            contentScale = ImageContentScale.FIT,
                        ),
                        RenderNode(
                            type = RenderType.IMAGE,
                            file = "icons/cards/applepay.png",
                            size = card_size,
                            shape = "ROUNDED",
                            contentScale = ImageContentScale.FIT,
                        ),
                        RenderNode(type = RenderType.IMAGE, file = "icons/cards/jcb.png", size = card_size, shape = "ROUNDED", contentScale = ImageContentScale.FIT, ),
//                        RenderNode(type = RenderType.IMAGE, file = "icons/cards/paypal.png", size = "SMALL", shape = "ROUNDED", contentScale = "FIT", ),
                        RenderNode(type = RenderType.IMAGE, file = "icons/cards/eftpos.png", size = card_size, shape = "ROUNDED", contentScale = ImageContentScale.FIT, ),
                        RenderNode(type = RenderType.IMAGE, file = "icons/cards/alipay.png", size = card_size, shape = "ROUNDED", contentScale = ImageContentScale.FIT ),
                        RenderNode(type = RenderType.IMAGE, file = "icons/cards/diners.png", size = card_size, shape = "ROUNDED", contentScale = ImageContentScale.FIT, ),
     //                   RenderNode(type = RenderType.IMAGE, file = "icons/cards/bitcoin.png", size = card_size, shape = "ROUNDED", contentScale = "FIT", ),
      //                  RenderNode(type = RenderType.IMAGE, file = "icons/cards/googlepay.png", size = card_size, shape = "ROUNDED", contentScale = "FIT", ),



                        )
                )
            )
        )

        updateWidget(
            widgetAppId = "cards",
            newRender = widgetRender,
//            onClick = Action(
//                type = ActionType.LAUNCH_APP,
//                appId = manifest.moduleId
//            ),
            spanColumns = 2,
           // section = WidgetSection.SYSTEM_BAR,
           section = WidgetSection.BOTTOM,
       //    pinToTop = true,
            pinToBottom = true,

           // backgroundColor = "#00000000",
            backgroundColor = "#FFFFFF",
            showBorder = false
        )
    }



    override fun onModuleEnabled() {
        internationalCardReadCount = getConfigVar("internationalCardReadCount", 0)
        addToLauncher(true)
        addGetCardButton(GetCardButton(label = "International Card", cardType = "INTERNATIONAL"))

//        addToSystemBar(id = "PosStatus", label = "TestModule",  icon = "icons/pay.png",  hint = "Hello from TestModule"   )
        updateInternationalCardBadge()
    //    cardsWidget();
      //  BannerWidget()

        // Also expose TestModule on the bottom launch bar
        setLaunchBarEntryEnabled(
            id = manifest.moduleId,
            label = manifest.launchName,
            icon = manifest.launchIcon,
            enabled = true
        )

      //  updateSprites("cardsSpriteSet", "icons/ant.gif", 40)
      //  updateSprites("bricks", "icons/redbrick.png", 5)

//        updateSprites("cardsSpriteSet", "icons/ant.gif", internationalCardReadCount)
    }

    override fun onModuleDisabled() {
        removeStatusBarBadge("intlCards")
        // remove launch bar entry when disabled
        setLaunchBarEntryEnabled(
            id = manifest.moduleId,
            label = manifest.launchName,
            icon = manifest.launchIcon,
            enabled = false
        )
        removeGetCardButton(cardType = "INTERNATIONAL")
    }
    override fun onPowerUp(): ModuleResult {
        debug("onAfterPowerUp: currentVars=$currentVars")
        // Use composable-based showScreen helper for power-up
        return showScreen() { tr, modifier, onFinished ->
            TestModulePowerUpScreen(
                transRec = tr,
                modifier = modifier,
                onFinished = { result -> onFinished(result) }
            )
        }
    }

    override fun onNewConfiguration(config: JsonObject): ModuleResult {
        debug("onNewConfig: currentVars=$currentVars")
        return ModuleResult.Continue
    }

    override fun onSystemReady(): ModuleResult {
        debug("onSystemReady: currentVars=$currentVars")

        val at = System.currentTimeMillis() + 1 * 20_000L
        scheduleOneShotTimer(
            id = "example-one-shot",
            atEpochMillis = at
        )
        debug("Scheduled one-shot timer 'example-one-shot' at $at")

        scheduleIntervalTimer(
            id = "example-heartbeat",
            intervalMs = 40_000L
        )
        debug("Scheduled interval timer 'example-heartbeat' every 40s")

        return ModuleResult.Continue
    }

    override fun onTxnRatingEnd(transRec: TransRec): ModuleResult {
        debug("onTxnRatingEnd: currentVars=$currentVars")
        return ModuleResult.Continue
    }
    override fun onTimedEvent(id: String): ModuleResult {
        return when (id) {
            "example-heartbeat" -> {
                debug("example-heartbeat fired")
                ModuleResult.Continue
            }
            "example-one-shot" -> {
                debug("example-one-shot fired")
                // Re-schedule example-one-shot 20s later if desired
                val next = System.currentTimeMillis() + 1 * 20_000L
                scheduleOneShotTimer("example-one-shot", next)
                ModuleResult.Continue
            }
            else -> ModuleResult.Continue
        }
    }
    override fun onClientDisconnect(): ModuleResult {
        removeFromSystemBar(id = "PosStatus" )
        return ModuleResult.Continue
    }
    override fun onClientConnect(): ModuleResult {
        addToSystemBar(id = "PosStatus", icon = "icons/pay-48.png" )
        return ModuleResult.Continue
    }

    override fun onTxn(mpos2Request: Any): ModuleResult {
        debug("onTxn: instance=${System.identityHashCode(this)} currentVars=$currentVars")
        return ModuleResult.Continue
    }
    override fun onTxnStart(transRec: TransRec): ModuleResult {
        debug("onTxnStart: instance=${System.identityHashCode(this)} currentVars=$currentVars")
        updatePosDialog("checking Stuff")

        return ModuleResult.Continue
    }

    override fun onGetCard(transRec: TransRec): ModuleResult {
        debug("onGetCard: instance=${System.identityHashCode(this)} currentVars=$currentVars")
        return ModuleResult.Continue;
    }
    override fun onCardRead(transRec: TransRec): ModuleResult {
        debug("onCardRead CardType = ${transRec.cardType}")

        if (transRec.cardType == "INTERNATIONAL") {
            internationalCardReadCount++
            Log.d("TestModule", "onCardRead: internationalCardReadCount=$internationalCardReadCount")
            setConfigVar("internationalCardReadCount", internationalCardReadCount)
            updateInternationalCardBadge()
         //   transRec.requestedNextState = PayState.CANCELLED
            return ModuleResult.Continue

        }
        if (transRec.cardType == "WeChat")
            return testScreen(true);
        return ModuleResult.Continue;
    }

    override fun onAccountSelect(transRec: TransRec): ModuleResult {
        debug( "onSelectAccount called")
        return ModuleResult.Continue
    }

    override fun onPinEntry(transRec: TransRec): ModuleResult {
        debug( "onPinEntry called")
        return ModuleResult.Continue
    }
 override fun onPinEntered(transRec: TransRec): ModuleResult {
     debug( "onPinEntered called")
     return ModuleResult.Continue
 }

    override fun onHostMessageSend(transRec: TransRec): ModuleResult {
        debug( "onHostMessageSend called")
        return ModuleResult.Continue
    }

    override fun onHostMessageResponse(transRec: TransRec): ModuleResult {
        debug( "onHostMessageResponse called")
        return ModuleResult.Continue
    }

    override fun onPosResponse(transRec: TransRec): ModuleResult
    {
        debug( "onPosResponse called")
        return ModuleResult.Continue
    }

    override fun onPrint(transRec: TransRec): ModuleResult {
        debug( "onPrint called")
        return ModuleResult.Continue
    }
    override fun onPrinted(transRec: TransRec): ModuleResult {
        debug( "onPrinted called")
        return ModuleResult.Continue
    }

    override fun onTxnComplete(transRec: TransRec): ModuleResult {
        debug("onTxnComplete called")
        return ModuleResult.Continue
    }

    override fun onHealthMessage(): Map.Entry<String, JsonObject>? {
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
        onFinished: (ModuleResult) -> Unit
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
            onFinished(ModuleResult.Continue)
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
