package com.linkly.idlescreen.phone.modules.Languages

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.linkly.idlescreen.phone.PayApp.TransRec
import com.linkly.idlescreen.phone.app.Action
import com.linkly.idlescreen.phone.app.ActionType
import com.linkly.idlescreen.phone.app.IconChoice
import com.linkly.idlescreen.phone.app.IconChooserConfig
import com.linkly.idlescreen.phone.app.RenderIconEmojiConfig
import com.linkly.idlescreen.phone.app.RenderNode
import com.linkly.idlescreen.phone.app.RenderType
import com.linkly.idlescreen.phone.app.SpacerConfig
import com.linkly.idlescreen.phone.app.WidgetSection
import com.linkly.idlescreen.phone.modules.Languages.ui.LanguagesAppUi
import com.linkly.idlescreen.phone.modules.Offers.ui.OfferUi
import com.linkly.idlescreen.phone.modules.Offers.ui.OffersAppUi
import com.linkly.idlescreen.phone.plugin.BaseModule
import com.linkly.idlescreen.phone.plugin.ModuleManifestInterface
import com.linkly.idlescreen.phone.plugin.ModuleResult

class Languages : BaseModule() {

    override val manifest: ModuleManifestInterface = LanguagesManifest()

    override fun onModuleEnabled() {
        showLanguageDemo()


    }
    var currentLang: String = "en"
    var actionClickedHandlers = listOf(

        "EnglishOnClick" to { currentLang = "en";showLanguageDemo() },
        "SpanishOnClick" to { currentLang = "es"; showLanguageDemo()},
    )
    override fun onActionClicked(action: Action?) {
        actionClickedHandlers.find { it.first == action?.reason }?.second?.invoke()
    }

    fun showLanguageDemo() {

        debug("showLanguageDemo: currentLang=$currentLang")

        updateStatusBarBadge(
            key = "EnglishLanguageBadge",
            icon = "🇦🇺",
            iconGreyedOut = currentLang != "en",
            iconRotation = if (currentLang == "en") 0f else 90f,
            text = "",
            onClick = Action(type = ActionType.CALL_MODULE,
                appId = manifest.moduleId,
                reason = "EnglishOnClick"),
        )
        updateStatusBarBadge(
            key = "SpanishLanguageBadge",
            icon = "🇪🇸",
            iconGreyedOut = currentLang != "es",
            iconRotation = if (currentLang == "es") 0f else 90f,
            text = "",
            onClick = Action(type = ActionType.CALL_MODULE,
                appId = manifest.moduleId,
                reason = "SpanishOnClick"),
        )


        val widgetRender = RenderNode(
            type = RenderType.ROW,
            children = listOf(
                RenderNode(
                    type = RenderType.ICON,
                    icon = RenderIconEmojiConfig(
                        icon = "🇦🇺",
                        iconSizeDp = 32
                    )
                ),
                RenderNode(
                    type = RenderType.SPACER,
                    spacer = SpacerConfig(
                        verticalPadding = false,
                        sizeDp = 16,
                    )
                ),
                RenderNode(
                    type = RenderType.ICON,
                    icon = RenderIconEmojiConfig(
                        icon = "🇪🇸",
                        iconSizeDp = 32
                    )
                ),


                )
        )

        val widgetRender2 = RenderNode(
            type = RenderType.ICON_CHOOSER,
            iconChooser = IconChooserConfig(
                items = listOf(
                    IconChoice(
                        icon ="🇦🇺",
                        greyedOut = currentLang != "en",
                        onClick = Action(
                            type = ActionType.CALL_MODULE,
                            appId = manifest.moduleId,
                            reason = "EnglishOnClick"
                        )),
                    IconChoice(icon ="🇪🇸",
                        greyedOut = currentLang != "es",
                        onClick = Action(
                            type = ActionType.CALL_MODULE,
                            appId = manifest.moduleId,
                            reason = "SpanishOnClick"
                        ))
                ),
                iconSizeDp = 32,
            )
        )


        updateWidget(
            widgetAppId = "language_demo",
            newRender = widgetRender2,
            spanColumns = 1,
            section = WidgetSection.BOTTOM,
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
