package com.linkly.idlescreen.phone.modules.idlecardread

import com.linkly.idlescreen.phone.PayApp.TransRec
import com.linkly.idlescreen.phone.app.BadgeDotStyle
import com.linkly.idlescreen.phone.plugin.BaseModule
import com.linkly.idlescreen.phone.plugin.ModuleManifestInterface
import com.linkly.idlescreen.phone.plugin.ModuleResult

class IdleCardRead : BaseModule() {

    override val manifest: ModuleManifestInterface = IdleCardReadManifest()

    private var idleCardReadCount: Int = 0

    private val key = "idleCardReadBadge"
    private val icon = "💳"
    private val text = "Idle\nReads"

    private var enableMSR = false
    private var enableContactless = false

    // Example: override the badge dot style for this specific badge.
    private val dotOverride = BadgeDotStyle(
        background = "yellow",
        textColor = "black",
        sizeDp = 18,
        fontSize = "15sp"
    )


    override fun onModuleEnabled() {

        enableMSR = getConfigVar("enableMSR", false)
        enableContactless = getConfigVar("enableContactless", false)

        startIdleCardRead(msr = enableMSR, contactless = enableContactless)

        updateStatusBarBadge(
            key,
            icon,
            text,
            null,
            badgeValue = idleCardReadCount,
            badgeDotStyleOverride = dotOverride,
        )

    }

    override fun onModuleDisabled() {
        stopIdleCardRead()
    }

    override fun onTxn(transRec: TransRec): ModuleResult {
        stopIdleCardRead()
        return ModuleResult.Continue
    }

    override fun onPayAppReturn(transRec: TransRec) {
        startIdleCardRead(msr = enableMSR, contactless = enableContactless)
    }

    override fun onIdleCardRead(track2: String) {
        debug ( "IdleCardRead onIdleCardRead pan: $track2" )
        idleCardReadCount++

        updateStatusBarBadge(
            key,
            icon,
            text,
            null,
            badgeValue = idleCardReadCount,
            badgeDotStyleOverride = dotOverride,
        )
    }


}
