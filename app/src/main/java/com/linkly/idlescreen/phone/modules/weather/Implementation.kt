package com.linkly.idlescreen.phone.modules.weather

import androidx.compose.runtime.Composable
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
        temp++;
        if (temp > 40) temp = 24

        var icon = "icons/sunny.png"
        var text = "";
        var endText = "\u00b0C";
        if (temp in 26..<28) {
            icon = "icons/rain.jpeg"
            text = "$temp${endText} Rainy"
        }
        else{
            text = "$temp${endText} Sunny"
        }
        updateStatusBarBadge(key, icon, text)

        // Update the idle weather widget card
        val footerText = null
        val widgetRender = RenderNode(
            type = RenderType.CARD,
            header = RenderNode(
                type = RenderType.ROW,
                children = listOf(
                    RenderNode(
                        type = RenderType.IMAGE,
                        file = "icons/sunny1.png",
                        size = "LARGE",// "SMALL", "MEDIUM", "LARGE"
                        shape = "ROUNDED",  // "CIRCLE", "ROUNDED" or empty
                        contentScale = "FIT" //"FIT", "CROP","FILL_WIDTH","FILL_HEIGHT","FILL_BOUNDS"
                    ),
                    RenderNode(
                        type = RenderType.TEXT,
                        text = "Sydney"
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
                        KvItem(label = "Now",  value = "$temp$endText"),
                        KvItem(label = "High", value = "27$endText")
                    )
                ),
                RenderNode(
                  type = RenderType.METRIC_ROW,
                    metricIcon = "icons/sunny.png",
                    metricLabel = "Now",
                    metricValue = "$temp$endText"
                ),
                RenderNode(
                    type = RenderType.PROGRESS_BAR,
                    text = "progress_bar",
                    value = temp.toDouble(),
                    showRangeLabels = true,
                    minValue = -10.0,
                    maxValue = 40.0
                )
            ),
            footer = RenderNode(
                type = RenderType.TEXT,
                text = footerText
            )
        )

        // appId must match the widget's appId in idle_payload.json
        updateWidget("weather", widgetRender)


    }
    override fun extractVarsFromConfig() {
        // No custom vars yet for Weather; config flags are handled in base.
    }

    override fun onAfterPowerUp(): PluginResult {
        // Respect config-driven flags (allowLaunch, quick launch, etc.)
        addToLauncher(allowLaunch)

        // By default, don't put Weather into the status bar quick launch.
        allowQuickLaunch = false

        updateWeather();
        return PluginResult.Continue
    }

    override fun onHealthMessageBuild(): Map.Entry<String, JsonObject>? {
        // Keep the badge up to date whenever health is requested
        updateWeather()

        // Build a small JSON payload for this plugin's health info
        val value = buildJsonObject {
            put("temp", temp)
        }

        // Key the entry by this plugin's ID so the host can nest it under modules.<pluginId>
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
}
