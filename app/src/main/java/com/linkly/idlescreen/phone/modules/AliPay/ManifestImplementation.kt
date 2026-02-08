package com.linkly.idlescreen.phone.modules.AliPay

import com.linkly.idlescreen.phone.plugin.ModuleVarSpec
import com.linkly.idlescreen.phone.plugin.ModuleEntryPoints
import com.linkly.idlescreen.phone.plugin.ModuleManifestInterface

class AliPayManifest : ModuleManifestInterface {
    override val moduleId: String = "AliPay"
    override val supportWidgets: Boolean = false
    override val supportBadges: Boolean = false
    override val supportToasts: Boolean = false
    override val mustHaveMerchantPassword: Boolean = false

 //   override var moduleVars: List<ModuleVarSpec> = listOf()

    override val registeredEntryPoints: Set<ModuleEntryPoints> = setOf(
        ModuleEntryPoints.OnPowerUp,
        ModuleEntryPoints.OnTxnStart,
        ModuleEntryPoints.OnCardRead,
        ModuleEntryPoints.OnHealthMessageBuild
    )
}