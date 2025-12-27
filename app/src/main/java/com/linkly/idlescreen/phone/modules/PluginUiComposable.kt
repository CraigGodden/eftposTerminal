package com.linkly.idlescreen.phone.modules

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.linkly.idlescreen.phone.PayApp.plugin.PluginUi

/**
 * Plugin UI interface that supports Jetpack Compose.
 *
 * Allows us to not need to expose Compose dependencies in the base libengine module.
 */
interface PluginUiComposable : PluginUi {
    @Composable
    fun DisplayScreen(modifier: Modifier)
}