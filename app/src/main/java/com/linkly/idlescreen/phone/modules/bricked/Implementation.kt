package com.linkly.idlescreen.phone.modules.bricked

import com.linkly.idlescreen.phone.PayApp.TransRec
import com.linkly.idlescreen.phone.plugin.PayAppBaseModule
import com.linkly.idlescreen.phone.plugin.ModuleManifestInterface
import com.linkly.idlescreen.phone.plugin.ModuleResult

class BrickedModule : PayAppBaseModule() {

    override val manifest: ModuleManifestInterface = BrickedManifest()

    override fun onPowerUp(): ModuleResult {
     //   moduleEnabled = true;
        return ModuleResult.Continue
    }

    override fun onModuleEnabled() {
       updateSprites("bricks", "icons/redbrick.png", 45)
        debug("onModuleEnabled")
    }

    override fun onModuleDisabled() {
       // Setting count to 0 removes this sprite set for this module
       updateSprites("bricks", "icons/redbrick.png", 0)
       debug("onModuleDisabled")
    }

    override fun onTxnStart(transRec: TransRec): ModuleResult {
        debug("onTxnStart Terminal Bricked")
        addToast(text = "Terminal Bricked! Contact Support.", timeoutMs = 5000)
        return ModuleResult.EndCancel
    }
}
