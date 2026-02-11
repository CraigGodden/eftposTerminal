package com.linkly.idlescreen.phone.modules.help

import com.linkly.idlescreen.phone.modules.configuration.rootFileDir
import com.linkly.idlescreen.phone.plugin.LaunchableScreen
import com.linkly.idlescreen.phone.plugin.ModuleControlType
import com.linkly.idlescreen.phone.plugin.ModuleVarSpec
import com.linkly.idlescreen.phone.plugin.ModuleEntryPoints
import com.linkly.idlescreen.phone.plugin.ModuleManifestInterface
import com.linkly.idlescreen.phone.plugin.ModuleVarType

class HelpManifest : ModuleManifestInterface {
    override val moduleId: String = "Help"
    override val launchableScreens = listOf<LaunchableScreen>(
        LaunchableScreen(
            onLaunchBarForAutoBuild = true, // on LaunchBar if autoBuild is true
            onLauncher = true,  // will be on the launcher unless supportLaunch from TMS is false
            moduleId = moduleId,
            label  = "Help", // Name that will show on the LaunchBar / Launcher
            icon = "🏴？󠁢󠁳󠁣󠁴󠁿",   // Emoji or icon path
            id ="showHelpScreen"  // info for module to know how to launch
        ),
    )


    override val supportWidgets: Boolean = false
    override val supportBadges: Boolean = false
    override val mustHaveMerchantPassword: Boolean = false
    override val onlyLaunchIfStandalone: Boolean = false

    override var moduleVars: List<ModuleVarSpec> = listOf(
        ModuleVarSpec(
            name = "helpFiles",
            type = ModuleVarType.FILE,
            defaultValue = "",
            rootDir = "modules/help/files",


//            permissions = listOf( {"admin", "r/w"},{"default: r"} ),


            deviceLevel = false,

            delegationEnd = "company",  // "" or "company" etc

            filePrivate = true,
            allowedFileExtensions = listOf(".zip"),
            description = "Zip file containing help documents to be displayed in the Help module.",
            controlType = ModuleControlType.FILE_PICKER,
            validationMessage = "Please enter a valid URL.",

        )

        // DE63:
        // "helpFiles": "modules/help/files/helpfiles.zip"
        // "helpFiles": "helpfiles.zip"
        // "helpVar": 12

    )

    override val registeredEntryPoints: Set<ModuleEntryPoints> = setOf(
        ModuleEntryPoints.OnPowerUp
    )
}
