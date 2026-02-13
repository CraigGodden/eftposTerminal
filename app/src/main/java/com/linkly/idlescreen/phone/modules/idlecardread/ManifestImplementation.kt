package com.linkly.idlescreen.phone.modules.idlecardread
import com.linkly.idlescreen.phone.plugin.ModuleControlType
import com.linkly.idlescreen.phone.plugin.ModuleEntryPoints
import com.linkly.idlescreen.phone.plugin.ModuleManifestInterface
import com.linkly.idlescreen.phone.plugin.ModuleVarSpec
import com.linkly.idlescreen.phone.plugin.ModuleVarType


class IdleCardReadManifest : ModuleManifestInterface {
    override val moduleId: String = "IdleCardRead"
    override val mandatory: Boolean = false

    override val allowFrontAppToEnable: Boolean = true


    override val supportWidgets: Boolean = false
    override val supportBadges: Boolean = true
    override val mustHaveMerchantPassword: Boolean = false
    override val onlyLaunchIfStandalone: Boolean = false

    override var moduleVars: List<ModuleVarSpec> = listOf(
        ModuleVarSpec(
            name = "enableMSR",
            type = ModuleVarType.BOOLEAN,
            defaultValue = true,
            description = "MSR enabled at IdleScreen"
        ),
        ModuleVarSpec(
            name = "enableContactless",
            type = ModuleVarType.BOOLEAN,
            defaultValue = true,
            description = "Contactless Reader enabled at IdleScreen"
        ),
        ModuleVarSpec(
            name = "sendCardToPosAsEvent",
            type = ModuleVarType.BOOLEAN,
            defaultValue = true,
            description = "When a card is read at Idle, Send it to the POS as an MPOS2 Async Event"
        )
    )

    override val registeredEntryPoints: Set<ModuleEntryPoints> = setOf(
        ModuleEntryPoints.OnTxn,
        ModuleEntryPoints.OnAppReturn,
        ModuleEntryPoints.OnIdleCardRead
    )
}
