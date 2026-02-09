package com.linkly.idlescreen.phone.modules.settings

import com.linkly.idlescreen.phone.app.Action
import com.linkly.idlescreen.phone.plugin.ModuleManifestInterface
import com.linkly.idlescreen.phone.plugin.ModuleResult
import com.linkly.idlescreen.phone.modules.settings.ui.SettingsAppUi
import com.linkly.idlescreen.phone.plugin.BaseModule

class Settings : BaseModule() {

    override val manifest: ModuleManifestInterface = SettingsManifest()

    override fun onModuleEnabled() {
    //   moduleEnabled = true
    //   saveVars();
    }

    override fun onLaunchScreen(action: Action) {
        launchScreen { modifier,onExit ->
            SettingsAppUi(onExit = {onExit(true)})
        }
    }

}
