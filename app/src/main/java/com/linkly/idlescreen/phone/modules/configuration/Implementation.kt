package com.linkly.idlescreen.phone.modules.configuration

import com.linkly.idlescreen.phone.idle.BadgeBarPosition
import com.linkly.idlescreen.phone.idle.IconText
import com.linkly.idlescreen.phone.idle.RenderNode
import com.linkly.idlescreen.phone.idle.RenderType
import com.linkly.idlescreen.phone.idle.CardLogoPosition
import com.linkly.idlescreen.phone.idle.WidgetSection
import com.linkly.idlescreen.phone.plugin.PayAppBaseModule
import com.linkly.idlescreen.phone.plugin.ModuleManifestInterface
import com.linkly.idlescreen.phone.plugin.ModuleResult
import com.linkly.idlescreen.phone.plugin.PluginManager

class ConfigurationModule : PayAppBaseModule() {

    override val manifest: ModuleManifestInterface = ConfigurationManifest()

    override fun onPowerUp(): ModuleResult {
        moduleEnabled = true;
        return ModuleResult.Continue
    }

    override fun onModuleEnabled() {
        debug("onModuleEnabled")
    }

    private var badgeBarPosition: BadgeBarPosition = BadgeBarPosition.NONE

    override fun onSystemReady(): ModuleResult{


       // PluginManager.setStatusBarQuickLaunchVisible(false)
        //PluginManager.setWidgetsEnabled(false)

        // Get these from TMS and configure the status bar

        // --------- General PayApp Configuration --------------

        val defaultLaunchModule = getConfigVar("defaultLaunchModule", "purchase")
        val disableAllToasts = getConfigVar("disableAllToasts", false)
        val disableAllWidgets = getConfigVar("disableAllWidgets", false)
        val disableAllBadges = getConfigVar("disableAllBadges", false)
        val disableQuickLaunch = getConfigVar("disableQuickLaunch", false)

        // If configured, hide the entire quick-launch bar on the status bar.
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
        val launchBarSettings = getConfigVar("launchBarSettings", "{}")


        //--------- Status Bar Configuration --------------

        val bannerName: String = getConfigVar("BannerName", "icons/anzwl_header3.png")
        val bannerHeight = getConfigVar("BannerHeight", 0)
        val timeFormat = getConfigVar("TimeFormat", "HH:mm a")
        val dateFormat = getConfigVar("DateFormat", "dd/MM/yyyy")

        val showTime = timeFormat != ""
        val showDate = dateFormat != ""

        setStatusBarBanner(
            file = bannerName,
            heightDp = bannerHeight,
            contentScale = "FIT",
            clickable = false,
            action = null
        )
        updateStatusBarTime(show = showTime, format = timeFormat)
        updateStatusBarDate(show = showDate, format = dateFormat)

        badgeBarPosition = getEnumFromConfig("BadgeBarPosition", BadgeBarPosition.ON_STATUS_BAR, values = BadgeBarPosition.entries.toTypedArray())
   //     badgeBarPosition = PluginManager.enumFromConfig(::getConfigVar,"BadgeBarPosition", BadgeBarPosition.ON_STATUS_BAR)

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
        //--------- Card Logos in the Status Bar --------------
        val cardLogoPosition  = getEnumFromConfig("CardLogoPosition", CardLogoPosition.BOTTOM_OF_SCREEN, values = CardLogoPosition.entries.toTypedArray())
        val cardLogoSize = getConfigVar("CardLogoSize", 50)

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

    // Tracks the last badge-update timestamp this module has reacted to.
    // Starts at 0L so the first timer tick will always draw once if badges exist.
    private var lastSeenBadgeUpdateMs: Long = 0L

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
