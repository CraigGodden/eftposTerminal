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
import com.linkly.idlescreen.phone.app.TextStyle
import com.linkly.idlescreen.phone.app.ThemedText
import com.linkly.idlescreen.phone.app.asComposeTextStyle
import com.linkly.idlescreen.phone.app.getDefaultTextStyle
import com.linkly.idlescreen.phone.app.resolveBaseTextStyleFromRef
import com.linkly.idlescreen.phone.app.resolveColor
import com.linkly.idlescreen.phone.app.resolveTextStyle
import com.linkly.idlescreen.phone.plugin.PluginManager


fun resolveTextStyleRef( ref: String?, fallback: TextStyle? = null ): TextStyle {
    return PluginManager.getTheme()?.resolveTextStyle(ref)
        ?: fallback
        ?: getDefaultTextStyle()
}
/**
 * Simple standalone launch screen for the Weather module
 */
@Composable
fun LanguagesAppUi(onExit: () -> Unit) {
    val (currentScreen, setCurrentScreen) = remember { mutableStateOf(1) }

    val theme = PluginManager.getTheme()
        Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF263238)),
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

