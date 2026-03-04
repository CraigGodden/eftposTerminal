package com.linkly.idlescreen.phone.modules.dcc

import com.linkly.idlescreen.phone.plugin.ModuleControlType
import com.linkly.idlescreen.phone.plugin.ModuleEntryPoints
import com.linkly.idlescreen.phone.plugin.ModuleManifestInterface
import com.linkly.idlescreen.phone.plugin.ModuleVarSpec
import com.linkly.idlescreen.phone.plugin.ModuleVarType
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.encodeToJsonElement

class DccManifest : ModuleManifestInterface {
    // Unique ID for this module within the terminal.
    override val moduleId: String = "DCC"
    override val supportWidgets: Boolean = false
    override val supportBadges: Boolean = false
    override val supportToasts: Boolean = false
    override val mustHaveMerchantPassword: Boolean = false
    override val onlyLaunchIfStandalone: Boolean = false



    // Example DCC JSON Definition. Needs to be Finished....


    @Serializable
    data class DccHostInfo(
        val name: String,
        val value: String,
        val description: String,
        val onlyAvailableToCompany : String? = null,
    )

    val dccHosts = listOf<DccHostInfo>(
        DccHostInfo("None", "None", "No DCC Host", onlyAvailableToCompany = ""),
        DccHostInfo("Anz", "Anz", "Anz DCC Host", onlyAvailableToCompany = "ANZ"),
        DccHostInfo("BSB", "BSB", "BSB DCC Host")
    )

    // No TMS-configurable vars yet for DCC; placeholder for future.
    override var moduleVars: List<ModuleVarSpec> = listOf(
        ModuleVarSpec(
            name = "dccHost",
            type = ModuleVarType.JSON,
            defaultValue = Json.encodeToJsonElement(dccHosts[0]),
            controlType = ModuleControlType.SELECT,
            elementName = DccHostInfo::class.simpleName!!,
            allowedValuesJson = Json.encodeToJsonElement(dccHosts),
            description = "Which DCC Host this terminal will use for DCC"
        ),
    )

    // OnEvents that this Module registers for.
    override val registeredEntryPoints: Set<ModuleEntryPoints> = setOf(
        ModuleEntryPoints.OnPowerUp,
        ModuleEntryPoints.OnCardRead
    )
}
