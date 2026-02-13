package com.linkly.idlescreen.phone

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.linkly.idlescreen.phone.app.softpos.SoftPosIdleScreen
import com.linkly.idlescreen.phone.app.IdleScreenLayout
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.material3.Text
import androidx.compose.ui.platform.LocalContext
import com.linkly.idlescreen.phone.PayApp.PayAppService
import com.linkly.idlescreen.phone.PayApp.PayCfg
import com.linkly.idlescreen.phone.app.toMaterialColorScheme
import com.linkly.idlescreen.phone.app.toMaterialTypography
import kotlin.collections.joinToString
import kotlin.collections.orEmpty

import  com.linkly.idlescreen.phone.app.loadThemeFromAssets



class App : Application() {
    override fun onCreate() {
        super.onCreate()
        PayAppService.start(this)
    }
}
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            // Outer default MaterialTheme just to have something while loading.
            MaterialTheme {
                Surface {
                    val context = LocalContext.current

                    var theme: IdleScreenLayout? by remember { mutableStateOf(null) }
                    var error: String? by remember { mutableStateOf(null) }

                    LaunchedEffect(Unit) {
                        try {
                            val (loadedTheme, rawTheme) = loadThemeFromAssets(context)
                            if (loadedTheme != null && rawTheme != null) {
                                theme = loadedTheme
                                PayCfg.theme = loadedTheme
                                PayCfg.rawThemeJson = rawTheme
                            } else {
                                error = "Theme asset not found; app will continue without it."
                            }
                        } catch (t: Throwable) {
                            val availableAssets = try {
                                context.assets.list("")?.toList().orEmpty()
                            } catch (_: Throwable) {
                                emptyList()
                            }
                            error = (t.message ?: t.toString()) +
                                "\nAvailable assets: " + (if (availableAssets.isEmpty()) "<none>" else availableAssets.joinToString())
                        }
                    }

                    when {
                        error != null -> Text("Failed to load IdleScreen assets:\n$error")

                        theme != null -> {
                            val idleTheme = theme!!
                            val colorScheme = idleTheme.toMaterialColorScheme()
                            val typography = idleTheme.toMaterialTypography()

                            // Re-wrap IdleScreen in a MaterialTheme that reflects the
                            // colors/typography defined in idle_theme.json.
                            MaterialTheme(
                                colorScheme = colorScheme,
                                typography = typography
                            ) {
                                Surface {
                                    SoftPosIdleScreen(theme = idleTheme)
                                }
                            }
                        }

                        else -> Text("Loading…")
                    }
                }
            }
        }
    }
}
