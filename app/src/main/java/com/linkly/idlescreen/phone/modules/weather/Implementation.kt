package com.linkly.idlescreen.phone.modules.weather

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.linkly.idlescreen.phone.PayApp.TransRec
import com.linkly.idlescreen.phone.PayApp.plugin.PayAppBasePlugin
import com.linkly.idlescreen.phone.PayApp.plugin.PluginManifestInterface
import com.linkly.idlescreen.phone.PayApp.plugin.PluginResult
import com.linkly.idlescreen.phone.PayApp.plugin.PluginUiLaunchable
import com.linkly.idlescreen.phone.idle.KvItem
import com.linkly.idlescreen.phone.idle.RenderNode
import com.linkly.idlescreen.phone.idle.RenderType
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.util.AbstractMap

/**
 * Weather module implementation, cloned from Settings and adjusted.
 */
class Weather : PayAppBasePlugin() {

    override val pluginManifest: PluginManifestInterface = WeatherManifest()

    private var temp: Int = 23


    private fun updateWeather()
    {
        val key = pluginManifest.pluginId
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
        updateStatusBarBadge(key, icon, text)

        // Build the idle weather widget card
        val widgetRender = RenderNode(
            type = RenderType.CARD,
            // onClick is not a property of RenderNode; click behavior is
            // defined on the WidgetPayload via updateWidgetWithClick.
            header = RenderNode(
                type = RenderType.ROW,
                children = listOf(
                    RenderNode(
                        type = RenderType.IMAGE,
                        file = "icons/sunny1.png",
                        size = "SMALL",
                        shape = "ROUNDED",
                        contentScale = "FIT"
                    ),
                    RenderNode(
                        type = RenderType.TEXT,
                        text = "$temp$endText"
                    )
                )
            ),
            rows = listOf(
                RenderNode(
                    type = RenderType.SECTION_HEADER,
                    text = "Today"
                ),
                RenderNode(
                    type = RenderType.KV,
                    kvItems = listOf(
                        KvItem(label = "High", value = "27$endText")
                    )
                )
            )
        )

        // Ensure the weather widgets are clickable and launch this module when tapped.
        // appId must match the widget's appId in idle_payload.json (e.g. "weather").
        updateWidget(
            appId = "weather",
            render = widgetRender,
            onClick = com.linkly.idlescreen.phone.idle.Action(
                type = com.linkly.idlescreen.phone.idle.ActionType.LAUNCH_APP,
                appId = pluginManifest.pluginId
            )
        )
        // If you want the second small widget to behave identically, update it too:
        updateWidget(
            appId = "weather2",
            render = widgetRender,
            onClick = com.linkly.idlescreen.phone.idle.Action(
                type = com.linkly.idlescreen.phone.idle.ActionType.LAUNCH_APP,
                appId = pluginManifest.pluginId
            )
        )
    }
    override fun extractVarsFromConfig() {

        // extract any custom vars for this module form the config.

        // setup our UI
        setupUI()

    }

    private fun setupUI()
    {
        Log.d("Weather", "Enabled = : $moduleEnabled")
        allowQuickLaunch = false

        if (moduleEnabled) {
            addToLauncher(allowLaunch)
            updateWeather();
        }
        else {
            // remove anything we may have created
            addToLauncher(false)
            removeWidget("weather")
            removeWidget("weather2")
            removeStatusBarBadge(pluginManifest.pluginId)
        }
    }
    override fun onAfterPowerUp(): PluginResult {

        if (moduleEnabled) {
            // show a full screen on Power up for no good reason.
            useFullScreenUi()
        }
        return PluginResult.Continue
    }


    override fun onAfterNewConfig(config: JsonObject): PluginResult {
        Log.d("Weather", "onAfterNewConfig: config=$config")
        return PluginResult.Continue
    }
    override fun onHealthMessageBuild(): Map.Entry<String, JsonObject>? {
        // Keep the badge up to date whenever health is requested
        updateWeather()

        // Build a small JSON payload for this plugin's health info
        val value = buildJsonObject { put("temp", temp) }
        return AbstractMap.SimpleEntry(pluginManifest.pluginId, value)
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
        onFinished: (PluginResult) -> Unit
    ) {
        WeatherPowerUpScreen(
            modifier = modifier,
            temp = temp,
            onOk = {
                // Done with Weather’s power-up UI, tell PayApp to move on.
                useNoUi()
                onFinished(PluginResult.Continue)
            }
        )
    }
}

// Simple composable used by Weather's FullScreenDisplay for power-up UI.
@Composable
fun WeatherPowerUpScreen(
    modifier: Modifier = Modifier,
    temp: Int,
    onOk: () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF101522)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Weather",
                color = Color.White,
                style = androidx.compose.material3.MaterialTheme.typography.headlineMedium
            )
            Text(
                text = "Current: ${temp}\u00b0C",
                color = Color.White,
                style = androidx.compose.material3.MaterialTheme.typography.titleLarge
            )

            Button(onClick = onOk) {
                Text("OK")
            }
        }
    }
}
