package com.linkly.payment.plugin

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.linkly.idlescreen.phone.PayApp.plugin.PluginUiLaunchable


data class AppIcon(
    val id: String,
    val label: String,
    val iconResource: Int? = null,
    val iconVector: ImageVector? = null
)

interface PluginUiLauncherComposable: PluginUiLaunchable {
    val appIcon: AppIcon

    // Composable entry for anything that is launchable.
    @Composable
    fun Content(modifier: Modifier, onBack: (Boolean) -> Unit, onNavigate: (String) -> Unit)
}

// Extension function to cast PluginUiLaunchable to PluginUiLauncherComposable
fun PluginUiLaunchable.asLaunchableComposable(): PluginUiLauncherComposable {
    return this as PluginUiLauncherComposable
}