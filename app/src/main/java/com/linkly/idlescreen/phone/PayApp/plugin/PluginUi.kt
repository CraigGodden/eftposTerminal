package com.linkly.idlescreen.phone.PayApp.plugin

import androidx.compose.runtime.Composable

// Interface for plugins if they have a launchable component.
interface PluginUiLaunchable {
    @Composable
    fun Content(onExit: () -> Unit)
}

// Our ui interface for plugins.
interface PluginUi