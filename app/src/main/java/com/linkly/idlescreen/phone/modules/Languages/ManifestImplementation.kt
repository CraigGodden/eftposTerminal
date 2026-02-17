package com.linkly.idlescreen.phone.modules.Languages

import com.linkly.idlescreen.phone.plugin.Dictionary
import com.linkly.idlescreen.phone.plugin.LaunchableScreen
import com.linkly.idlescreen.phone.plugin.ModuleControlType
import com.linkly.idlescreen.phone.plugin.ModuleVarSpec
import com.linkly.idlescreen.phone.plugin.ModuleEntryPoints
import com.linkly.idlescreen.phone.plugin.ModuleManifestInterface
import com.linkly.idlescreen.phone.plugin.ModuleVarType

class LanguagesManifest : ModuleManifestInterface {
    override val moduleId: String = "Languages"
    override val launchableScreens  = listOf<LaunchableScreen>(
        LaunchableScreen(
            onLaunchBar = true, // on LaunchBar if autoBuild is true
            onLauncher = true,  // will be on the launcher unless supportLaunch from TMS is false
            moduleId = moduleId,
            label  = "Languages", // Name that will show on the LaunchBar / Launcher
            icon = "🤟️󠁳󠁣󠁴󠁿",   // Emoji or icon path
            id ="showLanguagesScreen"  // info for module to know how to launch
        ),
    )
    override val supportWidgets: Boolean = true
    override val supportBadges: Boolean = true
    override val mustHaveMerchantPassword: Boolean = false
    override val onlyLaunchIfStandalone: Boolean = false

    override var moduleVars: List<ModuleVarSpec> = listOf(

    )


    override val languageStrings: List<Dictionary.LanguageStrings> = listOf(
        moduleString(id = "title", en = "Language Selection", es = "Compra",   fr = "Achat" ),
        //sharedString(id = "Cancel",   en = "CANCELLED",   es = "Cancelar", fr = "Annuler" )
    )

    override val registeredEntryPoints: Set<ModuleEntryPoints> = setOf(
        ModuleEntryPoints.OnPowerUp
    )
}
