package com.linkly.idlescreen.phone.modules.configuration

import com.linkly.idlescreen.phone.idle.IconText
import com.linkly.idlescreen.phone.idle.RenderNode
import com.linkly.idlescreen.phone.idle.RenderType
import com.linkly.idlescreen.phone.idle.StatusBarCardLogoPosition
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

    override fun onSystemReady(): ModuleResult{

        // Get these from TMS and configure the status bar

        // --------- General PayApp Configuration --------------

        val defaultLaunchModule = getConfigVar("defaultLaunchModule", "purchase")
        val disableAllToasts = getConfigVar("disableAllToasts", false)
        val disableAllWidgets = getConfigVar("disableAllWidgets", false)
        val disableAllBadges = getConfigVar("disableAllBadges", false)
        val disableQuickLaunch = getConfigVar("disableQuickLaunch", false)

        /*     TODO

        - ensure the PluginManager


         */

        // --------- Launch Bar Configuration --------------
        val launchBarSettings = getConfigVar("launchBarSettings", "{}")


        //--------- Status Bar Configuration --------------

       // val bannerName: String = getConfigVar("BannerName", "")
        //val bannerName: String = getConfigVar("BannerName", "icons/david-jones.png")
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


        var badgeBarPosition = getConfigVar("BadgeBarPosition", "BOTTOM_OF_SCREEN")
        if (disableAllBadges)
            badgeBarPosition = "NONE"



        //--------- Card Logos in the Status Bar --------------
        // Options: NONE, BOTTOM_OF_SCREEN, BEFORE_BANNER, AFTER_BANNER, AFTER_DATE, AFTER_BADGES


        val cardLogoPositionStr = getConfigVar("CardLogoPosition", "AFTER_BADGES")
        val cardLogoPosition = enumValues<StatusBarCardLogoPosition>()
            .firstOrNull { it.name.equals(cardLogoPositionStr, ignoreCase = true) }
            ?: StatusBarCardLogoPosition.BOTTOM_OF_SCREEN
        val cardLogoSize = getConfigVar("CardLogoSize", 50)

        // Build a list of the logos the core PayApp supports.
        // TODO.   get these from the PayApp...
        var logos = listOf(
            IconText(icon = "icons/cards/visa.png"),
            IconText(icon = "icons/cards/mastercard.png"),
            IconText(icon = "icons/cards/amex.png" ),
            IconText(icon = "icons/cards/diners.png" ),
            IconText(icon = "icons/cards/applepay.png" ),
            IconText(icon = "icons/cards/eftpos.png" ),
            IconText(icon = "icons/cards/eftpos.png" ),IconText(icon = "icons/cards/eftpos.png" ),

            )
        // Add any additional card logos from other installed PayApps
        val cll = PluginManager.getCardLogoList()
        for(item in cll){
            logos = logos + IconText(icon = item.icon)
        }

        if (badgeBarPosition == "BOTTOM_OF_SCREEN"  || badgeBarPosition == "BEFORE_STATUS_BAR" ||
            badgeBarPosition == "AFTER_STATUS_BAR"  || badgeBarPosition == "NONE"
            )
        {
            setStatusBarBadgesEnabled(false)
            if (badgeBarPosition != "NONE") {
                drawBadgesAsWidget(badgeBarPosition);
            }
        }

        // Render the card logos if applicable
        if (logos.isNotEmpty() && cardLogoPositionStr != "NONE") {
            if (cardLogoPositionStr == "BOTTOM_OF_SCREEN") {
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
        return ModuleResult.Continue
    }

    override fun onModuleDisabled() {
       debug("onModuleDisabled")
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
            spanColumns = 2,
            section = WidgetSection.BOTTOM,
            pinToBottom = true,
            backgroundColor = "#00000000",
            showBorder = false
        )
    }

    private fun drawBadgesAsWidget(badgeBarPosition: String)
    {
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
                spanColumns = 2,
                section = widgetSection,
                pinToBottom = true,
                // Transparent background to let theme show through
                backgroundColor = "rgba(40,60,120,0.75)",
                // No border so it feels like part of the bar
                showBorder = false
            )
        }
    }

}
