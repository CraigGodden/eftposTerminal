package com.linkly.idlescreen.phone.modules.configuration

import com.linkly.idlescreen.phone.idle.AppLineBadge
import com.linkly.idlescreen.phone.idle.BadgeBarPosition
import com.linkly.idlescreen.phone.idle.IconText
import com.linkly.idlescreen.phone.idle.RenderNode
import com.linkly.idlescreen.phone.idle.RenderType
import com.linkly.idlescreen.phone.idle.CardLogoPosition
import com.linkly.idlescreen.phone.idle.LaunchBarItem
import com.linkly.idlescreen.phone.idle.QuickLaunch
import com.linkly.idlescreen.phone.idle.QuickLaunchBarPosition
import com.linkly.idlescreen.phone.idle.WidgetSection
import com.linkly.idlescreen.phone.plugin.PayAppBaseModule
import com.linkly.idlescreen.phone.plugin.ModuleManifestInterface
import com.linkly.idlescreen.phone.plugin.ModuleResult
import com.linkly.idlescreen.phone.plugin.PluginManager
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject

class ConfigurationModule : PayAppBaseModule() {

    override val manifest: ModuleManifestInterface = ConfigurationManifest()

    private var badgeBarPosition: BadgeBarPosition = BadgeBarPosition.NONE
    private var quickLaunchBarPosition: QuickLaunchBarPosition = QuickLaunchBarPosition.NONE
    // Tracks the last badge-update timestamp this module has reacted to.
    // Starts at 0L so the first timer tick will always draw once if badges exist.
    private var lastSeenBadgeUpdateMs: Long = 0L

    override fun onPowerUp(): ModuleResult {
        moduleEnabled = true
        return ModuleResult.Continue
    }

    override fun onModuleEnabled() {
        debug("onModuleEnabled")
    }


