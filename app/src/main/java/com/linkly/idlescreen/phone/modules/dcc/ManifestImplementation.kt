package com.linkly.idlescreen.phone.modules.dcc

import com.linkly.idlescreen.phone.plugin.ModuleControlType
import com.linkly.idlescreen.phone.plugin.ModuleEntryPoints
import com.linkly.idlescreen.phone.plugin.ModuleManifestInterface
import com.linkly.idlescreen.phone.plugin.ModuleVarSpec
import com.linkly.idlescreen.phone.plugin.ModuleVarType
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement

class DccManifest : ModuleManifestInterface {
    // Unique ID for this module within the terminal.
    override val moduleId: String = "DCC"
    override val supportWidgets: Boolean = false
    override val supportBadges: Boolean = false
    override val supportToasts: Boolean = false
    override val mustHaveMerchantPassword: Boolean = false
    override val onlyLaunchIfStandalone: Boolean = false

    @Serializable
    data class dccHostInfo(
        val name: String,
        val value: String,
        val description: String,
        val onlyAvailableToCompany : String? = null,
    )

    val dccHosts = listOf<dccHostInfo>(
        dccHostInfo("Anz", "Anz", "Anz DCC Host", onlyAvailableToCompany = "ANZ"),
        dccHostInfo("BSB", "BSB", "BSB DCC Host")
    )

    // No TMS-configurable vars yet for DCC; placeholder for future.
    override var moduleVars: List<ModuleVarSpec> = listOf(
        ModuleVarSpec(
            name = "dccHost",
            type = ModuleVarType.JSON,
            defaultValue = "",
            controlType = ModuleControlType.SELECT,
            elementName = "dccHostInfo",
            allowedValuesJson = dccHosts.map { Json.encodeToString(dccHostInfo.serializer(), it) } as JsonElement?,
            description = "Which DCC Host this terminal will use for DCC"
        ),
    )

    // OnEvents that this Module registers for.
    override val registeredEntryPoints: Set<ModuleEntryPoints> = setOf(
        ModuleEntryPoints.OnPowerUp,
        ModuleEntryPoints.OnCardRead
    )
}
