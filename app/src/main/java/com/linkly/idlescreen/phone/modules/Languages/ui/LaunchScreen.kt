package com.linkly.idlescreen.phone.modules.Languages.ui
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.linkly.idlescreen.phone.app.LaunchableScreenBase
import com.linkly.idlescreen.phone.app.ScreenSection
import com.linkly.idlescreen.phone.app.TextStyle
import com.linkly.idlescreen.phone.app.ThemedText
import com.linkly.idlescreen.phone.app.getDefaultTextStyle
import com.linkly.idlescreen.phone.app.resolveTextStyle
import com.linkly.idlescreen.phone.plugin.BaseModule.Companion.LocalTheme
import com.linkly.idlescreen.phone.plugin.PluginManager



/**
 * Simple standalone launch screen for the Weather module
 */
@Composable
fun LanguagesAppUi(onExit: () -> Unit) {
    val theme = LocalTheme.current
    fun resolveTextStyleRef( ref: String?, fallback: TextStyle? = null ): TextStyle {
        return theme.resolveTextStyle(ref)
            ?: fallback
            ?: getDefaultTextStyle()
    }

    val (currentScreen, setCurrentScreen) = remember { mutableStateOf(1) }



    //------ Derive our Launchable from the Built-in Themed Launcbable ScreenBase
    // - we get a common Launchable look and feel that is theme defined by using this
    // - We subscribe to callbacks to draw our body
    val screenBody = LaunchableScreenBase()
    screenBody.setDebugBoxEnabled(true)

    // Force a callback For the Header
    screenBody.addSection(sectionName = ScreenSection.HEADER,
        renderer = { section, m, w, h ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(24.dp)
            ) {

                ThemedText(
                    text = "title",
                    style = resolveTextStyleRef("bodyWhite"),
                    modifier = Modifier.padding(top = 8.dp, bottom = 16.dp)
                )
            }

        }
    )
    // Force a callback For the BODY
    screenBody.addSection(sectionName = ScreenSection.BODY,
        renderer = { section, m, w, h ->
            Box(
                modifier = Modifier
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                when (currentScreen) {
                    1 -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(24.dp)
                        ) {

                            ThemedText(
                                text = "title",
                                style = resolveTextStyleRef("bodyWhite"),
                                modifier = Modifier.padding(top = 8.dp, bottom = 16.dp)
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Button(onClick = onExit) { Text("OK") }
                                Button(onClick = { setCurrentScreen(2) }) { Text("More") }
                            }
                        }
                    }

                    2 -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(24.dp)
                        ) {
                            Text(
                                text = "Weather App - Screen 2",
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color.White
                            )
                            Text(
                                text = "Extra weather info demo screen.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White,
                                modifier = Modifier.padding(top = 8.dp, bottom = 16.dp)
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Button(onClick = { setCurrentScreen(1) }) { Text("Back") }
                                Button(onClick = onExit) { Text("Exit") }
                            }
                        }
                    }
                }
            }
        }
    )
    screenBody.addSection(sectionName = ScreenSection.FOOTER,
        renderer = { section, m, w, h ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(24.dp)
            ) {

                ThemedText(
                    text = "footer",
                    style = resolveTextStyleRef("bodyWhite"),
                    modifier = Modifier.padding(top = 8.dp, bottom = 16.dp)
                )
            }

        }
    )



    screenBody.RenderBody(Modifier, onCancel = { onExit() })


}