    override fun onSystemReady(): ModuleResult {

        // Get these from TMS and configure the status bar

        // --------- General PayApp Configuration --------------
        val defaultLaunchModule = getConfigVarFromManifest("defaultLaunchModule") as String
        val action = com.linkly.idlescreen.phone.idle.Action(
            type = com.linkly.idlescreen.phone.idle.ActionType.LAUNCH_APP,
            appId = defaultLaunchModule
        )
        PluginManager.setAdvertisingImageClick(action)

        // -------- Enable or Disable Features --------------
        val disableAllToasts = getConfigVarFromManifest("disableAllToasts") as Boolean
        val disableAllWidgets = getConfigVarFromManifest("disableAllWidgets") as Boolean
        val disableAllBadges = getConfigVarFromManifest("disableAllBadges") as Boolean
        val disableQuickLaunch = getConfigVarFromManifest("disableQuickLaunch") as Boolean
        if (disableQuickLaunch) {
            PluginManager.setStatusBarQuickLaunchVisible(false)
        }
        if (disableAllToasts) {
            PluginManager.setToastsEnabled(false)
        }
        if (disableAllWidgets) {
            PluginManager.setWidgetsEnabled(false)
        }

        // --------- Launch Bar Configuration --------------
        // First clear any existing plugin-driven launch bar entries so we start from a clean slate.
        PluginManager.clearLaunchBarEntries()

        val launchBarSettings = getConfigVarFromManifest("launchBarSettings") as JsonObject
        debug("launchBarSettings=$launchBarSettings")

        if (!launchBarSettings.isEmpty() && launchBarSettings.containsKey("items")) {

            val json = Json { ignoreUnknownKeys = true }
            val items = launchBarSettings["items"] as? JsonArray ?: JsonArray(emptyList())
            for (item in items) {
                val lbItem: LaunchBarItem = json.decodeFromJsonElement(LaunchBarItem.serializer(), item)
                val id = lbItem.id
                val label = lbItem.label ?: lbItem.id
                val icon = lbItem.icon
                val onClick = lbItem.onClick
                PluginManager.setLaunchBarEntryEnabled(id, label, icon, onClick, enabled = true)
            }
        }

        //--------- Status Bar Configuration --------------

        val bannerName = getConfigVarFromManifest("BannerName") as String
        val bannerHeight = getConfigVarFromManifest("BannerHeight") as Int
        val timeFormat =   getConfigVarFromManifest("TimeFormat") as String
        val dateFormat =   getConfigVarFromManifest("DateFormat") as String

        setStatusBarBanner(
            file = bannerName,
            heightDp = bannerHeight,
            contentScale = "FIT",
            clickable = false,
            action = null
        )
        updateStatusBarTime(show = timeFormat != "", format = timeFormat)
        updateStatusBarDate(show = dateFormat != "", format = dateFormat)

        badgeBarPosition = getConfigVarFromManifest(BadgeBarPosition::class)
        if (disableAllBadges)
            badgeBarPosition = BadgeBarPosition.NONE

        cancelTimer("BadgeUpdate")

        if (badgeBarPosition != BadgeBarPosition.ON_STATUS_BAR || badgeBarPosition == BadgeBarPosition.NONE)
        {
            setStatusBarBadgesEnabled(false)
            if (badgeBarPosition != BadgeBarPosition.NONE) {
                drawBadgesAsWidget(badgeBarPosition.toString());
            }
        }

        //--------- Quick Launch Bar Configuration --------------
        quickLaunchBarPosition = getConfigVarFromManifest(QuickLaunchBarPosition::class)
        if (quickLaunchBarPosition != QuickLaunchBarPosition.ON_STATUS_BAR) {
            PluginManager.setStatusBarQuickLaunchVisible(false)
            if (quickLaunchBarPosition == QuickLaunchBarPosition.BOTTOM_OF_SCREEN) {
                // Render the same quick-launch items as a widget at the bottom of the screen
                val quickLaunchItems = PluginManager.getStatusBarQuickLaunchItems()
                drawQuickLaunchAsWidget(quickLaunchItems)
            }
        }

        //--------- Card Logos  --------------
        val cardLogoPosition = getConfigVarFromManifest(CardLogoPosition::class);
        val cardLogoSize = getConfigVarFromManifest("CardLogoSize") as Int

        if (cardLogoPosition != CardLogoPosition.NONE) {

            //---- Build the Card Logo List in the PlugIn Manager so that the GetCard Screen can use it
            PluginManager.clearInUseLogos();
            PluginManager.addInUseLogo(IconText(icon = "icons/cards/visa.png"))
            PluginManager.addInUseLogo(IconText(icon = "icons/cards/mastercard.png"))
            PluginManager.addInUseLogo(IconText(icon = "icons/cards/amex.png"))
            PluginManager.addInUseLogo(IconText(icon = "icons/cards/diners.png"))
            PluginManager.addInUseLogo(IconText(icon = "icons/cards/applepay.png"))
            PluginManager.addInUseLogo(IconText(icon = "icons/cards/eftpos.png"))
            PluginManager.addInUseLogo(IconText(icon = "icons/cards/eftpos.png"))
            PluginManager.addInUseLogo(IconText(icon = "icons/cards/eftpos.png"))
            PluginManager.addInUseLogo(IconText(icon = "icons/cards/eftpos.png"))

            // Add the card logos from the Modules
            val cll = PluginManager.getCardLogoList()
            for (item in cll) {
                PluginManager.addInUseLogo(IconText(icon = item.icon))
            }

            // Render the card logos if applicable
            val logos = PluginManager.getInUseLogos()
            if (logos.isNotEmpty() ) {
                if (cardLogoPosition == CardLogoPosition.BOTTOM_OF_SCREEN) {
                    drawCardLogoAsWidget(logos, cardLogoSize)
                } else {
                    setStatusBarCardLogos(
                        items = logos,
                        iconSizeDp = cardLogoSize,
                        horizontalGapDp = 4,
                        verticalGapDp = 2,
                        scrollIfOverflow = true,
                        scrollSpeedMs = 30000,
                        position = cardLogoPosition,
                    )
                }
            }
        }
        return ModuleResult.Continue
    }

