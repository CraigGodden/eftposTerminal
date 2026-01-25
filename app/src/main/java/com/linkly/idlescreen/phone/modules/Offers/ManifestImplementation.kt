package com.linkly.idlescreen.phone.modules.Offers

import com.linkly.idlescreen.phone.plugin.ModuleControlType
import com.linkly.idlescreen.phone.plugin.ModuleVarSpec
import com.linkly.idlescreen.phone.plugin.ModuleEntryPoints
import com.linkly.idlescreen.phone.plugin.ModuleManifestInterface
import com.linkly.idlescreen.phone.plugin.ModuleVarType

class OffersManifest : ModuleManifestInterface {
    override val moduleId: String = "Offers"
    override val launchIcon: String = "icons/help-40.png"
    override val launchName: String = moduleId
    override val supportLaunch: Boolean = true
    override val supportWidgets: Boolean = true
    override val supportBadges: Boolean = false
    override val mustHaveMerchantPassword: Boolean = false
    override val onlyLaunchIfStandalone: Boolean = false

    override var moduleVars: List<ModuleVarSpec> = listOf(

    )

    override val registeredEntryPoints: Set<ModuleEntryPoints> = setOf(
        ModuleEntryPoints.OnPowerUp
    )
}
