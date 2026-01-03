package com.linkly.idlescreen.phone.modules.weather.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.linkly.idlescreen.phone.plugin.ModuleResult
import kotlinx.coroutines.delay

// Simple composable used by Weather's FullScreenDisplay for power-up UI.
@Composable
fun WeatherPowerUpScreen(
    modifier: Modifier = Modifier,
    temp: Int,
    onOk: () -> Unit
) {

    LaunchedEffect(Unit)
    {
        delay(1000L)
        onOk()
    }
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF101522)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Weather",
                color = Color.White,
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                text = "Current: ${temp}\u00b0C",
                color = Color.White,
                style = MaterialTheme.typography.titleLarge
            )

            Button(onClick = onOk) {
                Text("OK")
            }
        }
    }
}