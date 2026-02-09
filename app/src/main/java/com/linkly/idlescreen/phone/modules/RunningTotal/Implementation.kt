package com.linkly.idlescreen.phone.modules.RunningTotal

import com.linkly.idlescreen.phone.PayApp.PayCfg
import com.linkly.idlescreen.phone.PayApp.TransRec
import com.linkly.idlescreen.phone.app.ImageContentScale
import com.linkly.idlescreen.phone.app.RenderNode
import com.linkly.idlescreen.phone.app.RenderType
import com.linkly.idlescreen.phone.app.WidgetSection
import com.linkly.idlescreen.phone.plugin.BaseModule
import com.linkly.idlescreen.phone.plugin.PayAppBaseModule
import com.linkly.idlescreen.phone.plugin.ModuleManifestInterface
import com.linkly.idlescreen.phone.plugin.ModuleResult
import com.linkly.idlescreen.phone.plugin.PluginManager
import com.linkly.idlescreen.phone.plugin.PluginManager.getTheme

class RunningTotal : BaseModule() {

    override val manifest: ModuleManifestInterface = RunningTotalManifest()

    override fun onPowerUp(): ModuleResult {
        return ModuleResult.Continue
    }

    override fun onModuleEnabled() {
    }

    override fun onModuleDisabled() {
    }

    override fun onTxnStart(transRec: TransRec): ModuleResult {
        debug("onTxnStart")
        drawSecondaryScreen(transRec)
        return ModuleResult.Continue
    }

    override fun onGetCard(transRec: TransRec): ModuleResult {
        drawSecondaryScreen(transRec)
        return ModuleResult.Continue
    }

    override fun onCardRead(transRec: TransRec): ModuleResult {
        drawSecondaryScreen(transRec)
            return ModuleResult.Continue
    }

    override fun onTxnComplete(transRec: TransRec): ModuleResult {
        removeSecondaryScreen()
        return ModuleResult.Continue
    }


    // remove this and replace with many On Events to handle possible changes.


    fun drawSecondaryScreen(transRec: TransRec) {

        /*
          - Base Amount $50.00
          - Tip Amount $10.00
          - Surcharge Amount $1.00
          - Total Amount $61.00

         */


    }

}
