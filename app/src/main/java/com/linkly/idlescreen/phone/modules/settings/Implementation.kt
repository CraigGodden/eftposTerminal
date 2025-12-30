package com.linkly.idlescreen.phone.modules.settings

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.linkly.idlescreen.phone.PayApp.TransRec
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

    // required in the demo so that the app can draw on the PayApp Screen.
    @Composable
    override fun FullScreenDisplay(
        transRec: TransRec,
        modifier: Modifier,
        onFinished: (PluginResult) -> Unit
    ) {
        val custom = pendingFullScreen
        if (custom != null) {
            // one-shot: clear before invoking so we don't loop
            pendingFullScreen = null
            custom(transRec, modifier) { result ->
                useNoUi()
                onFinished(result)
            }
        } else {
            onFinished(PluginResult.Continue)
        }
    }

    @Composable
    override fun GetCardOverlay(
        transRec: TransRec,
        modifier: Modifier,
        onDismissed: () -> Unit
    ) {
        val popup = pendingPopup
        if (popup != null) {
            pendingPopup = null
            popup(transRec, modifier) {
                useNoUi()
                onDismissed()
            }
        } else {
            onDismissed()
        }
    }
}
