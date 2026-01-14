package com.linkly.idlescreen.phone.modules.bricked

import com.linkly.idlescreen.phone.plugin.PayAppBaseModule
import com.linkly.idlescreen.phone.plugin.ModuleManifestInterface
import com.linkly.idlescreen.phone.plugin.ModuleResult

class BrickedModule : PayAppBaseModule() {

    override val manifest: ModuleManifestInterface = BrickedManifest()

    override fun onPowerUp(): ModuleResult {
        moduleEnabled = true;
        return ModuleResult.Continue
    }

    override fun onModuleEnabled() {
       updateSprites("bricks", "icons/redbrick.png", 5)
        debug("onModuleEnabled")
    }

    override fun onModuleDisabled() {
       // Setting count to 0 removes this sprite set for this module
       updateSprites("bricks", "icons/redbrick.png", 0)
       debug("onModuleDisabled")
    }
}
