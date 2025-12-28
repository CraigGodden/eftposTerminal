package com.linkly.idlescreen.phone.modules.settings

import androidx.compose.runtime.Composable
import com.linkly.idlescreen.phone.PayApp.plugin.PayAppBasePlugin
import com.linkly.idlescreen.phone.PayApp.plugin.PluginManifestInterface
import com.linkly.idlescreen.phone.PayApp.plugin.PluginResult
import com.linkly.idlescreen.phone.PayApp.plugin.PluginUiLaunchable

class Settings : PayAppBasePlugin() {

    override val pluginManifest: PluginManifestInterface = SettingsManifest()

    private fun setupUI() {
        // Settings is always enabled.
       moduleEnabled = true

       addToLauncher(allowLaunch)
       allowQuickLaunch = false
       addToStatusBarQuickLaunch(allowQuickLaunch);

        saveVars();

    }
    override fun extractVarsFromConfig() {
        // no custom vars yet
        setupUI()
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
