package com.linkly.idlescreen.phone.modules.testmodule

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.linkly.idlescreen.phone.PayApp.TransRec
import com.linkly.idlescreen.phone.app.Action
import com.linkly.idlescreen.phone.app.ActionType
import com.linkly.idlescreen.phone.app.BadgeDotStyle
import com.linkly.idlescreen.phone.app.CarouselConfig
import com.linkly.idlescreen.phone.app.IconChoice
import com.linkly.idlescreen.phone.app.IconChooserConfig
import com.linkly.idlescreen.phone.app.ImageContentScale
import com.linkly.idlescreen.phone.app.PlusMinusConfig
import com.linkly.idlescreen.phone.app.QrCodeConfig
import com.linkly.idlescreen.phone.app.RenderNode
import com.linkly.idlescreen.phone.app.RenderTableConfig
import com.linkly.idlescreen.phone.app.RenderTextConfig
import com.linkly.idlescreen.phone.app.RenderType
import com.linkly.idlescreen.phone.app.SpacerConfig
import com.linkly.idlescreen.phone.app.TextAlignment
import com.linkly.idlescreen.phone.app.ToggleRowConfig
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
import com.linkly.idlescreen.phone.plugin.PluginManager
import com.linkly.idlescreen.phone.plugin.PluginManager.updatePosDialog
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put

class TestModule : PayAppBaseModule() {

    override val manifest: ModuleManifestInterface = TestModuleManifest()

    // Example of module-specific vars
    private var internationalCardReadCount: Int = 0

    // --- Timed thank-you widget state ---
    private var thankYouRemainingSeconds: Int = 0

    private val thankYouWidgetId = "thank_you_timer"
    private val thankYouTimerId = "thank_you_timer_tick"

