package com.linkly.idlescreen.phone.modules.help

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.linkly.idlescreen.phone.PayApp.TransRec
import com.linkly.idlescreen.phone.plugin.PayAppBaseModule
import com.linkly.idlescreen.phone.plugin.ModuleManifestInterface
import com.linkly.idlescreen.phone.plugin.ModuleResult
import com.linkly.idlescreen.phone.plugin.PluginUiLaunchable
import com.linkly.idlescreen.phone.modules.help.ui.SettingsAppUi

class Help : PayAppBaseModule() {

    override val manifest: ModuleManifestInterface = HelpManifest()

    override fun onModuleEnabled() {
        moduleEnabled = true

        // Ensure Help appears in the app launcher whenever the module is enabled.
        addToLauncher(true)
        // No quick-launch button by default.
        allowQuickLaunch = false
        addToStatusBarQuickLaunch(allowQuickLaunch)

        saveVars()
    }

    override fun onPowerUp(): ModuleResult {
        // Keep launcher entry in sync at power-up as well.
        addToLauncher(true)
        return ModuleResult.Continue
    }

    // --- Launchable UI from the app launcher or App Launch Bar
    override val pluginUiLaunchable: PluginUiLaunchable?
        get() = object : PluginUiLaunchable {
            @Composable
            override fun Content(onExit: () -> Unit) {
                // Render the help screen that reads help_retailer.json
                SettingsAppUi(onExit = onExit)
            }
        }

    // required in the demo so that the app can draw on the PayApp Screen.
    @Composable
    override fun FullScreenDisplay(
        transRec: TransRec,
        modifier: Modifier,
        onFinished: (ModuleResult) -> Unit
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
            onFinished(ModuleResult.Continue)
        }
    }

}
