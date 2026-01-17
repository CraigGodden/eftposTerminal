package com.linkly.idlescreen.phone.modules.weather

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.linkly.idlescreen.phone.PayApp.TransRec
import com.linkly.idlescreen.phone.idle.Action
import com.linkly.idlescreen.phone.idle.ActionType
import com.linkly.idlescreen.phone.plugin.PayAppBaseModule
import com.linkly.idlescreen.phone.plugin.ModuleManifestInterface
import com.linkly.idlescreen.phone.plugin.ModuleResult
import com.linkly.idlescreen.phone.plugin.PluginUiLaunchable
import com.linkly.idlescreen.phone.idle.KvItem
import com.linkly.idlescreen.phone.idle.RenderNode
import com.linkly.idlescreen.phone.idle.RenderType
import com.linkly.idlescreen.phone.modules.weather.ui.WeatherAppUi
import com.linkly.idlescreen.phone.modules.weather.ui.WeatherPowerUpScreen
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class Weather : PayAppBaseModule() {

    override val manifest: ModuleManifestInterface = WeatherManifest()

    private var useCelcius = true;
    private var temp: Int = 23
    private fun updateWeather()
    {
        val key = manifest.moduleId
        temp++
        if (temp > 40) temp = 24

        var icon = "icons/sunny.png"
        var text = ""
        val endText = "\u00b0C"
        if (temp in 26..<28) {
            icon = "icons/rain.jpeg"
            text = "$temp${endText} Rainy"
        } else {
            text = "$temp${endText} Sunny"
        }

        updateStatusBarBadge(
            key,
            icon,
            text,
            onClick = Action(
                type = ActionType.LAUNCH_APP,
                appId = manifest.moduleId
            )
        )
        updateStatusBarBadge(
            "newWeather",
            icon,
            text,
            onClick = Action(
                type = ActionType.LAUNCH_APP,
                appId = manifest.moduleId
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
                        file = "icons/sunny1.png",
                        size = "SMALL",
                        shape = "ROUNDED",
                        contentScale = "FIT",
                        onClick = Action(
                            type = ActionType.LAUNCH_APP,
                            appId = "TestModule"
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
                    type = RenderType.KV,
                    kvItems = listOf(
                        KvItem(label = "High", value = "27$endText")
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

        // Ensure the weather widgets are clickable and launch this module when tapped.
        // appId must match the widget's appId in idle_payload.json (e.g. "weather").
        updateWidget(appId = "weather", render = widgetRender, spanColumns = 1, onClick = Action( type = ActionType.LAUNCH_APP, appId = manifest.moduleId ) )
        updateWidget(appId = "weather2", render = widgetRender, spanColumns = -1, )
        updateWidget(appId = "weather3", render = widgetRender, spanColumns = 1, )
        updateWidget(appId = "weather4", render = widgetRender, spanColumns = 1,)
        updateWidget(appId = "weather5", render = widgetRender, spanColumns = -1,)
        updateWidget(appId = "weather6", render = widgetRender, spanColumns = 1,)
    }

    override fun onModuleEnabled() {
        allowQuickLaunch = false
        addToLauncher(allowLaunch)

        useCelcius = getConfigVarFromManifest("useCelsius") as Boolean;


        updateWeather();
    }
    override fun onModuleDisabled() {
        // remove anything we may have created
        addToLauncher(false)
        removeWidget("weather")
        removeWidget("weather2")
        removeStatusBarBadge(manifest.moduleId)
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