    private fun showTimedThankYouWidget(initialSeconds: Int = 5) {
        thankYouRemainingSeconds = initialSeconds.coerceAtLeast(1)

        val widgetRender = RenderNode(
            type = RenderType.CARD,
            rows = listOf(
                RenderNode(
                    type = RenderType.TEXT,
                    textConfig = RenderTextConfig(
                        text = "😊",
                        textStyleRef = "header1",
                        textAlignment = TextAlignment.CENTER,
                    )
                ),
                RenderNode(
                    type = RenderType.TEXT,
                    textConfig = RenderTextConfig(
                        text = "Thank you!",
                        textStyleRef = "header4",
                        textAlignment = TextAlignment.CENTER,
                    )
                ),
                RenderNode(
                    type = RenderType.TEXT,
                    textConfig = RenderTextConfig(
                        text = "Closing in ${thankYouRemainingSeconds}s...",
                        textStyleRef = "bodySmall",
                        textAlignment = TextAlignment.CENTER,
                    )
                ),
            )
        )

        updateWidget(
            widgetAppId = thankYouWidgetId,
            newRender = widgetRender,
            spanColumns = -1,
            section = WidgetSection.BOTTOM,
            pinToBottom = true,
            backgroundColor = "#00000000",
            showBorder = false,
        )

        // Start or restart a 1-second interval timer for countdown updates.
        scheduleIntervalTimer(
            id = thankYouTimerId,
            intervalMs = 1000L,
        )
    }
    fun updateInternationalCardBadge() {
        val key = "intlCards"
        val icon = "💳"//""icons/pay-48.png"
        val text = "cards"

        val action = Action(
            type = ActionType.LAUNCH_APP,
            appId = manifest.moduleId,
            reason = "fromTestModule",
           // node = RenderNode(type = RenderType.TEXT, text = "intlCards")
        )

        updateStatusBarBadge(key,
            icon,
            text,
            action,
            badgeValue = internationalCardReadCount,

        )
//        val key2 = "intlCards2"
//        updateStatusBarBadge(key2, icon, text)
    }
    fun showBasketDemoBadge() {

        val key = "basketDemo"
        val icon = "🧺"
        val text = "Basket\nDemo"


        val action = Action(
            type = ActionType.CALL_MODULE,
            appId = manifest.moduleId,
            reason = "startBasketDemo",
        )

        // Example: override the badge dot style for this specific badge.
        val dotOverride = BadgeDotStyle(
            background = "yellow",
            textColor = "black",
            sizeDp = 18,
            fontSize = "15sp"
        )

        updateStatusBarBadge(
            key,
            icon,
            text,
            action,
            badgeValue = 1,
            badgeDotStyleOverride = dotOverride,
        )
    }
    fun showTextStylesDenoBadge() {
        val key = "TextStyles2"
        val icon = "📗"//"icons/ant.gif"

        var text = "Show\nStyles"
        if (showingStyles) {
            text = "Hide\nStyles"
        }
        val action = Action(
            type = ActionType.CALL_MODULE,
            appId = manifest.moduleId,
            reason = "showTextStyles",
        )
        updateStatusBarBadge(key, icon, text, action)
    }
    fun showTextStylesDenoBadge2() {
        val key = "TextStyles"
        val icon = "❤️"//"icons/ant.gif"
        val text = "Text"
        val action = Action(
            type = ActionType.CALL_MODULE,
            appId = manifest.moduleId,
            reason = "showTextStyles",
        )
        updateStatusBarBadge(key, icon, text, action)
        updateStatusBarBadge("3", "👮🏽", "police", action)
        updateStatusBarBadge("4", "😎", "sunnys", action)

        updateStatusBarBadge("5", "💀", "skull", action)

        updateStatusBarBadge("6", "🚗", "car", action)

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

    var showingStyles = false;

    fun ShowTextStylesWidget() {

        showingStyles = !showingStyles
        showTextStylesDenoBadge()
        if (!showingStyles)
        {
            removeWidget("banner");
            return
        }

        // Build a full-screen demo widget that shows one line per text style.
        val styleLines = listOf(
            "default"    to "This is DEFAULT textStyle",
          //  "timeText"   to "This is timeText",
            "dateText"   to "This is dateText",
            "body"       to "This is body",
            "value"      to "This is value",
            "labelSmall" to "This is labelSmall",
            "muted"      to "This is muted",
            "header"     to "This is header",
            "header1"     to "This is header1",
            "header2"     to "This is header2",
            "header3"     to "This is header3",
            "header4"     to "This is header4",
            "bodyMedium" to "This is bodyMedium",
            "bodyBlack"  to "This is bodyBlack",

           // "title"      to "This is title",
           // "subtitle"   to "This is subtitle",
        )

        val rows = styleLines.map { (ref, label) ->
            RenderNode(
                type = RenderType.TEXT,
                textConfig = RenderTextConfig(
                    text = "$ref: $label",
                    textStyleRef = ref
                )
            )
        }

        val widgetRender = RenderNode(
            type = RenderType.CARD,
            // No special header/footer; just stack the text rows.
            rows = rows
        )

        updateWidget(
            widgetAppId = "banner", // reuse the same ID so this replaces the banner demo
            newRender = widgetRender,
            spanColumns = -1,                // full width (auto-columns)
            section = WidgetSection.TOP,    // put it in the main/top section so it can fill the screen
            pinToTop = true,
            backgroundColor = "#00000000",
            showBorder = false
        )
    }


    var volume = 9
    fun volumeDown(){ if (volume>0) volume--; showBasketPlusMinusWidget()
        updateLaunchBarDotValue( dotValue = volume)

    }
    fun volumeUp(){ if (volume< 11)volume++; showBasketPlusMinusWidget()
        updateLaunchBarDotValue( dotValue = volume)
    }

    var isMuted = false;
    var rating = 4.5f;
    // onActionClicked handlers
    var actionClickedHandlers = listOf(
        "volumeDecrement" to { volumeDown() },
        "volumeIncrement" to { volumeUp() },
        "startBasketDemo" to { scheduleIntervalTimer(id = "updateBasket", intervalMs = 3000) },
        "showTextStyles" to { ShowTextStylesWidget() },
        "muteOn"  to {  isMuted = true; showMuteToggleWidget(true) },
        "muteOff" to { isMuted = false; showMuteToggleWidget(false)  },
        "very_bad" to { debug("very_bad"); rating = 1f;  },
        "bad" to { debug("bad"); rating = 2f;  },
        "ok" to { debug("OK"); rating = 3f; },
        "good" to {
            debug("Good"); rating = 4f;
            showTimedThankYouWidget(initialSeconds = 5)
        },
        "great" to {
            debug("great"); rating = 5f;
            showTimedThankYouWidget(initialSeconds = 5)
        },

    )





    fun showBasketPlusMinusWidget() {

        val widgetRender = RenderNode(
            type = RenderType.CARD,
            rows = listOf(
                RenderNode(
                    type = RenderType.PLUS_MINUS_ROW,
                    plusMinus = PlusMinusConfig(
                        icon = "🔈️",         // or null if you just want text
                        plusLabel = "⬆️",
                        minusLabel = "⬇️",
                        iconSizeDp = 34,
                   //     label = "$volume",
                        labelTextStyleRef = "bodyMedium", // any textStyle key from your theme
                        minusAction = Action(
                            type = ActionType.CALL_MODULE,
                            appId = manifest.moduleId,
                            reason = "volumeDecrement",
                        ),
                        plusAction = Action(
                            type = ActionType.CALL_MODULE,
                            appId = manifest.moduleId,
                            reason = "volumeIncrement"
                        )
                    )
                ),
                RenderNode(
                    type = RenderType.PROGRESS_BAR,
                    value = volume.toDouble(),
                    minValue = 0.0,
                    maxValue = 11.0,
                )

            )
        )

        updateWidget(
            widgetAppId = "basket_plus_minus",
            newRender = widgetRender,
            spanColumns = 1,
            section = WidgetSection.BOTTOM,
        )
    }

    fun showMuteToggleWidget(isMuted: Boolean) {
        val widgetRender = RenderNode(
            type = RenderType.CARD,
            rows = listOf(
                RenderNode(
                    type = RenderType.TOGGLE_ROW,
                    toggle = ToggleRowConfig(
                        label = "🔇",
                        labelTextStyleRef = "header",
                        isOn = isMuted,
                        useSwitch = false,   // or false for a checkbox
                        onToggleOn = Action(
                            type = ActionType.CALL_MODULE,
                            appId = manifest.moduleId,
                            reason = "muteOn"
                        ),
                        onToggleOff = Action(
                            type = ActionType.CALL_MODULE,
                            appId = manifest.moduleId,
                            reason = "muteOff"
                        )
                    )
                )
            )
        )

        updateWidget(
            widgetAppId = "mute_toggle",
            newRender = widgetRender,
            spanColumns = 1,
            section = WidgetSection.BOTTOM,
        )
    }

    fun showSmileyRatingChooser() {
        val choices = listOf(
            IconChoice(
                icon = "😡",
                label = "Very bad",
                onClick = Action(
                    type = ActionType.CALL_MODULE,
                    appId = manifest.moduleId,
                    reason = "very_bad",)
            ),
            IconChoice(
                icon = "🙁",
                label = "Bad",
                onClick = Action(
                    type = ActionType.CALL_MODULE,
                    appId = manifest.moduleId,
                    reason = "bad"
                )
            ),
            IconChoice(
                icon = "😐",
                label = "OK",
                onClick = Action(
                    type = ActionType.CALL_MODULE,
                    appId = manifest.moduleId,
                    reason = "ok"
                )
            ),
            IconChoice(
                icon = "🙂",
                label = "Good",
                onClick = Action(
                    type = ActionType.CALL_MODULE,
                    appId = manifest.moduleId,
                    reason = "good"
                )
            ),
            IconChoice(
                icon = "😄",
                label = "Great",
                onClick = Action(
                    type = ActionType.CALL_MODULE,
                    appId = manifest.moduleId,
                    reason = "great"
                )
            )
        )

        val widgetRender = RenderNode(
            type = RenderType.CARD,
            rows = listOf(
                RenderNode(
                    type = RenderType.TEXT,
                    text = "How was your experience?",
                    textConfig = RenderTextConfig(
                        textStyleRef = "header4",
                        textAlignment = TextAlignment.CENTER
                    )
                ),

                RenderNode(
                        type = RenderType.ICON_CHOOSER,
                        iconChooser = IconChooserConfig(
                        items = choices,
                        iconSizeDp = 48,
                        gapDp = 12,
                    )
                ),
                RenderNode(
                    type = RenderType.SPACER,
                    spacer = SpacerConfig(
                       // orientation = "VERTICAL",
                        verticalPadding = true,
                        sizeDp = 16,
                    )
                ),
                RenderNode(
                    type = RenderType.TEXT,
                    text = "Press a rating icon to submit",
                    textConfig = RenderTextConfig(
                        textStyleRef = "bodySmall",
                        textAlignment = TextAlignment.CENTER
                    )
                ),

                )
        )

        updateWidget(
            widgetAppId = "smiley_rating",
            newRender = widgetRender,
            spanColumns = -1,
            section = WidgetSection.BOTTOM,
        )
    }



    fun cardsWidget(){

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

        showBasketPlusMinusWidget();
        showMuteToggleWidget(isMuted)
        showSmileyRatingChooser()
        showBasketDemoBadge()
        showTextStylesDenoBadge()
        showCarouselDemoWidget()
        val max_widgetColumns = getWidgetGridAutoColumns()
        debug("max_widgetColumns=$max_widgetColumns")

        // get BannerName from the theme that we defined in a Module Var
        val bannerName = getThemeVar("style.banner.bannerName") as String
        debug("bannerName=$bannerName")

        // get the themes background image that we did not define
        val bg = getThemeVar("style.background.image") as String
        debug("bg=$bg")

        // Get variable from our part of the theme
        val displayType  = getModuleThemeVar("displayType") as String
        val spriteImage  = getModuleThemeVar("displayImage") as String
        val spriteCount  = getModuleThemeVar("spriteCount") as Int

        debug("DisplayType=$displayType")
        debug("Image=$spriteImage")
        debug("SpriteCount=$spriteCount")

        if (spriteCount > 0)
            updateSprites("testSpriteSet", spriteImage, spriteCount)

        // test secondary Screen
        addSecondaryScreen(
            node = RenderNode(
                type = RenderType.TEXT,
                text = "TestModule stole the screen"
            ),
            removeOnExit = true
        )

        updateInternationalCardBadge()
        // cardsWidget()
        // BannerWidget()

        // launch bar entry with dot
        setLaunchBarEntryEnabled(
            enabled = true,
            dotValue = volume,
            dotStyle = null,
        )

        // sprite test
        updateSprites("cardsSpriteSet", "icons/ant.gif", 0)

    }

    fun showCarouselDemoWidget() {

        val qrNode = RenderNode(
            type = RenderType.QR_CODE,
         //   text = "Scan for offer", // optional description for contentDescription
            qrCode = QrCodeConfig(
                url = "https://example.com/my-offer",
                sizeDp = 160,
                horizontalAlignment = TextAlignment.CENTER,
            )
        )



        val slides = listOf(
            qrNode,
            RenderNode(
                type = RenderType.CARD,
                rows = listOf(
                    RenderNode(
                        type = RenderType.TEXT,
                        textConfig = RenderTextConfig(
                            text = "Clickable Welcome Screen",
                            textStyleRef = "header1",
                            textAlignment = TextAlignment.CENTER,
                        )
                    )
                ),
                onClick = Action(
                    type = ActionType.LAUNCH_APP,
                    appId = manifest.moduleId.lowercase()
                )
            ),
            RenderNode(
                type = RenderType.TEXT,
                textConfig = RenderTextConfig(
                    text = "Welcome to the Carousel",
                    textStyleRef = "header1",
                    textAlignment = TextAlignment.CENTER,
                )
            ),
            RenderNode(
                type = RenderType.TEXT,
                textConfig = RenderTextConfig(
                    text = "Swipe (or tap) through demo slides",
                    textStyleRef = "bodyMedium",
                    textAlignment = TextAlignment.CENTER,
                )
            ),
            RenderNode(
                type = RenderType.IMAGE,
                file = "icons/pay.png",
                contentScale = ImageContentScale.FIT,
                shape = "ROUNDED",
                onClick = Action(
                    type = ActionType.LAUNCH_APP,
                    appId = manifest.moduleId.lowercase()
                )
            ),
        )

        val carouselNode = RenderNode(
            type = RenderType.CAROUSEL,
            // Use children as slides to keep JSON/model simple.
            children = slides,
            carousel = CarouselConfig(
                slides = null,
                showIndicators = true,
                autoScrollMs = 3000L,
                heightDp = 0
               // heightDp = 120, // fix height so the card doesn’t jump between slides
            )
        )

        val widgetRender = RenderNode(
            type = RenderType.CARD,
            rows = listOf(carouselNode),
        )

        updateWidget(
            widgetAppId = "carousel_demo",
            newRender = widgetRender,
            spanColumns = -1,
            section = WidgetSection.TOP,
            pinToTop = true,
            backgroundColor = "#00000000",
            showBorder = false,
        )
    }

    override fun onModuleDisabled() {
        removeStatusBarBadge("intlCards")
        // remove launch bar entry when disabled
        setLaunchBarEntryEnabled(enabled = false)
        removeGetCardButton(cardType = "INTERNATIONAL")
    }
    override fun onPowerUp(): ModuleResult {

        // Start the updateBasket Demo
  //      scheduleIntervalTimer(id = "updateBasket", intervalMs = 3000)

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

    override fun onBasketData(basket: JsonObject) {
        debug("onBasketData: basket=$basket")
    }

    override fun onGetTokenList(): JsonObject? {
        debug("onGetTokenList: returning null")
        return null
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
            "updateBasket" -> {
                debug("updateBasket")
                drawBasketWidget()
                ModuleResult.Continue
            }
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
            thankYouTimerId -> {
                if (thankYouRemainingSeconds > 1) {
                    thankYouRemainingSeconds--
                    // Re-render widget with updated countdown text
                    val widgetRender = RenderNode(
                        type = RenderType.CARD,
                        rows = listOf(
                            RenderNode(
                                type = RenderType.TEXT,
                                textConfig = RenderTextConfig(
                                    text = "😊",
                                    textStyleRef = "header1",
                                    textAlignment = TextAlignment.CENTER,
                                )
                            ),
                            RenderNode(
                                type = RenderType.TEXT,
                                textConfig = RenderTextConfig(
                                    text = "Thank you!",
                                    textStyleRef = "header4",
                                    textAlignment = TextAlignment.CENTER,
                                )
                            ),
                            RenderNode(
                                type = RenderType.TEXT,
                                textConfig = RenderTextConfig(
                                    text = "Closing in ${thankYouRemainingSeconds}s...",
                                    textStyleRef = "bodySmall",
                                    textAlignment = TextAlignment.CENTER,
                                )
                            ),
                        )
                    )

                    updateWidget(
                        widgetAppId = thankYouWidgetId,
                        newRender = widgetRender,
                        spanColumns = -1,
                        section = WidgetSection.BOTTOM,
                        pinToBottom = true,
                        backgroundColor = "#00000000",
                        showBorder = false,
                    )
                } else {
                    // Time’s up: remove widget and stop timer
                    removeWidget(thankYouWidgetId)
                    cancelTimer(thankYouTimerId)
                }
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

    override fun onFinancialCardRead(transRec: TransRec): ModuleResult {
        return super.onFinancialCardRead(transRec)
    }

    override fun onAmountChanged(transRec: TransRec) {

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

    override fun onActionClicked(action: Action?) {

        actionClickedHandlers.find { it.first == action?.reason }?.second?.invoke()

        debug("onActionClicked: action=$action")
    }

    // Launchable UI from AppLauncher/LaunchBar
    override val pluginUiLaunchable: PluginUiLaunchable?
        get() = object : PluginUiLaunchable {
            @Composable
            override fun Content(onExit: () -> Unit) {
                TestModuleAppUi(onExit = onExit)
            }
        }


//

    val basketWidgetAppId = "basket_demo"

    data class Item(val qty: Int, val unitPrice: Double, val name: String)

    var item_list = listOf(
        Item(2, 1.99, "Bananas (kg)"),
        Item(1, 0.49, "Wholemeal Bread that has gone stale "),
        Item(6, 0.79, "Free Range Eggs"),
        Item(1, 4.99, "Cheddar Cheese"),
        Item(1, 4.99, "Wholemeal Cheese"),
        Item(1, 4.99, "Cheddar Cheese"),
        Item(1, 4.99, "Egg Cheese"),
        Item(1, 4.99, "Cheddar Cheese"),
        Item(1, 4.99, "Yogurt Cheese"),
        Item(3, 1.59, "Greek Yogurt"),

        Item(2, 1.99, "Bananas (kg)"),
        Item(1, 3.49, "Wholemeal Bread"),
        Item(6, 0.79, "Free Range Eggs"),
        Item(1, 4.99, "Cheddar Cheese"),
        Item(1, 4.99, "Wholemeal Cheese"),
        Item(1, 4.99, "Cheddar Cheese"),
        Item(1, 4.99, "Egg Cheese"),
        Item(1, 4.99, "Cheddar Cheese"),
        Item(1, 4.99, "Yogurt Cheese"),
        Item(3, 1.59, "Greek Yogurt")

    )

    var items = listOf<Item>()

    private fun drawBasketWidget(basket: JsonObject? = null) {
        val basketJson: JsonObject = run {
            // If no more demo items, remove the widget and stop.
            if (item_list.isEmpty()) {
                removeWidget(basketWidgetAppId)
                cancelTimer("updateBasket")
                return
            }

            // Grow the displayed items list and shrink the remaining pool.
            val nextItem = item_list.first()
            items = items + nextItem
            item_list = item_list.drop(1)

            val total = items.sumOf { it.qty * it.unitPrice }

            buildJsonObject {
                put("amount", total)
                put("items", buildJsonArray {
                    items.forEach { item ->
                        add(
                            buildJsonObject {
                                put("qty", item.qty)
                                put("amountUnit", item.unitPrice)
                                put("name", item.name)
                            }
                        )
                    }
                })
            }
        }

        // Build table data from the JSON: headers + rows
        val itemsArray = basketJson["items"]?.jsonArray

        // Build all rows from the JSON
        val allRows: List<List<String>> = itemsArray?.map { element ->
            val obj = element.jsonObject
            val name = obj["name"]?.jsonPrimitive?.content ?: ""
            val qty = obj["qty"]?.jsonPrimitive?.content?.toIntOrNull() ?: 0
            val unitPrice = obj["amountUnit"]?.jsonPrimitive?.content?.toDoubleOrNull() ?: 0.0
            val lineTotal = qty * unitPrice

            listOf(
                name,
                qty.toString(),
                "%.2f".format(unitPrice),
                "%.2f".format(lineTotal)
            )
        } ?: emptyList()

        // Sliding window behavior: only keep the last N rows so that once
        // tableMaxBodyRows is reached, the top row disappears and new ones
        // appear at the bottom.


//        val maxRows = 25
//        val tableRows = if (allRows.size > maxRows) allRows.takeLast(maxRows) else allRows

        val totalAmount = basketJson["amount"]?.jsonPrimitive?.content?.toDoubleOrNull() ?: 0.0

        val tableConfig = RenderTableConfig(
            headers = listOf("Item", "Qty", "Unit", "Total"),
            rows = allRows,
            columnWeights = listOf(3f, 1f, 1.5f, 1.5f),
            columnAlignment = listOf(TextAlignment.START,TextAlignment.CENTER,TextAlignment.CENTER,TextAlignment.CENTER),
            headerAlignment = listOf(TextAlignment.CENTER,TextAlignment.CENTER,TextAlignment.CENTER,TextAlignment.CENTER),
            maxBodyRows = 5,
            showBorders = true,
            headerTextStyleRef = "bodyWhite",
            bodyTextStyleRef = "bodyWhite"
        )

        val tableNode = RenderNode(
            type = RenderType.TABLE,
            table = tableConfig
        )

        val serverName = "Bob"
        val basketWidget = RenderNode(
            type = RenderType.CARD,
            header = RenderNode(
                type = RenderType.ROW,
//                children = listOf(
//                    RenderNode(
//                        type = RenderType.TEXT,
//                        textConfig = RenderTextConfig(
//                            text = "Basket",
//                            textStyleRef = "testStyle",
//                            textAlignment = TextAlignment.START,
//                        )
//                    ),
//                    RenderNode(
//                        type = RenderType.TEXT,
//                        textConfig = RenderTextConfig(
//                         //   textStyleRef = TextStyleKey.toRef(TextStyleKey.BODY),
//                          // minFontSizeSp = 14,
//                        //    autoShrink = true,
//                            text = "Total: ${"%.2f".format(totalAmount)}"
//                        ),
//                    )
//                )
            ),
            rows = listOf(
                RenderNode(
                    type = RenderType.TEXT,
                    textConfig = RenderTextConfig(
                        text = "You are being served by: $serverName",
                        textStyleRef = "header4",
                        textAlignment = TextAlignment.START
                    )
                ),
                RenderNode(
                    type = RenderType.TEXT,
                    textConfig = RenderTextConfig(
                        textStyleRef = "header",
                        minFontSize = "14sp",
                        autoShrink = true,
                        text = "Total: ${"$%.2f".format(totalAmount)} Item Count: ${items.size}"
                    ),
                ),
                tableNode
            )
        )

        PluginManager.updateWidget(
            appId = basketWidgetAppId,
            newRender = basketWidget,
            spanColumns = -1,
            section = WidgetSection.TOP,
            pinToBottom = false,
            pinToTop = true,
            onClick = null
        )
    }

}
