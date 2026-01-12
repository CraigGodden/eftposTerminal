package com.linkly.idlescreen.phone.modules.payApp

import com.linkly.idlescreen.phone.plugin.ModuleVarSpec
import com.linkly.idlescreen.phone.plugin.ModuleEntryPoints
import com.linkly.idlescreen.phone.plugin.ModuleManifestInterface

class PayAppManifest : ModuleManifestInterface {
    override val moduleId: String = "PayApp"
    override val launchIcon: String = "icons/menu.png"
    override val launchName: String = "PayApp"
    override val supportLaunch: Boolean = false
    override val supportWidgets: Boolean = true
    override val supportBadges: Boolean = true
    override val mustHaveMerchantPassword: Boolean = false
    override val onlyLaunchIfStandalone: Boolean = false

    override var moduleVars: List<ModuleVarSpec> = listOf()

    override val registeredEntryPoints: Set<ModuleEntryPoints> = setOf(
        ModuleEntryPoints.OnPowerUp
    )
}