    override fun onTimedEvent(id: String): ModuleResult {
        if (id == "BadgeUpdate") {
            val globalLastBadgeUpdate = PluginManager.getLastBadgeUpdateMs()
            // Only refresh the badges widget when there has been a change since
            // the last time we redrew it.
            if (globalLastBadgeUpdate > lastSeenBadgeUpdateMs) {
                lastSeenBadgeUpdateMs = globalLastBadgeUpdate
                drawBadgesAsWidget(badgeBarPosition.toString())
            }
            return ModuleResult.Continue
        }

        return super.onTimedEvent(id)
    }

    private fun drawQuickLaunchAsWidget(items: List<QuickLaunch>) {
        if (items.isEmpty()) return

        val qlList = mutableListOf<AppLineBadge>()

        items.forEach { ql ->
            qlList.add(
                AppLineBadge(
                    name = ql.label,
                    icon = ql.icon,
                    text = ql.label,
                    onClick = ql.action
                )
            )
        }

        val widgetRender = RenderNode(
            type = RenderType.CARD,
            header = RenderNode(
                type = RenderType.BADGE_LIST,
                badges = qlList
            )
        )


        /*

        TODO

        - Modules need access to the theme.
        - The Theme needs to be passed to the PluginManager

       // get the style from the theme.style.statusBar.quickLaunchLine

        or.... tell the widget to use a different theme!
        theme = "style.statusBar.quickLaunchLine"

         */


        updateWidget(
            widgetAppId = "quicklaunch_bar",
            newRender = widgetRender,
            spanColumns = -1,
            section = WidgetSection.BOTTOM,
            pinToBottom = true,
            backgroundColor = "#00000000",
            showBorder = false
        )
    }
    private fun drawCardLogoAsWidget(logos: List<IconText>, logoSize: Int) {
        // Decide whether to let the icon row auto-size or use an explicit icon size.
        // If logoSize <= 0 we delegate sizing to IconRowRenderer; otherwise we pass logoSize.
        val iconRowSizeDp = if (logoSize > 0) logoSize else null

        val widgetRender = RenderNode(
            type = RenderType.CARD,
            header = RenderNode(
                type = RenderType.ICON_ROW,
                iconRowItems = logos,
                iconRowIconSizeDp = iconRowSizeDp,
                iconRowHorizontalGapDp = 4,
                iconRowVerticalGapDp = 4,
                iconRowScrollIfOverflow = true,
                iconRowScrollSpeedMs = 30000
            ),
        )

        updateWidget(
            widgetAppId = "cards",
            newRender = widgetRender,
            spanColumns = -1,
            section = WidgetSection.BOTTOM,
            pinToBottom = true,
            backgroundColor = "#00000000",
            showBorder = false
        )
    }
    private fun drawBadgesAsWidget(badgeBarPosition: String) {
        val badges = getStatusBarBadges()

        if (badges.isNotEmpty()) {
            // Build a widget that renders the badges using the BADGE_LIST RenderType.
            val badgeWidgetRender = RenderNode(
                type = RenderType.CARD,
                header = RenderNode(
                    type = RenderType.BADGE_LIST,
                    badges = badges
                )
            )

            var widgetSection = WidgetSection.BOTTOM
            if (badgeBarPosition == "BEFORE_STATUS_BAR") {
                widgetSection = WidgetSection.SYSTEM_BAR
            }
            else
                if (badgeBarPosition == "AFTER_STATUS_BAR") {
                    widgetSection = WidgetSection.TOP
                }

            updateWidget(
                widgetAppId = "payapp_badges",
                newRender = badgeWidgetRender,
                spanColumns = -1,
                section = widgetSection,
                pinToBottom = true,
                // Transparent background to let theme show through
                backgroundColor = "rgba(40,60,120,0.75)",
                // No border so it feels like part of the bar
                showBorder = false
            )

            // This lets us update the badges every 10 seconds if we need to
            scheduleIntervalTimer(
                id = "BadgeUpdate",
                intervalMs = 10_000L
            )
        }
    }

}
