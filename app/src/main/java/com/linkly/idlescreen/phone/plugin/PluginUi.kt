package com.linkly.idlescreen.phone.plugin

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.linkly.idlescreen.phone.PayApp.TransRec

// Interface for plugins if they have a launchable component.
interface PluginUiLaunchable {
    @Composable
    fun Content(onExit: () -> Unit)
}

interface PluginUiShowScreen {
    @Composable
    fun Content(tr: TransRec, modifier: Modifier, onExit: (ModuleResult) -> Unit)
}


// Our ui interface for plugins.
interface PluginUi