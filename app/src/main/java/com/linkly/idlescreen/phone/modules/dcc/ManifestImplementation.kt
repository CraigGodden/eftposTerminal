package com.linkly.idlescreen.phone.modules.dcc

import com.linkly.idlescreen.phone.plugin.ModuleControlType
import com.linkly.idlescreen.phone.plugin.ModuleEntryPoints
import com.linkly.idlescreen.phone.plugin.ModuleManifestInterface
import com.linkly.idlescreen.phone.plugin.ModuleVarSpec
import com.linkly.idlescreen.phone.plugin.ModuleVarType

class DccManifest : ModuleManifestInterface {
    // Unique ID for this module within the terminal.
    override val moduleId: String = "DCC"
    override val supportLaunch: Boolean = false
    override val supportWidgets: Boolean = false
    override val supportBadges: Boolean = false
    override val supportToasts: Boolean = false
    override val mustHaveMerchantPassword: Boolean = false
    override val onlyLaunchIfStandalone: Boolean = false

    // No TMS-configurable vars yet for DCC; placeholder for future.
    override var moduleVars: List<ModuleVarSpec> = listOf(
    )

    // OnEvents that this Module registers for.
    override val registeredEntryPoints: Set<ModuleEntryPoints> = setOf(
        ModuleEntryPoints.OnPowerUp,
        ModuleEntryPoints.OnCardRead
    )
}
