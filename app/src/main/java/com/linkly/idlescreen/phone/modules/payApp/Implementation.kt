package com.linkly.idlescreen.phone.modules.payApp

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.linkly.idlescreen.phone.PayApp.TransRec
import com.linkly.idlescreen.phone.plugin.PayAppBaseModule
import com.linkly.idlescreen.phone.plugin.ModuleManifestInterface
import com.linkly.idlescreen.phone.plugin.ModuleResult
import com.linkly.idlescreen.phone.plugin.PluginUiLaunchable
import com.linkly.idlescreen.phone.modules.help.ui.SettingsAppUi

class PayAppModule : PayAppBaseModule() {

    override val manifest: ModuleManifestInterface = PayAppManifest()

    override fun onPowerUp(): ModuleResult {
        moduleEnabled = true;
        return ModuleResult.Continue
    }

    override fun onModuleEnabled() {

        debug("onModuleEnabled")
    }

    override fun onModuleDisabled() {
       debug("onModuleDisabled")
    }
}
