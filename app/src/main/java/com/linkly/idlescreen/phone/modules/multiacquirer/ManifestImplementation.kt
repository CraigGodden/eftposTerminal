package com.linkly.idlescreen.phone.modules.multiacquirer

import com.linkly.idlescreen.phone.plugin.ModuleVarSpec
import com.linkly.idlescreen.phone.plugin.ModuleEntryPoints
import com.linkly.idlescreen.phone.plugin.ModuleManifestInterface

class MultiAcquirerManifest : ModuleManifestInterface {
    override val moduleId: String = "MultiAcquirer"
    override val launchIcon: String = "icons/pay.png"
    override val launchName: String = "Multi Acquirer"
    override val supportLaunch: Boolean = false
    override val supportWidgets: Boolean = false
    override val supportBadges: Boolean = true
    override val mustHaveMerchantPassword: Boolean = false

    override var moduleVars: List<ModuleVarSpec> = listOf()

    override val registeredEntryPoints: Set<ModuleEntryPoints> = setOf(
        ModuleEntryPoints.OnPowerUp,
        ModuleEntryPoints.OnTxnStart,
        ModuleEntryPoints.OnHostMessageSend,
        ModuleEntryPoints.OnHealthMessageBuild
    )
}