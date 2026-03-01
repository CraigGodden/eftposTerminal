package com.linkly.idlescreen.phone.modules.testmodule

import com.linkly.idlescreen.phone.modules.bricked.BrickedDisplayType
import com.linkly.idlescreen.phone.plugin.LaunchableScreen
import com.linkly.idlescreen.phone.plugin.ModuleCategory
import com.linkly.idlescreen.phone.plugin.ModuleControlType
import com.linkly.idlescreen.phone.plugin.ModuleVarSpec
import com.linkly.idlescreen.phone.plugin.ModuleVarType
import com.linkly.idlescreen.phone.plugin.ModuleEntryPoints
import com.linkly.idlescreen.phone.plugin.ModuleManifestInterface
import com.linkly.idlescreen.phone.plugin.ModuleTags
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.encodeToJsonElement
import kotlinx.serialization.json.put

/**
 * Minimal manifest for the TestModule so it can be treated like a plugin.
 */
class TestModuleManifest : ModuleManifestInterface {
    override val moduleId: String = "TestModule"
    override val mandatory: Boolean = false

    override val allowFrontAppToEnable: Boolean = true
    override val dependsUponModules: List<String> = emptyList()

    // says our Module can support Widgets.Not changeable by TMS
    override val supportWidgets: Boolean = true
    override val supportBadges: Boolean = true
    override val supportToasts: Boolean = true

    // Does TMS want us to do these flags?
    override val allowWidget: Boolean = true
    override val allowBadge: Boolean = true
    override val allowToast: Boolean = true

    override val mustHaveMerchantPassword: Boolean = false
    override val onlyLaunchIfStandalone: Boolean = false

    override val version: String = "1.0"
    override val tags: List<String> = listOf(
        ModuleTags.demo.name, ModuleTags.other.name
    )
    override val category = ModuleCategory.DEMO
    override val description: String = "Module for testing various features of the Idle Screen"

    override val preview: String = "testModuleScreenShot.png"
    override val collidesWithModules: List<String> = listOf(
        "Blah..."   // No good way to get a module name!!!!
    )
    override val collidesWithTags: List<String>
        get() = listOf(
            ModuleTags.testModule.name
        )
    override val allowedCompanies: List<String>
        get() = listOf(
            "Linkly"
        )
    // The list of Launchable Screens and where we put them automatically
    override val launchableScreens = listOf(
        LaunchableScreen(
            onLaunchBar = true, // on LaunchBar
            onLauncher = true,  // on the launcher
            moduleId = moduleId,
            label  = "Test", // Name that will show on the LaunchBar / Launcher
            icon = "icons/ant.gif",
            id ="ShowTestScreen"  // info for module to know how to launch
        )
    )

    //------- Example Class for a Json Select Module Var
    @Serializable
    data class JsonClassExample(
        val name: String,
        val value: String,
        val description: String = "",
    )

    val jsonExample = listOf<JsonClassExample>(
        JsonClassExample("None", "None"),
        JsonClassExample("Anz", "Anz"),
        JsonClassExample("NAB", "NAB")
    )

    // --- Variables that the TMS will give us and their format.
    // - defined here so that we have a source of truth for the var definitions
    @kotlinx.serialization.Transient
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
        ),
        ModuleVarSpec(

            // Add a theme variable for this specific Module.
            name = "displayType",
            themePath = moduleStyleThemePath(),
            type = ModuleVarType.STRING,
            allowedValues = BrickedDisplayType.entries.map { it.name },
            defaultValue = BrickedDisplayType.SPRITES.name,
            controlType = ModuleControlType.SELECT,
            description = "Screen Display Type test"
        ),
        ModuleVarSpec(
            name = "displayImage",
            themePath = moduleStyleThemePath(),
            type = ModuleVarType.STRING,
            defaultValue = "icons/ant.gif",
            controlType = ModuleControlType.SELECT,
            description = "Screen Image test"
        ),
        ModuleVarSpec(
            name = "spriteCount",
            themePath = moduleStyleThemePath(),
            type = ModuleVarType.INT,
            defaultValue = 0,
            minInt = 0,
            maxInt = 100,
            controlType = ModuleControlType.SLIDER,
            description = "Number of Sprites on the screen"
        ),

        ModuleVarSpec(
            // A selectable from a list of Json entries!
            name = "jsonExample",
            type = ModuleVarType.JSON,
            defaultValue = Json.encodeToJsonElement(jsonExample[0]),
            controlType = ModuleControlType.SELECT,
            elementName = JsonClassExample::class.simpleName!!,
            allowedValuesJson = Json.encodeToJsonElement(jsonExample),
            description = "Select from a JSON list"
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
        ModuleEntryPoints.OnHealthMessageResponse,
        ModuleEntryPoints.OnSystemReady,
        ModuleEntryPoints.OnBasketData,
        ModuleEntryPoints.OnGetTokenList,
        ModuleEntryPoints.OnFinancialCardRead


    )
}
