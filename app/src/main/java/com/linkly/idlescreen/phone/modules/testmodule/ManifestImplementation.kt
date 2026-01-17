package com.linkly.idlescreen.phone.modules.testmodule

import com.linkly.idlescreen.phone.plugin.ModuleControlType
import com.linkly.idlescreen.phone.plugin.ModuleVarSpec
import com.linkly.idlescreen.phone.plugin.ModuleVarType
import com.linkly.idlescreen.phone.plugin.ModuleEntryPoints
import com.linkly.idlescreen.phone.plugin.ModuleManifestInterface
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/**
 * Minimal manifest for the TestModule so it can be treated like a plugin.
 */
class TestModuleManifest : ModuleManifestInterface {
    override val moduleId: String = "TestModule"
    override val launchIcon: String = "icons/pay-48.png"
    override val launchName: String = "TestModule"
    override val supportLaunch: Boolean = true
    override val supportWidgets: Boolean = false
    override val supportBadges: Boolean = true
    override val supportToasts: Boolean = false
    override val mustHaveMerchantPassword: Boolean = false
    override val onlyLaunchIfStandalone: Boolean = false


    // --- Variables that the TMS will give us and their format.
    // - defined here so that we have a source of truth for the var definitions
    override var moduleVars: List<ModuleVarSpec> = listOf(
        ModuleVarSpec(
            name = "testBoolean",
            type = ModuleVarType.BOOLEAN,
            defaultValue = true,
            description = "Boolean test variable"
        ),
        // STRING constrained to a fixed set of options
        ModuleVarSpec(
            name = "testString",
            type = ModuleVarType.STRING,
            defaultValue = "OptionA",
            description = "String from a fixed set of options",
            allowedValues = listOf("OptionA", "OptionB", "OptionC"),
            controlType = ModuleControlType.SELECT
        ),
        // INT with min/max bounds
        ModuleVarSpec(
            name = "testInteger",
            type = ModuleVarType.INT,
            defaultValue = 5,
            description = "Integer between 0 and 10",
            minInt = 0,
            maxInt = 10,
            controlType = ModuleControlType.SLIDER
        ),
        // DOUBLE with min/max bounds
        ModuleVarSpec(
            name = "testDouble",
            type = ModuleVarType.DOUBLE,
            defaultValue = 1.23,
            description = "Double between 0.0 and 10.0",
            minDouble = 0.0,
            maxDouble = 10.0
        ),
        // JSON example remains the same
        ModuleVarSpec(
            name = "testJson",
            type = ModuleVarType.JSON,
            defaultValue = buildJsonObject {
                put("name", "hello")
                put("age", 123)
            },
            description = "JSON test variable"
        ),
        // STRING with regex, placeholder and validationMessage example
        ModuleVarSpec(
            name = "testEmail",
            type = ModuleVarType.STRING,
            defaultValue = "",
            description = "Contact email",
            regex = "^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$",
            controlType = ModuleControlType.TEXT,
            placeholder = "user@example.com",
            validationMessage = "Please enter a valid email address (e.g. user@example.com)."
        )
    )

    override val registeredEntryPoints: Set<ModuleEntryPoints> = setOf(
        ModuleEntryPoints.OnPowerUp,
        ModuleEntryPoints.OnTxn,
        ModuleEntryPoints.OnTxnStart,
        ModuleEntryPoints.OnGetCard,
        ModuleEntryPoints.OnCardRead,
        ModuleEntryPoints.OnAccountSelect,
        ModuleEntryPoints.OnPinEntry,
        ModuleEntryPoints.OnPinEntered,
        ModuleEntryPoints.OnHostMessageSend,
        ModuleEntryPoints.OnHostMessageResponse,
        ModuleEntryPoints.OnPrint,
        ModuleEntryPoints.OnPrinted,
        ModuleEntryPoints.OnPosResponse,
        ModuleEntryPoints.OnTxnComplete,
        ModuleEntryPoints.OnTxnRatingEnd,
        ModuleEntryPoints.OnHealthMessageBuild,
        ModuleEntryPoints.OnHealthMessageResponse
    )
}
