package com.linkly.idlescreen.phone.modules.multiacquirer.ui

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

/**
 * Simple standalone launch screen for the MultiAcquirer module.
 * Mirrors the behaviour of TestModuleAppUi but with its own title
 * and text so each module can have an independent app UI.
 */
@Composable
fun MultiAcquirerAppUi(onExit: () -> Unit) {
    val (currentScreen, setCurrentScreen) = remember { mutableStateOf(1) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF2D3F6F)),
        contentAlignment = Alignment.Center
    ) {
        when (currentScreen) {
            1 -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Text(
                        text = "MultiAcquirer App",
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
                        Button(onClick = { setCurrentScreen(2) }) {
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
                        text = "MultiAcquirer App - Screen 2",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White
                    )
                    Text(
                        text = "You navigated to Screen 2 inside MultiAcquirer.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White,
                        modifier = Modifier.padding(top = 8.dp, bottom = 16.dp)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(onClick = { setCurrentScreen(1) }) {
                            Text("Back")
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

