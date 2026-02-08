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
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlin.collections.joinToString
import kotlin.collections.orEmpty
import android.content.Context
import kotlinx.serialization.decodeFromString

class MainActivity : ComponentActivity() {


    // Load theme assets and return the decoded theme + raw JSON; nulls mean assets not found.
    private fun loadThemeFromAssets(context: Context): Pair<IdleScreenLayout?, String?> {
        val json = Json { ignoreUnknownKeys = true }

        fun mergeJsonPatch(base: JsonElement, patch: JsonElement): JsonElement {
            if (patch !is JsonObject) return patch
            if (base !is JsonObject) return patch

            val merged = base.toMutableMap()
            for ((key, patchValue) in patch) {
                val baseValue = merged[key]
                merged[key] = if (baseValue != null) {
                    mergeJsonPatch(baseValue, patchValue)
                } else {
                    patchValue
                }
            }
            return JsonObject(merged)
        }

        fun readAssetByFileNameOrPath(vararg namesOrPaths: String): String? {
            // Only try the provided names/paths; no traversal.
            for (candidate in namesOrPaths) {
                try {
                    context.assets.open(candidate).bufferedReader().use { return it.readText() }
                } catch (_: IOException) {
                    // try next
                }
            }
            return null
        }

        val orbitTypography = readAssetByFileNameOrPath(
            "idle/orbitTypography.json",
        )
        val orbitThemeRaw = readAssetByFileNameOrPath(
            "idle/orbitTheme.json",
        ) ?: return null to null

        val orbitThemePatchRaw = readAssetByFileNameOrPath(
            "idle/orbitThemePatch.json",
        )

        // add orbitTypography as a node in orbitTheme when available
        val orbitTheme = if (orbitTypography != null && orbitThemeRaw.contains("\"typography\":")) {
            orbitThemeRaw.replace("\"typography\":", "\"typography\":$orbitTypography,")
        } else {
            orbitThemeRaw
        }

        val themeElem = Json.parseToJsonElement(orbitTheme)
        val patchedElem = if (!orbitThemePatchRaw.isNullOrBlank()) {
            val patchElem = try {
                Json.parseToJsonElement(orbitThemePatchRaw)
            } catch (_: Exception) {
                null
            }
            if (patchElem != null) mergeJsonPatch(themeElem, patchElem) else themeElem
        } else {
            themeElem
        }

        val finalThemeString = json.encodeToString(JsonElement.serializer(), patchedElem)
        val decodedTheme = json.decodeFromJsonElement(IdleScreenLayout.serializer(), patchedElem)

        return decodedTheme to finalThemeString
    }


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
