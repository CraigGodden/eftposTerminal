package com.linkly.idlescreen.phone.modules.settings

import androidx.compose.runtime.Composable
import com.linkly.idlescreen.phone.plugin.PayAppBasePlugin
import com.linkly.idlescreen.phone.plugin.PluginManifestInterface
import com.linkly.idlescreen.phone.plugin.PluginResult
import com.linkly.idlescreen.phone.plugin.PluginUiLaunchable
import com.linkly.idlescreen.phone.modules.settings.ui.SettingsAppUi

class Settings : PayAppBasePlugin() {

    override val pluginManifest: PluginManifestInterface = SettingsManifest()

    override fun onModuleEnabled() {
        moduleEnabled = true

        addToLauncher(allowLaunch)
        allowQuickLaunch = false
        addToStatusBarQuickLaunch(allowQuickLaunch);

        saveVars();
    }

    override fun onAfterPowerUp(): PluginResult {
        addToLauncher(allowLaunch)
        return PluginResult.Continue
    }

    // --- Launchable UI from the app launcher or App Launch Bar
    override val pluginUiLaunchable: PluginUiLaunchable?
        get() = object : PluginUiLaunchable {
            @Composable
            override fun Content(onExit: () -> Unit) {
                SettingsAppUi(onExit = onExit)
            }
        }
}
