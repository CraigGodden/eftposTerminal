package com.linkly.idlescreen.phone.modules.purchase

import com.linkly.idlescreen.phone.plugin.ModuleControlType
import com.linkly.idlescreen.phone.plugin.ModuleEntryPoints
import com.linkly.idlescreen.phone.plugin.ModuleManifestInterface
import com.linkly.idlescreen.phone.plugin.ModuleVarSpec
import com.linkly.idlescreen.phone.plugin.ModuleVarType

class PurchaseManifest : ModuleManifestInterface {
    override val moduleId: String = "Purchase"
    override val launchIcon: String = "icons/pay-48.png"
    override val launchName: String = "Purchase"
    override val supportLaunch: Boolean = true
    override val supportWidgets: Boolean = false
    override val supportBadges: Boolean = false
    override val supportToasts: Boolean = false
    override val mustHaveMerchantPassword: Boolean = false
    override val onlyLaunchIfStandalone: Boolean = false

    override var moduleVars: List<ModuleVarSpec> = listOf(
        ModuleVarSpec(
            name = "maxAmountCents",
            type = ModuleVarType.INT,
            defaultValue = 100_00,
            description = "Maximum allowed purchase amount in cents",
            minInt = 0,
            controlType = ModuleControlType.SLIDER
        )
    )

    override val registeredEntryPoints: Set<ModuleEntryPoints> = setOf(
        ModuleEntryPoints.OnPowerUp,
        ModuleEntryPoints.OnMpos2Response
    )
}
