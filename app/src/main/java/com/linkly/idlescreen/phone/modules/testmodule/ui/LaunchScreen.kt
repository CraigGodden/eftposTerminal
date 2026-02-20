package com.linkly.idlescreen.phone.modules.testmodule.ui

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.linkly.idlescreen.phone.app.Action
import com.linkly.idlescreen.phone.app.ActionType
import com.linkly.idlescreen.phone.app.RenderIconEmojiConfig
import com.linkly.idlescreen.phone.app.RenderMetricConfig
import com.linkly.idlescreen.phone.app.RenderNode
import com.linkly.idlescreen.phone.app.RenderTextConfig
import com.linkly.idlescreen.phone.app.RenderType
import com.linkly.idlescreen.phone.app.RenderWidget
import com.linkly.idlescreen.phone.app.TextAlignment
import com.linkly.idlescreen.phone.app.ThemedText
import com.linkly.idlescreen.phone.app.WidgetPayload
import com.linkly.idlescreen.phone.app.getDefaultTextStyle
import com.linkly.idlescreen.phone.app.lang
import com.linkly.idlescreen.phone.plugin.BaseModule.Companion.LocalModule
import com.linkly.idlescreen.phone.plugin.BaseModule.Companion.getLanguageString
import com.linkly.idlescreen.phone.plugin.PluginManager
import kotlinx.coroutines.delay

/**
 * Simple standalone screen for TestModule that can be launched from
 * the bottom LaunchBar or from the AppLauncher. It can also switch to
 * a second internal screen ("Screen 2") when the corresponding button
 * is pressed.
 */
@Composable
fun TestModuleAppUi(
    onExit: () -> Unit,
    onLaunchFullScreen: () -> Unit = {},
) {
    var currentScreen by remember { mutableStateOf(1) }
    var showAltScreen by remember { mutableStateOf(false) }

    val theme = PluginManager.getTheme()

    val widgetRender = RenderNode(
        type = RenderType.CARD,
        header = RenderNode(
            type = RenderType.ROW,
            children = listOf(
                RenderNode(
                    type = RenderType.ICON,
                    icon = RenderIconEmojiConfig(
                        icon = "🚗",
                        iconSizeDp = 64,
                        greyedOut = true,
                        rotationDegrees = 28f,
                        onClick = Action(
                            type = ActionType.CALL_MODULE,
                            appId = LocalModule.current,
                            reason = "fromWeather2",
                        )
                    )

                )
            )
        ),
        rows = listOf(
            RenderNode(
                type = RenderType.METRIC_ROW,
                metric = RenderMetricConfig(
                    label = "High",
                    value = "27°C",
                )
            )

        )
    )



    val demoWidget = remember {
        WidgetPayload(
            appId = "testmodule_demo_widget",
            spanColumns = 1,
            onClick = Action(ActionType.CALL_MODULE, reason = "DemoWidgetClick"),
            render = widgetRender,

        )
    }

    if (showAltScreen) {
        TestModuleAltScreen(
            onBack = { showAltScreen = false },
            onExit = onExit,
        )
        return
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1E3A5F)),
        contentAlignment = Alignment.Center
    ) {
        when (currentScreen) {
            1 -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Text(
                        text = "Test Module App",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White
                    )
                    Text(
                        text = "Launched from LaunchBar/AppLauncher",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White,
                        modifier = Modifier.padding(top = 8.dp, bottom = 16.dp)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(onClick = onExit) {
                            Text("OK")
                        }
                        Button(onClick = onExit) {
                            ThemedText(
                                text = "cancel",
                              //  text = "cancel".lang(),
                            )

                        }
                        Button(onClick = { showAltScreen = true }) {
                            Text("Alt screen")
                        }
                        Button(onClick = { currentScreen = 2 }) {
                            Text("Screen 2")
                        }
                    }

                    if (theme != null) {
                        Spacer(Modifier.height(16.dp))
                        RenderWidget(
                            widget = demoWidget,
                            theme = theme,
                        //    dispatch = { action ->  PluginManager.dispatch(action)},
                            modifier = Modifier
                              //  .wrapContentSize()
                                .widthIn(max = 120.dp)
                                .heightIn(min = 80.dp),
                            contentPadding = 12.dp,
                        )
                    }
                }
            }
            2 -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Text(
                        text = "Test Module App - Screen 2",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White
                    )
                    Text(
                        text = "You navigated to Screen 2 inside TestModule.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White,
                        modifier = Modifier.padding(top = 8.dp, bottom = 16.dp)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(onClick = { currentScreen = 1 }) {
                            Text("Back")
                        }
                        Button(onClick = { showAltScreen = true }) {
                            Text("Alt screen")
                        }
                        Button(onClick = onExit) {
                            Text("Exit")
                        }
                    }
                }
            }
        }
    }
}






