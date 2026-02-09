package com.linkly.idlescreen.phone.modules.RunningTotal

import com.linkly.idlescreen.phone.PayApp.TransRec

import com.linkly.idlescreen.phone.plugin.BaseModule
import com.linkly.idlescreen.phone.plugin.ModuleManifestInterface
import com.linkly.idlescreen.phone.plugin.ModuleResult

class RunningTotal : BaseModule() {

    override val manifest: ModuleManifestInterface = RunningTotalManifest()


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
