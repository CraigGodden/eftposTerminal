package com.linkly.idlescreen.phone.components

import androidx.compose.ui.graphics.Color
import com.linkly.idlescreen.phone.app.FontWeight
import com.linkly.idlescreen.phone.app.IdleScreenLayout

fun String.toColor(): Color {
    val s = trim()
    return when {
        s.startsWith("#") -> {
            val hex = s.drop(1)
            val argb = when (hex.length) {
                6 -> "FF$hex"
                8 -> hex
                else -> "FF000000"
            }
            Color(argb.toLong(16))
        }
        s.startsWith("rgba(") -> {
            val inner = s.removePrefix("rgba(").removeSuffix(")")
            val parts = inner.split(",").map { it.trim() }
            val r = parts.getOrNull(0)?.toIntOrNull() ?: 0
            val g = parts.getOrNull(1)?.toIntOrNull() ?: 0
            val b = parts.getOrNull(2)?.toIntOrNull() ?: 0
            val a = parts.getOrNull(3)?.toFloatOrNull() ?: 1f
            Color(r, g, b, (a * 255).toInt().coerceIn(0, 255))
        }
        else -> {
            // Basic named colors for convenience in themes and overrides.
            when (s.lowercase()) {
                "black" -> Color.Black
                "white" -> Color.White
                "red"   -> Color(0xFFFF0000)
                "green" -> Color(0xFF00FF00)
                "blue"  -> Color(0xFF0000FF)
                "yellow"-> Color(0xFFFFFF00)
                else     -> Color.Black
            }
        }
    }
}

fun FontWeight.toCompose() = when (this) {
    FontWeight.Light    -> androidx.compose.ui.text.font.FontWeight.Light
    FontWeight.Normal -> androidx.compose.ui.text.font.FontWeight.Normal
    FontWeight.Medium -> androidx.compose.ui.text.font.FontWeight.Medium
    FontWeight.SemiBold -> androidx.compose.ui.text.font.FontWeight.SemiBold
    FontWeight.Bold -> androidx.compose.ui.text.font.FontWeight.Bold
    FontWeight.Black    -> androidx.compose.ui.text.font.FontWeight.Black
}

/**
 * Resolve a theme color token through the active mode's palette, following chained
 * mappings until a concrete color string (hex/rgb/rgba) is reached.
 *
 * Examples with the attached idle_theme.json:
 * - "widgetBackground" -> "background" -> "teal" -> "#00897B"
 * - "toastBackground"  -> "secondary"  -> "#45BCAA"
 */
fun IdleScreenLayout.resolveThemeColor(raw: String?, mode: String = "light"): Color? {
    if (raw.isNullOrBlank()) return null

    val colors = modes?.get(mode)?.colors ?: emptyMap()
    val visited = mutableSetOf<String>()

    fun resolveToken(token: String): String {
        var current = token.trim()
        while (true) {
            if (!visited.add(current)) {
                // Cycle detected (e.g., a -> b -> a). Bail out with the last token.
                return current
            }

            val mapped = colors[current] ?: return current
            val trimmed = mapped.trim()

            // If the mapped value already looks like a concrete color, stop here.
            if (trimmed.startsWith("#") ||
                trimmed.startsWith("rgb", ignoreCase = true)) {
                return trimmed
            }

            // Otherwise, treat it as another symbolic token and continue.
            current = trimmed
        }
    }

    val finalToken = resolveToken(raw)
    return try {
        finalToken.toColor()
    } catch (_: Exception) {
        null
    }
}
