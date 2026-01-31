package com.linkly.idlescreen.phone.modules.configuration

import com.linkly.idlescreen.phone.app.Action
import com.linkly.idlescreen.phone.app.ActionType
import com.linkly.idlescreen.phone.app.IconText
import com.linkly.idlescreen.phone.app.ImageContentScale
import com.linkly.idlescreen.phone.app.LaunchBarItem
import com.linkly.idlescreen.phone.app.RenderImageConfig
import com.linkly.idlescreen.phone.app.RenderNode
import com.linkly.idlescreen.phone.app.RenderTextConfig
import com.linkly.idlescreen.phone.app.RenderType
import com.linkly.idlescreen.phone.app.TextAlignment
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
        val action = Action(
            type = ActionType.LAUNCH_APP,
            appId = defaultLaunchModule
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

        // Show the default Secondary Screen: header text plus ANZ banner image.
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
                        file = "icons/anzwl_header3.png",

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
            removeOnExit = false
        )

        addSecondaryScreen(
            node = RenderNode(
                type = RenderType.DATE_TIME,
                textConfig = RenderTextConfig(
                    textStyleRef = "time",             // or header/body alias
                    textAlignment = TextAlignment.CENTER
                )
            ),
            removeOnExit = false
        )


        return ModuleResult.Continue
    }

    private var removeSS = false;
    override fun onHealthMessage(): Map.Entry<String, JsonObject>? {

        return null


        if (removeSS)
        {
            debug("Removing Secondary Screen")
            removeSecondaryScreen()
            return null
        };
        removeSS = true;

        debug("onHealthMessage")
        addSecondaryScreen(
            node = RenderNode(
                type = RenderType.TEXT,
                text = "Health Message from Configuration Module"
            ),
            removeOnExit = false

        )


        return null
    }

}
