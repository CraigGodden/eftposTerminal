package com.linkly.idlescreen.phone.modules.settings

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.linkly.idlescreen.phone.PayApp.TransRec
import com.linkly.idlescreen.phone.app.Action
import com.linkly.idlescreen.phone.plugin.PayAppBaseModule
import com.linkly.idlescreen.phone.plugin.ModuleManifestInterface
import com.linkly.idlescreen.phone.plugin.ModuleResult
import com.linkly.idlescreen.phone.plugin.PluginUiLaunchable
import com.linkly.idlescreen.phone.modules.settings.ui.SettingsAppUi
import com.linkly.idlescreen.phone.plugin.BaseModule

class Settings : BaseModule() {

    override val manifest: ModuleManifestInterface = SettingsManifest()

    override fun onModuleEnabled() {
    //   moduleEnabled = true
    //   saveVars();
    }

    override fun onPowerUp(): ModuleResult {
        moduleEnabled = true
        saveVars();
        return ModuleResult.Continue
    }
    override fun onLaunchScreen(action: Action) {
        launchScreen { modifier,onExit ->
            SettingsAppUi(onExit = {onExit(true)})
        }
    }

}
