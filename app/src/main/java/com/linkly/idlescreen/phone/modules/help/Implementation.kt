package com.linkly.idlescreen.phone.modules.help

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.linkly.idlescreen.phone.PayApp.TransRec
import com.linkly.idlescreen.phone.app.Action
import com.linkly.idlescreen.phone.plugin.PayAppBaseModule
import com.linkly.idlescreen.phone.plugin.ModuleManifestInterface
import com.linkly.idlescreen.phone.plugin.ModuleResult
import com.linkly.idlescreen.phone.plugin.PluginUiLaunchable
import com.linkly.idlescreen.phone.modules.help.ui.SettingsAppUi
import com.linkly.idlescreen.phone.plugin.BaseModule

class Help : BaseModule() {

    override val manifest: ModuleManifestInterface = HelpManifest()

    override fun onModuleEnabled() {
        moduleEnabled = true
        saveVars()
    }

    override fun onPowerUp(): ModuleResult {
        // Keep launcher entry in sync at power-up as well.
        return ModuleResult.Continue
    }
    override fun onLaunchScreen(action: Action) {
        launchScreen { modifier, onExit ->
            SettingsAppUi(onExit = {onExit(true)})
        }
    }

}
