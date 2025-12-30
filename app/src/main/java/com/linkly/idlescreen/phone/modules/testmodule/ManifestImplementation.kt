package com.linkly.idlescreen.phone.modules.testmodule

import com.linkly.idlescreen.phone.plugin.ModuleVarSpec
import com.linkly.idlescreen.phone.plugin.ModuleVarType
import com.linkly.idlescreen.phone.plugin.PluginEntryPoints
import com.linkly.idlescreen.phone.plugin.PluginManifestInterface
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/**
 * Minimal manifest for the TestModule so it can be treated like a plugin.
 */
class TestModuleManifest : PluginManifestInterface {
    override val pluginId: String = "TestModule"
    override val launchIcon: String = "icons/pay.png"
    override val launchName: String = "TestModule"
    override val isLaunchable: Boolean = true
    override val isWidget: Boolean = false
    override val isBadge: Boolean = true
    override val mustHaveMerchantPassword: Boolean = false
    override val onlyLaunchIfStandalone: Boolean = false
    override val isToasts: Boolean = true


    // --- Variables that the TMS will give us and their format.
    override var moduleVars: List<ModuleVarSpec> = listOf(
        ModuleVarSpec(
            name = "testBoolean",
            type = ModuleVarType.BOOLEAN,
            defaultValue = true,
            description = "Boolean test variable"
        ),
        ModuleVarSpec(
            name = "testString",
            type = ModuleVarType.STRING,
            defaultValue = "Test String",
            description = "String test variable"
        ),
        ModuleVarSpec(
            name = "testSInteger",
            type = ModuleVarType.INT,
            defaultValue = "Test String",
            description = "Integer test variable"
        ),
        ModuleVarSpec(
            name = "testDouble",
            type = ModuleVarType.DOUBLE,
            defaultValue = 1.23,
            description = "Double test variable"
        ),
        ModuleVarSpec(
            name = "testJson",
            type = ModuleVarType.JSON,
            defaultValue = buildJsonObject {
                put("name", "hello")
                put("age", 123)
            },
            description = "JSON test variable"
        )
    )

    override val registeredEntryPoints: Set<PluginEntryPoints> = setOf(
        PluginEntryPoints.OnPowerUp,
        PluginEntryPoints.OnTxnStart,
        PluginEntryPoints.OnCardRead,
        PluginEntryPoints.OnSelectAccount,
        PluginEntryPoints.OnPinEntry,
        PluginEntryPoints.OnProcessing,
        PluginEntryPoints.OnTxnComplete,
        PluginEntryPoints.OnHealthMessageBuild,
        PluginEntryPoints.OnHealthMessageResponse
    )
}
