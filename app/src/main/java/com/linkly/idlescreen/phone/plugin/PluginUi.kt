package com.linkly.idlescreen.phone.plugin

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier


// Interface for plugins if they have a launchable component.
interface PluginUiLaunchable {
    @Composable
    fun Content(modifier: Modifier,onExit: (Boolean) -> Unit)
}
interface PluginUiShowScreen {
    @Composable
    fun Content( modifier: Modifier, onExit: (Boolean) -> Unit)
}

// Our ui interface for plugins.
interface PluginUi