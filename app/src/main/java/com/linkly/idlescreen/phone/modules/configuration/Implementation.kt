package com.linkly.idlescreen.phone.modules.configuration

import com.linkly.idlescreen.phone.PayApp.PayCfg
import com.linkly.idlescreen.phone.app.Action
import com.linkly.idlescreen.phone.app.ActionType
import com.linkly.idlescreen.phone.app.CarouselConfig
import com.linkly.idlescreen.phone.app.IconText
import com.linkly.idlescreen.phone.app.ImageContentScale
import com.linkly.idlescreen.phone.app.LaunchBarItem
import com.linkly.idlescreen.phone.app.QrCodeConfig
import com.linkly.idlescreen.phone.app.RenderIconRowConfig
import com.linkly.idlescreen.phone.app.RenderImageConfig
import com.linkly.idlescreen.phone.app.RenderNode
import com.linkly.idlescreen.phone.app.RenderTextConfig
import com.linkly.idlescreen.phone.app.RenderType
import com.linkly.idlescreen.phone.app.TextAlignment

import com.linkly.idlescreen.phone.app.WidgetSection
import com.linkly.idlescreen.phone.plugin.PayAppBaseModule
import com.linkly.idlescreen.phone.plugin.ModuleManifestInterface
import com.linkly.idlescreen.phone.plugin.ModuleResult
import com.linkly.idlescreen.phone.plugin.PluginManager
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.jsonPrimitive

class ConfigurationModule : PayAppBaseModule() {

    override val manifest: ModuleManifestInterface = ConfigurationManifest()
    override fun onPowerUp(): ModuleResult {
        moduleEnabled = true
        return ModuleResult.Continue
    }

    override fun onModuleEnabled() {
        debug("onModuleEnabled")
    }
    override fun onSystemReady(): ModuleResult {

        // Get these from TMS and configure the status bar

        // --------- General PayApp Configuration --------------
        val defaultLaunchModule = getConfigVarFromManifest("defaultLaunchModule") as String

        // split defaultLaunchModule into appId and screenId
        val parts = defaultLaunchModule.split(":")
        val defaultLaunchModuleAppId = parts.getOrNull(0) ?: defaultLaunchModule
        val defaultLaunchModuleScreenId = parts.getOrNull(1) ?: "MainScreen"

        val action = Action(
            type = ActionType.LAUNCH_APP,
            appId = defaultLaunchModuleAppId,
            reason = defaultLaunchModuleScreenId

        )
        PluginManager.setAdvertisingImageClick(action)

        // -------- Enable or Disable Features --------------
        val disableAllToasts = getConfigVarFromManifest("disableAllToasts") as Boolean
        val disableAllWidgets = getConfigVarFromManifest("disableAllWidgets") as Boolean
        val disableAllBadges = getConfigVarFromManifest("disableAllBadges") as Boolean

        if (disableAllToasts) {
            PluginManager.setToastsEnabled(false)
        }
        if (disableAllWidgets) {
            PluginManager.setWidgetsEnabled(false)
        }
        if (disableAllBadges){
            PluginManager.setStatusBarBadgesEnabled(false)
        }


        //--------- Status Bar Configuration --------------

     //   val bannerName = getConfigVarFromManifest("bannerName") as String
        val bannerName = getThemeVar("style.banner.bannerName", )  as String

        setStatusBarBanner(  file = bannerName    )

        //---- Build the Card Logo List in the PlugIn Manager so that the GetCard Screen can use it
        PluginManager.clearInUseLogos()
        PluginManager.addInUseLogo(IconText(icon = "icons/cards/visa.png"))
        PluginManager.addInUseLogo(IconText(icon = "icons/cards/mastercard.png"))
        PluginManager.addInUseLogo(IconText(icon = "icons/cards/amex.png"))
        PluginManager.addInUseLogo(IconText(icon = "icons/cards/diners.png"))
        PluginManager.addInUseLogo(IconText(icon = "icons/cards/applepay.png"))
        PluginManager.addInUseLogo(IconText(icon = "icons/cards/eftpos.png"))

        // Add the card logos from the Modules
        val cll = PluginManager.getCardLogoList()
        for (item in cll) {
            PluginManager.addInUseLogo(IconText(icon = item.icon))
        }

        setCardLogos( items = PluginManager.getInUseLogos())


        val ssExists: Boolean = PayCfg.theme
            ?.style
            ?.secondaryScreen
            ?.exists
            ?: false

        val ssShowLastOnly: Boolean = PayCfg.theme
            ?.style
            ?.secondaryScreen
            ?.showLastOnly
            ?: false

        val secondaryScreen = RenderNode(
            type = RenderType.CARD,
            header = RenderNode(
                type = RenderType.TEXT,
                textConfig = RenderTextConfig(
                    text = "Secondary Screen",
                    textStyleRef = "body",
                    textAlignment = TextAlignment.CENTER,
                    underline = true,
                    strikethrough = false
                )
            ),
            rows = listOf(
                RenderNode(
                    type = RenderType.IMAGE,
                    imageConfig = RenderImageConfig(
                        file = "icons/banner.png",
                        contentScale = ImageContentScale.FILL_WIDTH,
                        //widthMode = "BANNER",
                        fullWidth = true,
                        heightDp = 80,
                    ),
                )
            )
        )
        addSecondaryScreen(
            node = secondaryScreen,
            screenName = "banner",
        )

        showCarouselDemo()


        if (ssExists && !ssShowLastOnly) {
            // Show the default Secondary Screen: header text plus ANZ banner image.
            addSecondaryScreen(
                node = RenderNode(
                    type = RenderType.DATE_TIME,
                    textConfig = RenderTextConfig(
                        textStyleRef = "time",
                        textAlignment = TextAlignment.CENTER
                    )
                )
            )


            val widgetRender = RenderNode(
                type = RenderType.CARD,
                header = RenderNode(
                    type = RenderType.ICON_ROW,
                    iconRow = RenderIconRowConfig(
                        items = PluginManager.getInUseLogos(),
                        iconSizeDp = 86,
                        horizontalGapDp = 4,
                        verticalGapDp = 4,
                        scrollIfOverflow = true,
                        scrollSpeedMs = 30000,
                        center = true,
                    ),

                ),
            )
            addSecondaryScreen(node = widgetRender )

          //  addSecondaryScreen(node = widgetRender )

        }

        return ModuleResult.Continue
    }




    override fun onHealthMessage(): Map.Entry<String, JsonObject>? {
        // Do not remove/add secondary screens from a periodic health callback.
        // Health polling can occur frequently and shouldn't mutate the secondary-screen stack.
        return null
    }

    fun showCarouselDemo() {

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
            RenderNode(
                type = RenderType.CARD,
                rows = listOf(
                    RenderNode(
                        type = RenderType.TEXT,
                        textConfig = RenderTextConfig(
                            text = "Welcome Screen",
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
            qrNode,
            RenderNode(
                type = RenderType.IMAGE,
                imageConfig = RenderImageConfig(
                    file = "icons/pay.png",
                    contentScale = ImageContentScale.FILL_BOUNDS,
                    fullWidth = true,
                    shape = "ROUNDED",

                    ),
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

        addSecondaryScreen(node = widgetRender, screenName = "carousel_demo")

    }



}
