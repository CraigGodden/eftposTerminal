package com.linkly.idlescreen.phone.app
import com.linkly.idlescreen.phone.plugin.ModuleCallbacks
import com.linkly.idlescreen.phone.plugin.PluginManager


fun asset(rel: String?): String? {
    val raw = rel?.trim().orEmpty()
    if (raw.isBlank()) return null

    // If the caller already gave us an absolute URI/URL, don't try to re-wrap it.
    if (
        raw.startsWith("file://") ||
        raw.startsWith("content://") ||
        raw.startsWith("android.resource://") ||
        raw.startsWith("http://") ||
        raw.startsWith("https://")
    ) {
        return raw
    }
    val rel2 = raw.removePrefix("/")

    return "file:///android_asset/idle/$rel2"
}

fun drawCardLogoAsWidget(theme: IdleScreenLayout) {
    val logoSize = theme.style.cardLogoBar?.iconSizeDp ?: 0
    val iconRowSizeDp = if (logoSize > 0) logoSize else null

    val cardLogoRender = RenderNode(
        type = RenderType.CARD_LOGO_SECTION,
        cardLogo = RenderCardLogoConfig(
            icons = PluginManager.getInUseLogos(),
            iconSizeDp = iconRowSizeDp,
        ),
    )
    var pinToBottom = false
    var pinToTop = false

    val ws = if (theme.style.cardLogoBar?.position == CardLogoPosition.BOTTOM_OF_SCREEN.name) {
        pinToBottom = true
        WidgetSection.BOTTOM
    } else
    {
        pinToTop = true;
        if (theme.style.cardLogoBar?.position == CardLogoPosition.TOP_OF_SCREEN.name)
        {
            WidgetSection.SYSTEM_BAR
        }
        else {
            WidgetSection.TOP
        }
    }


    PluginManager.updateWidget(
        appId = "_cardLogoWidget_",
        newRender = cardLogoRender,
        spanColumns = -1,
        section = ws,
        pinToBottom = pinToBottom,
        pinToTop = pinToTop,
        backgroundColor = "#00000000",
        onClick = null,
        showBorder = false
    )
}

fun drawBadgesAsWidget(theme: IdleScreenLayout, moduleCallbacks: ModuleCallbacks) {
    val badges = moduleCallbacks.getStatusBarBadges()
    val badgeBarPosition = BadgeBarPosition.valueOf(theme.style.badgeBar?.position?:"ON_STATUS_BAR")

    if (badges.isNotEmpty()) {
        // Build a widget that renders the badges using the BADGE_LIST RenderType.
        val badgeWidgetRender = RenderNode(
            type = RenderType.CARD,
            header = RenderNode(
                type = RenderType.BADGE_LIST,
                badges = badges
            )
        )
        val badgeWidgetRender2 = RenderNode(
            type = RenderType.BADGE_LIST,
            badges = badges
        )

        var widgetSection = WidgetSection.BOTTOM
        if (badgeBarPosition == BadgeBarPosition.BEFORE_STATUS_BAR) {
            widgetSection = WidgetSection.SYSTEM_BAR
        }
        else
            if (badgeBarPosition == BadgeBarPosition.AFTER_STATUS_BAR) {
                widgetSection = WidgetSection.TOP
            }

        PluginManager.updateWidget(
            appId = "payapp_badges",
            newRender = badgeWidgetRender2,
            spanColumns = -1,
            section = widgetSection,
            pinToBottom = true,
            // Transparent background to let theme show through
            backgroundColor = theme.style.badgeBar?.background,//"rgba(0,0,0,0.0)",
            // No border so it feels like part of the bar
            showBorder = false,
            onClick = null
        )

    }
}
