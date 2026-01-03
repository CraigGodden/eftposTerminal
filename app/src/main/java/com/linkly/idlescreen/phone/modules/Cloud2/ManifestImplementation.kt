package com.linkly.idlescreen.phone.modules.Cloud2

import com.linkly.idlescreen.phone.plugin.ModuleVarSpec
import com.linkly.idlescreen.phone.plugin.ModuleEntryPoints
import com.linkly.idlescreen.phone.plugin.ModuleManifestInterface

class Cloud2Manifest : ModuleManifestInterface {
    override val moduleId: String = "Cloud2"
    override val launchIcon: String = "icons/cloud2.png"
    override val launchName: String = "Cloud2"
    override val supportLaunch: Boolean = false
    override val supportWidgets: Boolean = false
    override val supportBadges: Boolean = false
    override val mustHaveMerchantPassword: Boolean = false

    override var moduleVars: List<ModuleVarSpec> = listOf()

    override val registeredEntryPoints: Set<ModuleEntryPoints> = setOf(
        ModuleEntryPoints.OnPowerUp,
        ModuleEntryPoints.OnTxnStart,
        ModuleEntryPoints.OnHealthMessageBuild,
        ModuleEntryPoints.OnMpos2Response
    )
}