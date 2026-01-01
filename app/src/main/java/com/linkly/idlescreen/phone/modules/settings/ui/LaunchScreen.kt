package com.linkly.idlescreen.phone.modules.settings.ui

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
import com.linkly.idlescreen.phone.plugin.PayAppModuleRegistry

/**
 * Simple standalone launch screen for the Settings module
 */
@Composable
fun SettingsAppUi(onExit: () -> Unit) {
    val (currentScreen, setCurrentScreen) = remember { mutableStateOf(1) }
    val (showTmsScreen, setShowTmsScreen) = remember { mutableStateOf(false) }


    val modules = PayAppModuleRegistry.modules

    if (showTmsScreen) {
        // Show full-screen TMS Logon UI
        TmsLogonScreen(onExit = { setShowTmsScreen(false) })
        return
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF394B6A)),
        contentAlignment = Alignment.Center
    ) {
        when (currentScreen) {
            1 -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Text(
                        text = "Settings App",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White
                    )
                    Text(
                        text = "Demo Settings module screen",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White,
                        modifier = Modifier.padding(top = 8.dp, bottom = 16.dp)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(onClick = onExit) { Text("OK") }
                        Button(onClick = { setCurrentScreen(2) }) { Text("More") }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = { setShowTmsScreen(true) }) {
                        Text("TMS Logon")
                    }
                }
            }
            2 -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Text(
                        text = "Settings App - Screen 2",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White
                    )
                    Text(
                        text = "Extra settings demo screen.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White,
                        modifier = Modifier.padding(top = 8.dp, bottom = 16.dp)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(onClick = { setCurrentScreen(1) }) { Text("Back") }
                        Button(onClick = onExit) { Text("Exit") }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = { setShowTmsScreen(true) }) {
                        Text("TMS Logon")
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = {
                        modules.forEachIndexed { index, module ->
                            val engine = module.enginePlugin ?: return@forEachIndexed
                            engine.onClientConnect();
                        }
                    }) {
                        Text("Toggle Pos Connected")
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = {
                        modules.forEach { module ->
                            val engine = module.enginePlugin
                            engine?.onClientDisconnect();
                        }
                    }) {
                        Text("Toggle Pos DisConnected")
                    }
                }
            }
        }
    }
}
