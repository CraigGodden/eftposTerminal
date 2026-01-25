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
        else -> Color.Black
    }
}

fun FontWeight.toCompose() = when (this) {
    FontWeight.Normal -> androidx.compose.ui.text.font.FontWeight.Normal
    FontWeight.Medium -> androidx.compose.ui.text.font.FontWeight.Medium
    FontWeight.SemiBold -> androidx.compose.ui.text.font.FontWeight.SemiBold
    FontWeight.Bold -> androidx.compose.ui.text.font.FontWeight.Bold
}

/**
 * Resolve a color string that may be either a literal (e.g. "#RRGGBB", "rgba(...)"),
 * or a palette key from IdleScreenLayout.modes[mode].colors (e.g. "secondary").
 */
fun IdleScreenLayout.resolveThemeColor(raw: String?, mode: String = "light"): Color? {
    if (raw.isNullOrBlank()) return null

    // First, see if this raw string is a key in the current mode palette.
    val palette = modes?.get(mode)?.colors.orEmpty()
    val fromPalette = palette[raw]

    return try {
        when {
            fromPalette != null -> fromPalette.toColor()
            else                -> raw.toColor()
        }
    } catch (_: IllegalArgumentException) {
        null
    }
}
