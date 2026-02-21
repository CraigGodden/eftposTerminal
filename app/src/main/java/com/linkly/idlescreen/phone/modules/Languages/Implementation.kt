package com.linkly.idlescreen.phone.modules.Languages

import com.linkly.idlescreen.phone.app.Action
import com.linkly.idlescreen.phone.app.ActionType
import com.linkly.idlescreen.phone.app.IconChoice
import com.linkly.idlescreen.phone.app.IconChooserConfig
import com.linkly.idlescreen.phone.app.RenderNode
import com.linkly.idlescreen.phone.app.RenderType
import com.linkly.idlescreen.phone.app.WidgetSection
import com.linkly.idlescreen.phone.modules.Languages.ui.LanguagesAppUi
import com.linkly.idlescreen.phone.plugin.BaseModule
import com.linkly.idlescreen.phone.plugin.Languages.addToOurLanguages
import com.linkly.idlescreen.phone.plugin.Languages.clearSupportedLanguages
import com.linkly.idlescreen.phone.plugin.Languages.getAvailableLanguages
import com.linkly.idlescreen.phone.plugin.Languages.getDefaultLanguage
import com.linkly.idlescreen.phone.plugin.Languages.getLanguage
import com.linkly.idlescreen.phone.plugin.Languages.setDefaultLanguageByName
import com.linkly.idlescreen.phone.plugin.Languages.setLanguageByIsoCode
import com.linkly.idlescreen.phone.plugin.Languages.setLanguageByName
import com.linkly.idlescreen.phone.plugin.ModuleManifestInterface


class Languages : BaseModule() {

    override val manifest: ModuleManifestInterface = LanguagesManifest()

    // Save the Language by its TMS Name
    private fun switchLanguageByName(langName: String) {

        if (getLanguage().name == langName) return
        setLanguageByName(langName)
        setConfigVar("currentLanguageName", getLanguage().name)

        showLanguageDemo()

    }
    private fun switchLanguageByIsoCode(langIso: String) {

        if (getLanguage().isoCode == langIso) return

        setLanguageByIsoCode(langIso)
        setConfigVar("currentLanguageName", getLanguage().name)

        showLanguageDemo()
    }


    override fun onModuleEnabled() {

        //-------Build our terminals Supported Language List From TMS
        clearSupportedLanguages()

        // TMS tells us the defaultLanguage of the terminal,
        // we will default to English if not set or not supported by us
        val defaultLanguageName = getConfigVar("defaultLanguage", getDefaultLanguage().name)

        setDefaultLanguageByName(defaultLanguageName)
        addToOurLanguages(defaultLanguageName)
        setConfigVar("defaultLanguage", getDefaultLanguage().name)

        // TMS Gives us our available Languages to choose from
        val tmsLanguages = getConfigVar("supportedLanguages", "")
            .split(",")
            .map { it.trim() }
            .filter { it.isNotBlank() }

        tmsLanguages.forEach { langName ->
            addToOurLanguages(langName)
        }

        if (tmsLanguages.isEmpty()) {
            // If TMS doesn't give us any languages, add some for testing.
            addToOurLanguages("Spanish")
            addToOurLanguages("English")
        }

        //------ Look up what we last used and use that

        val langName = getConfigVar("currentLanguageName", getDefaultLanguage().name)
        switchLanguageByName(langName)

        // Demo Widgets and Badges
        showLanguageDemo()
    }

    var actionClickedHandlers = listOf(
        "en" to { switchLanguageByIsoCode("en"); },
        "es" to { switchLanguageByIsoCode("es");},
    )
    override fun onActionClicked(action: Action?) {
        actionClickedHandlers.find { it.first == action?.reason }?.second?.invoke()
    }

    fun showLanguageDemo() {

        debug("showLanguageDemo: currentLang=${getLanguage()}")

        val widgetIcons = mutableListOf<IconChoice>()

        getAvailableLanguages().forEach { lang ->
            updateStatusBarBadge(
                key = lang.name+ "_Badge",
                icon = lang.flag,
            //    iconOverlay = "❌",
                iconGreyedOut = getLanguage().isoCode != lang.isoCode,
                iconRotation = if (getLanguage().isoCode == lang.isoCode) 0f else 90f,
                text = "",
                onClick = Action(type = ActionType.CALL_MODULE,
                    appId = manifest.moduleId,
                    reason = lang.isoCode
                ),
            )

            widgetIcons.add(IconChoice(
                icon = lang.flag,
                greyedOut = getLanguage().isoCode != lang.isoCode,
                onClick = Action(
                    type = ActionType.CALL_MODULE,
                    appId = manifest.moduleId,
                    reason = lang.isoCode
                ))
            )
        }

        val widgetRender2 = RenderNode(
            type = RenderType.ICON_CHOOSER,
            iconChooser = IconChooserConfig(
                items = widgetIcons,
                iconSizeDp = 32,
            )
        )

        updateWidget(
            widgetAppId = "language_demo",
            newRender = widgetRender2,
            spanColumns = 1,
          //  section = WidgetSection.BOTTOM,
        )

    }


    override fun onLaunchScreen(action: Action) {
        when(action.reason) {
            manifest.launchableScreens[0].id -> {
                launchScreen {modifier, onExit ->
                    LanguagesAppUi (onExit = {onExit(true)})
                }
            }
        }
    }
}
