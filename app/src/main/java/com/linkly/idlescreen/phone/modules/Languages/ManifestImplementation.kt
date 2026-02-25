package com.linkly.idlescreen.phone.modules.Languages

import com.linkly.idlescreen.phone.plugin.Languages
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
            onLaunchBar = false, // on LaunchBar if autoBuild is true
            onLauncher = true,  // will be on the launcher unless supportLaunch from TMS is false
            moduleId = moduleId,
            label  = "Languages", // Name that will show on the LaunchBar / Launcher
            icon = "🤟️󠁳󠁣󠁴󠁿",   // Emoji or icon path
            id ="showLanguagesScreen"  // info for module to know how to launch
        ),
    )
    override val supportWidgets: Boolean = true
    override val allowWidget: Boolean = false

    override val supportBadges: Boolean = true
    override val allowBadge: Boolean = false

    override val mustHaveMerchantPassword: Boolean = false
    override val onlyLaunchIfStandalone: Boolean = false



    override val allowToast: Boolean = false


    override var moduleVars: List<ModuleVarSpec> = listOf(
        ModuleVarSpec(
            // Add a theme variable for this specific Module.
            name = "supportedLanguages",
            themePath = moduleStyleThemePath(),
            type = ModuleVarType.STRING,  // need to indicate CSV
            allowedValues = Languages.LanguagesSupported.entries.map { it.name },
            defaultValue = Languages.LanguagesSupported.ENGLISH,
            controlType = ModuleControlType.SELECT,
            description = "Languages we Support in the terminal"
        ),

        // todo:  defaultLanguage
        // as Badge is already one of the built ins
        // as widget is a built???

    )


    override val languageStrings: List<Languages.LanguageStrings> = listOf(
        moduleString(id = "title", en = "Language Selection", es = "Selección de idioma",   fr = "Achat" ),
        moduleString(id = "Cancel",en = "Cancelled",   es = "Cancelar", fr = "Annuler" ),

        moduleString(id = "Languages",en = "Languages",   es = "Idiomas", fr = "Langues" ),

        // All shared/Common ids here..
        sharedString(id = "Cancel",   en = "CANCELLED",   es = "Cancelar", fr = "Annuler" ),
        sharedString(id = "OK",       en = "OK",          es = "OK",        fr = "OK" ),
    )

    override val registeredEntryPoints: Set<ModuleEntryPoints> = setOf(
        ModuleEntryPoints.OnPowerUp
    )
}
