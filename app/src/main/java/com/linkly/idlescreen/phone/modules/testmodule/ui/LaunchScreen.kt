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
                        Button(onClick = { showAltScreen = true }) {
                            Text("Alt screen")
                        }
                        Button(onClick = { currentScreen = 2 }) {
                            Text("Screen 2")
                        }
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
