package com.linkly.idlescreen.phone.modules.settings

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.linkly.idlescreen.phone.PayApp.TransRec
import com.linkly.idlescreen.phone.plugin.PayAppBaseModule
import com.linkly.idlescreen.phone.plugin.ModuleManifestInterface
import com.linkly.idlescreen.phone.plugin.ModuleResult
import com.linkly.idlescreen.phone.plugin.PluginUiLaunchable
import com.linkly.idlescreen.phone.modules.settings.ui.SettingsAppUi

class Settings : PayAppBaseModule() {

    override val manifest: ModuleManifestInterface = SettingsManifest()

    override fun onModuleEnabled() {
        moduleEnabled = true

        addToLauncher(allowLaunch)
        allowQuickLaunch = false
        addToStatusBarQuickLaunch(allowQuickLaunch);

        saveVars();
    }

    override fun onAfterPowerUp(): ModuleResult {
        addToLauncher(allowLaunch)
        return ModuleResult.Continue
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

//    @Composable
//    override fun GetCardOverlay(
//        transRec: TransRec,
//        modifier: Modifier,
//        onDismissed: () -> Unit
//    ) {
//        val popup = pendingPopup
//        if (popup != null) {
//            pendingPopup = null
//            popup(transRec, modifier) {
//                useNoUi()
//                onDismissed()
//            }
//        } else {
//            onDismissed()
//        }
//    }
}
