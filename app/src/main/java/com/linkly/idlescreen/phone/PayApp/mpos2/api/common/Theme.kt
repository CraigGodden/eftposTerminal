@file:Keep

package com.linkly.companion.api.common

import android.annotation.SuppressLint
import androidx.annotation.Keep
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

// util function to parse a JSON string into a Theme object
fun parseTheme(json: String): Theme {
    // Note. Due to the constant changing of the theme structure, we ignore unknown keys to avoid breaking.
    val jsonConfig = Json { ignoreUnknownKeys = true }
    return jsonConfig.decodeFromString(Theme.serializer(), json)
}

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class Theme(
    var theme: ThemeData? = null,
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class ThemeData(
    var name: String? = null,
    var modes: ThemeModes? = null,
    var typography: Typography? = null,
    var branding: Branding? = null,
)

@Serializable
data class ThemeModes(
    var light: ThemeMode? = null,
    var dark: ThemeMode? = null,
)

@Serializable
data class ThemeMode(
    var colors: ThemeColors? = null,
)

@Serializable
data class ThemeColors(
    var primary: String? = null,
    var onPrimary: String? = null,
    var secondary: String? = null,
    var onSecondary: String? = null,
    var background: String? = null,
    var onBackground: String? = null,
    var surface: String? = null,
    var onSurface: String? = null,
    var error: String? = null,
    var onError: String? = null,
    var success: String? = null,
    var onSuccess: String? = null,
    var warning: String? = null,
    var onWarning: String? = null,
    var info: String? = null,
    var onInfo: String? = null,
    var divider: String? = null,
    var border: String? = null,
    var focus: String? = null,
    var disabled: String? = null,
    var onDisabled: String? = null,
    var overlay: String? = null,
    var scrim: String? = null,
    var button: String? = null,
    var buttonText: String? = null,
    var inputBackground: String? = null,
    var inputText: String? = null,
    var inputBorder: String? = null,
    var inputPlaceholder: String? = null,
    var statusBar: String? = null,
    var statusBarText: String? = null,
    var approved: String? = null,
    var onApproved: String? = null,
    var declined: String? = null,
    var onDeclined: String? = null,
    var signature: String? = null,
    var onSignature: String? = null,
    var cancelled: String? = null,
    var onCancelled: String? = null,
    var timeout: String? = null,
    var onTimeout: String? = null,
)

@Serializable
data class Typography(
    var fontFamily: String? = null,
    var styles: TypographyStyles? = null,
)

@Serializable
data class TypographyStyles(
    var displayLarge: TextStyle? = null,
    var headlineLarge: TextStyle? = null,
    var titleMedium: TextStyle? = null,
    var bodyLarge: TextStyle? = null,
    var bodyMedium: TextStyle? = null,
    var labelSmall: TextStyle? = null,
    var button: TextStyle? = null,
)

@Serializable
data class TextStyle(
    var fontSize: String? = null,
    var fontWeight: String? = null,
    var lineHeight: String? = null,
    var letterSpacing: String? = null,
)

@Serializable
data class Branding(
    var logoPath: String? = null,
    var logoPosition: String? = null,
    var splashScreen: SplashScreen? = null,
    var merchantName: String? = null,
    var brandTagline: String? = null,
)

@Serializable
data class SplashScreen(
    var enabled: Boolean? = null,
    var backgroundColor: String? = null,
    var logoSize: LogoSize? = null,
    var displayDurationMs: Int? = null,
)

@Serializable
data class LogoSize(
    var width: Int? = null,
    var height: Int? = null,
)
