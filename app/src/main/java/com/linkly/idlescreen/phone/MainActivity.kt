package com.linkly.idlescreen.phone

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.linkly.idlescreen.phone.app.IdleScreen
import com.linkly.idlescreen.phone.app.IdleScreenLayout
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.material3.Text
import androidx.compose.ui.platform.LocalContext
import com.linkly.idlescreen.phone.PayApp.PayCfg
import kotlinx.serialization.json.Json
import java.io.IOException

import com.linkly.idlescreen.phone.app.toMaterialColorScheme
import com.linkly.idlescreen.phone.app.toMaterialTypography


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
                            val json = Json { ignoreUnknownKeys = true }

                            fun readAssetByFileNameOrPath(vararg namesOrPaths: String): String {
                                // 1) Try direct open using the provided names/paths
                                for (candidate in namesOrPaths) {
                                    try {
                                        context.assets.open(candidate).bufferedReader().use { return it.readText() }
                                    } catch (_: IOException) {
                                        // try next
                                    }
                                }

                                // 2) If not found, search assets directory tree (up to 2 levels deep) by filename
                                fun listDir(dir: String): List<String> =
                                    try { context.assets.list(dir)?.toList().orEmpty() } catch (_: Throwable) { emptyList() }

                                val roots = listDir("")
                                val dirs1 = roots.filter { it.contains('.') == false } // heuristic: no dot => likely folder

                                // root-level filename match
                                for (entry in roots) {
                                    if (namesOrPaths.any { it.substringAfterLast('/') == entry }) {
                                        try {
                                            context.assets.open(entry).bufferedReader().use { return it.readText() }
                                        } catch (_: IOException) {
                                            // continue
                                        }
                                    }
                                }

                                // one-level deep
                                for (d1 in dirs1) {
                                    val entries1 = listDir(d1)
                                    for (e1 in entries1) {
                                        val path1 = "$d1/$e1"
                                        if (namesOrPaths.any { it.substringAfterLast('/') == e1 }) {
                                            try {
                                                context.assets.open(path1).bufferedReader().use { return it.readText() }
                                            } catch (_: IOException) {
                                                // continue
                                            }
                                        }
                                    }
                                }

                                // two-level deep
                                for (d1 in dirs1) {
                                    val entries1 = listDir(d1)
                                    val dirs2 = entries1.filter { it.contains('.') == false }
                                    for (d2 in dirs2) {
                                        val entries2 = listDir("$d1/$d2")
                                        for (e2 in entries2) {
                                            val path2 = "$d1/$d2/$e2"
                                            if (namesOrPaths.any { it.substringAfterLast('/') == e2 }) {
                                                try {
                                                    context.assets.open(path2).bufferedReader().use { return it.readText() }
                                                } catch (_: IOException) {
                                                    // continue
                                                }
                                            }
                                        }
                                    }
                                }

                                throw IOException("Could not find asset(s): "+namesOrPaths.joinToString())
                            }

                            // Prefer the explicit idle/ paths first so we always
                            // load the theme/payload that contain advertising.
                            val themeJson = readAssetByFileNameOrPath(
                                "idle/idle_theme.json",
                                "idle_theme.json",
                                "idle_layout.json",
                                "theme.json",
                                "layout.json",
                                "config/idle_theme.json",
                                "config/idle_layout.json",
                                "config/theme.json",
                                "config/layout.json"
                            )
                            val payloadJson = readAssetByFileNameOrPath(
                                "idle/idle_payload1.json",
                                "idle_payload.json",
                                "payload.json",
                                "config/idle_payload.json",
                                "config/payload.json"
                            )
                            theme = json.decodeFromString(themeJson)
                            PayCfg.theme = theme
                            PayCfg.rawThemeJson = themeJson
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
                            val colorScheme = idleTheme.toMaterialColorScheme(mode = "light")
                            val typography = idleTheme.toMaterialTypography()

                            // Re-wrap IdleScreen in a MaterialTheme that reflects the
                            // colors/typography defined in idle_theme.json.
                            MaterialTheme(
                                colorScheme = colorScheme,
                                typography = typography
                            ) {
                                Surface {
                                    IdleScreen(theme = idleTheme)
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
