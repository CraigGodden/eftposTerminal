package com.linkly.idlescreen.phone.modules.help

import com.linkly.idlescreen.phone.plugin.ModuleControlType
import com.linkly.idlescreen.phone.plugin.ModuleVarSpec
import com.linkly.idlescreen.phone.plugin.ModuleEntryPoints
import com.linkly.idlescreen.phone.plugin.ModuleManifestInterface
import com.linkly.idlescreen.phone.plugin.ModuleVarType

/**
 * Manifest for the Help module.

 */
class HelpManifest : ModuleManifestInterface {
    override val moduleId: String = "Help"
    override val launchIcon: String = "icons/menu.png"
    override val launchName: String = "Help"
    override val supportLaunch: Boolean = true
    override val supportWidgets: Boolean = false
    override val supportBadges: Boolean = false
    override val mustHaveMerchantPassword: Boolean = false
    override val onlyLaunchIfStandalone: Boolean = false

    override var moduleVars: List<ModuleVarSpec> = listOf(
        ModuleVarSpec(
            name = "helpFiles",
            type = ModuleVarType.FILE,
            defaultValue = null,
            filePrivate = true,
            allowedFileExtensions = listOf(".zip"),
            description = "Zip file containing help documents to be displayed in the Help module.",
            controlType = ModuleControlType.FILE_PICKER,
            validationMessage = "Please enter a valid URL."
        )

    )

    override val registeredEntryPoints: Set<ModuleEntryPoints> = setOf(
        ModuleEntryPoints.OnPowerUp
    )
}
