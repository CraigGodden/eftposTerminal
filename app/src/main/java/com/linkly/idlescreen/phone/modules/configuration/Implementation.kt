package com.linkly.idlescreen.phone.modules.configuration

import com.linkly.idlescreen.phone.app.Action
import com.linkly.idlescreen.phone.app.ActionType
import com.linkly.idlescreen.phone.app.IconText
import com.linkly.idlescreen.phone.app.LaunchBarItem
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
        val disableQuickLaunch = getConfigVarFromManifest("disableQuickLaunch") as Boolean
        if (disableQuickLaunch) {
            PluginManager.setStatusBarQuickLaunchVisible(false)
        }
        if (disableAllToasts) {
            PluginManager.setToastsEnabled(false)
        }
        if (disableAllWidgets) {
            PluginManager.setWidgetsEnabled(false)
        }
        if (disableAllBadges){
            PluginManager.setStatusBarBadgesEnabled(false)
        }

        // --------- Launch Bar Configuration --------------

        val launchBarSettings = getConfigVarFromManifest("launchBarSettings") as JsonObject
        debug("launchBarSettings=$launchBarSettings")

        val ams = launchBarSettings["allowModules"]
            ?.jsonPrimitive
            ?.booleanOrNull
            ?: false

        if (!ams) {
            // First clear any existing plugin-driven launch bar entries so we start from a clean slate.
            PluginManager.clearLaunchBarEntries()
            if (!launchBarSettings.isEmpty() && launchBarSettings.containsKey("items")) {

                val json = Json { ignoreUnknownKeys = true }
                val items = launchBarSettings["items"] as? JsonArray ?: JsonArray(emptyList())
                for (item in items) {
                    val lbItem: LaunchBarItem = json.decodeFromJsonElement(LaunchBarItem.serializer(), item)
                    val id = lbItem.id
                    val label = lbItem.label ?: lbItem.id
                    val icon = lbItem.icon
                    val onClick = lbItem.onClick
                    PluginManager.setLaunchBarEntryEnabled(id, label, icon, onClick, enabled = true)
                }
            }

        }


        //--------- Status Bar Configuration --------------

        val bannerName = getConfigVarFromManifest("BannerName") as String
        setStatusBarBanner(  file = bannerName    )

        //---- Build the Card Logo List in the PlugIn Manager so that the GetCard Screen can use it
        PluginManager.clearInUseLogos();
        PluginManager.addInUseLogo(IconText(icon = "icons/cards/visa.png"))
        PluginManager.addInUseLogo(IconText(icon = "icons/cards/mastercard.png"))
        PluginManager.addInUseLogo(IconText(icon = "icons/cards/amex.png"))
        PluginManager.addInUseLogo(IconText(icon = "icons/cards/diners.png"))
        PluginManager.addInUseLogo(IconText(icon = "icons/cards/applepay.png"))
        //    PluginManager.addInUseLogo(IconText(icon = "icons/cards/eftpos.png"))

        // Add the card logos from the Modules
        val cll = PluginManager.getCardLogoList()
        for (item in cll) {
            PluginManager.addInUseLogo(IconText(icon = item.icon))
        }

        setCardLogos( items = PluginManager.getInUseLogos())

        return ModuleResult.Continue
    }

}
