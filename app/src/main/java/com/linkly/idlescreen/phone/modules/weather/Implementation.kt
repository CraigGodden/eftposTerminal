package com.linkly.idlescreen.phone.modules.weather

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.linkly.idlescreen.phone.PayApp.TransRec
import com.linkly.idlescreen.phone.app.Action
import com.linkly.idlescreen.phone.app.ActionType
import com.linkly.idlescreen.phone.app.ImageContentScale
import com.linkly.idlescreen.phone.plugin.PayAppBaseModule
import com.linkly.idlescreen.phone.plugin.ModuleManifestInterface
import com.linkly.idlescreen.phone.plugin.ModuleResult
import com.linkly.idlescreen.phone.plugin.PluginUiLaunchable
import com.linkly.idlescreen.phone.app.KvItem
import com.linkly.idlescreen.phone.app.RenderImageConfig
import com.linkly.idlescreen.phone.app.RenderMetricConfig
import com.linkly.idlescreen.phone.app.RenderNode
import com.linkly.idlescreen.phone.app.RenderType
import com.linkly.idlescreen.phone.app.WidgetSection
import com.linkly.idlescreen.phone.modules.weather.ui.WeatherAppUi
import com.linkly.idlescreen.phone.modules.weather.ui.WeatherPowerUpScreen
import com.linkly.idlescreen.phone.plugin.PluginManager
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class Weather : PayAppBaseModule() {

    override val manifest: ModuleManifestInterface = WeatherManifest()

    private var useCelcius = true;
    private var temp: Int = 23


    private var flip: Boolean = true;

    private fun updateWeather()
    {
        // Weather shouldn't steal the secondary screen permanently.
        // If you want Weather to show something on the secondary screen, prefer updateSecondaryScreen()
        // so it only affects Weather's own entry (and doesn't keep stacking / changing top-of-stack).
        // For now, don't push any secondary-screen UI here.
        // updateSecondaryScreen(
        //     node = RenderNode(
        //         type = RenderType.TEXT,
        //         text = "Weather Module stole the screen"
        //     )
        // )


        val key = manifest.moduleId
        temp++
        if (temp > 40) temp = 24

        var icon = ""// manifest.launchIcon
        var text = ""
        val endText = "\u00b0C"
        if (temp in 26..<28) {
            icon = ""//""icons/rain.jpeg"
            text = "☔️ $temp${endText} Rainy"
        } else {
            text = "☀️ $temp${endText} Sunny"
        }

//        updateStatusBarBadge(
//            key,
//            icon,
//            text,
//            onClick = Action(
//                type = ActionType.LAUNCH_APP,
//                appId = manifest.moduleId
//            )
//        )
        updateStatusBarBadge(
            "newWeather",
            icon = "☀️",//icon,
            text = " $temp${endText}\nSunny",
            onClick = Action(
                type = ActionType.CALL_MODULE,
                appId = manifest.moduleId,
                reason = "fromWeather",
            )
        )

        updateStatusBarBadge(
            "newWeather2",
            icon = "icons/rain.jpeg",
         //   text = "  ☀️\nSunny",
            text = "Rain",
            onClick = Action(
                type = ActionType.CALL_MODULE,
                appId = manifest.moduleId,
                reason = "fromWeather",
            )
        )

        // Build the idle weather widget card
        val widgetRender = RenderNode(
            type = RenderType.CARD,
            header = RenderNode(
                type = RenderType.ROW,
                children = listOf(
                    RenderNode(
                        type = RenderType.IMAGE,

                        imageConfig = RenderImageConfig(
                            file = manifest.launchIcon,

                            shape = "ROUNDED",
                            contentScale = ImageContentScale.FIT,
                        ),
                        onClick = Action(
                           // type = ActionType.LAUNCH_APP,
                            type = ActionType.CALL_MODULE,
                            appId = manifest.moduleId,
                            reason = "fromWeather",
                        //    appId = "TestModule"
                        )
                    ),
//                    RenderNode(
//                        type = RenderType.IMAGE,
//                        file = "icons/sunny1.png",
//                        size = "SMALL",
//                        shape = "ROUNDED",
//                        contentScale = "FIT",
//                        onClick = Action(
//                            type = ActionType.LAUNCH_APP,
//                            appId = "TestModule"
//                        )
//                    ),
                    RenderNode(
                        type = RenderType.TEXT,
                        text = "$temp$endText"
                    ),
//                    RenderNode(
//                        type = RenderType.IMAGE,
//                        file = "icons/sunny1.png",
//                        size = "SMALL",
//                        shape = "ROUNDED",
//                        contentScale = "FIT",
//                        onClick = Action(
//                            type = ActionType.LAUNCH_APP,
//                            appId = "TestModule"
//                        )
//                    ),
//                    RenderNode(
//                        type = RenderType.IMAGE,
//                        file = "icons/sunny1.png",
//                        size = "SMALL",
//                        shape = "ROUNDED",
//                        contentScale = "FIT",
//                        onClick = Action(
//                            type = ActionType.LAUNCH_APP,
//                            appId = "TestModule"
//                        )
//                    ),
                )
            ),
            rows = listOf(
//                RenderNode(
//                    type = RenderType.SECTION_HEADER,
//                    text = "Today"
//                ),
                RenderNode(
                    type = RenderType.METRIC_ROW,
                    metric = RenderMetricConfig(
                        label = "High",
                        value = "27$endText"
                    )
                )
               ,
//                RenderNode(
//                    type = RenderType.ROW,
//                    children = listOf(
//                        RenderNode(type = RenderType.IMAGE, file = "icons/pay.png", size = "SMALL",
//                            onClick = Action(
//                                type = ActionType.LAUNCH_APP,
//                                appId = ""
//                            )
//
//                        ),
//                        RenderNode(type = RenderType.IMAGE, file = "icons/pay.png", size = "SMALL"),
//                        RenderNode(type = RenderType.IMAGE, file = "icons/pay.png", size = "SMALL"),
//                    )
//                )
            )
        )

        // test that widgets fill the gaps!
        updateWidget(appId = "weather", render = widgetRender, spanColumns = 1, onClick = Action( type = ActionType.LAUNCH_APP, appId = manifest.moduleId ) )
//        updateWidget(appId = "weather2", render = widgetRender, spanColumns = -1, )
//        updateWidget(appId = "weather3", render = widgetRender, spanColumns = 1, )
//        updateWidget(appId = "weather4", render = widgetRender, spanColumns = 1, )
//        updateWidget(appId = "weather5", render = widgetRender, spanColumns = 3, )
//        updateWidget(appId = "weather6", render = widgetRender, spanColumns = 1, )


//        updateWidget(appId = "weather4", render = widgetRender, spanColumns = 1,)
//        updateWidget(appId = "weather5", render = widgetRender, spanColumns = -1,)
//        updateWidget(appId = "weather6", render = widgetRender, spanColumns = 1,)


//        var basket_rows = listOf<RenderNode>();
//        val basket_row_count = 10;
//
//        // build a basket_rows list
//        for (i in 0 until basket_row_count) {
//            basket_rows += RenderNode(
//                type = RenderType.KV,
//                kvItems = listOf(
//                    KvItem(label = "High", value = "27$endText")
//                )
//            )
//        }
//
//        val basketWidget = RenderNode(
//            type = RenderType.CARD,
//            header = RenderNode(
//                type = RenderType.ROW,
//                children = listOf(
//                    RenderNode(
//                        type = RenderType.IMAGE,
//                        file = manifest.launchIcon,
//                        size = "SMALL",
//                        shape = "ROUNDED",
//                        contentScale = "FIT",
//                        onClick = Action(
//                            type = ActionType.LAUNCH_APP,
//                            appId = "TestModule"
//                        )
//                    ),
//                    RenderNode(
//                        type = RenderType.TEXT,
//                        text = "$temp$endText"
//                    ),
//
//                )
//            ),
//            rows = basket_rows
//        )
//
//        if (flip) {
//            PluginManager.updateWidget(
//                appId = "basket",
//                newRender = basketWidget,
//                spanColumns = -1,
//                section = WidgetSection.BOTTOM,
//                pinToBottom = false,
//                pinToTop = true,
//                onClick = null
//            )
//        }
//        else{
//            removeWidget("basket")
//        }
//        flip = !flip




        // When the event/update completes, remove the most recent
        // secondary screen added by this module so any underlying
        // secondary screen (or base idle) becomes visible again.
        // NOTE: This was popping other modules' secondary screens during startup.
        // Only call removeSecondaryScreen() when Weather actually owns the top screen.
        // removeSecondaryScreen()
    }

    override fun onModuleEnabled() {
//        addToLauncher(allowLaunch)
        addToLaunchBar(true)
        useCelcius = getConfigVarFromManifest("useCelsius") as Boolean;
        updateWeather();
    }
    override fun onModuleDisabled() {
        // remove anything we may have created
        addToLauncher(false)
        removeWidget("weather")
        removeWidget("weather2")
        removeWidget("weather3")
        removeWidget("weather4")
        removeWidget("weather5")
        removeWidget("weather6")

        removeStatusBarBadge(manifest.moduleId)
        removeStatusBarBadge("newWeather")
    }


    override fun onPowerUp(): ModuleResult {
        if (moduleEnabled) {
            // show a full screen on Power up for no good reason.
            return showScreen() { tr, modifier, onFinished ->
                WeatherPowerUpScreen(
                    modifier = modifier,
                    temp = temp,
                    onOk = {
                        // Done with Weather’s power-up UI, tell PayApp to move on.
                        useNoUi()
                        onFinished(ModuleResult.Continue)
                    }
                )
            }
        }
        return ModuleResult.Continue
    }
    override fun onNewConfiguration(config: JsonObject): ModuleResult {
        debug( "onNewConfig: config=$config")
        return ModuleResult.Continue
    }

    override fun onClientDisconnect(): ModuleResult {
        debug("onClientDisconnect")
        addToast(
            icon = "icons/network_wifi_online.png",
            text = "Host offline, retrying...",
            onClick = Action(type = ActionType.LAUNCH_APP, appId = manifest.moduleId),
            timeoutMs = 0
        )
        return super.onClientDisconnect()
    }

    override fun onClientConnect(): ModuleResult {
        debug("onClientConnect")
        addToast(
            icon = "icons/network_wifi_online.png",
            text = "Host online,yeahhh...",
            onClick = Action(type = ActionType.LAUNCH_APP, appId = manifest.moduleId),
            timeoutMs = 5000L
        )
        return super.onClientConnect()
    }
    override fun onHealthMessage(): Map.Entry<String, JsonObject>? {
        // Keep the badge up to date whenever health is requested
        updateWeather()

        debug("toast count ${getMyToastCount()}")

        // Build a small JSON payload for this plugin's health info
        val value = buildJsonObject { put("temp", temp) }
        return buildHealthEntry(value)
    }

    override fun onActionClicked(action: Action?) {

        updateWeather()
        debug("onActionClicked: action=$action")

    }


    // --- Launchable UI from the app launcher or App Launch Bar ---
    override val pluginUiLaunchable: PluginUiLaunchable?
        get() = object : PluginUiLaunchable {
            @Composable
            override fun Content(onExit: () -> Unit) {
                WeatherAppUi(onExit = onExit)
            }
        }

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



}
