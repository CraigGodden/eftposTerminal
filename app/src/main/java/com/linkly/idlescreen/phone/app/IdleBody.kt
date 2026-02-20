package com.linkly.idlescreen.phone.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.linkly.idlescreen.phone.plugin.PluginManager


@Composable
fun IdleBody(
    widgetsState: List<WidgetPayload>,
    statusBarState: StatusBarPayload?,
    advertisingState: AdvertisingPayload?,
    launchBarState: LaunchBarPayload?,
    launchBarPluginEntries: List<LaunchBarItem>,
    badges: List<AppLineBadge>,
    setWidgetGridAutoColumns: (Int) -> Unit,
    launcherState: Boolean,
    isCovered: Boolean = false
) {
    val theme = PluginManager.getTheme()!!
    if (isCovered) return

    Background()

    // Theme model already stores this as an enum (LaunchBarPosition).
    val launchBarPosition = theme.style.launchBar.position

    val showLaunchBar = launchBarState != null && launchBarPluginEntries.isNotEmpty()

    when (launchBarPosition) {
        LaunchBarPosition.LEFT, LaunchBarPosition.RIGHT -> {
            Row(Modifier.fillMaxSize()) {
                if (showLaunchBar && launchBarPosition == LaunchBarPosition.LEFT) {
                    LaunchBarRail(theme, launchBarPluginEntries)
                }

                Box(Modifier.weight(1f).fillMaxSize()) {
                    IdleMainContent(
                        theme = theme,
                        widgetsState = widgetsState,
                        statusBarState = statusBarState,
                        advertisingState = advertisingState,
                        badges = badges,
                        setWidgetGridAutoColumns = setWidgetGridAutoColumns,
                        launcherState = launcherState,
                    )
                }

                if (showLaunchBar && launchBarPosition == LaunchBarPosition.RIGHT) {
                    LaunchBarRail(theme, launchBarPluginEntries)
                }
            }
        }

        LaunchBarPosition.TOP, LaunchBarPosition.BOTTOM, LaunchBarPosition.NONE -> {
            Column(Modifier.fillMaxSize()) {
                if (showLaunchBar && launchBarPosition == LaunchBarPosition.TOP) {
                    LaunchBarStrip(theme, launchBarPluginEntries)
                }

                Box(Modifier.weight(1f).fillMaxSize()) {
                    IdleMainContent(
                        theme = theme,
                        widgetsState = widgetsState,
                        statusBarState = statusBarState,
                        advertisingState = advertisingState,
                        badges = badges,
                        setWidgetGridAutoColumns = setWidgetGridAutoColumns,
                        launcherState = launcherState,
                    )
                }

                if (showLaunchBar && launchBarPosition == LaunchBarPosition.BOTTOM) {
                    LaunchBarStrip(theme, launchBarPluginEntries)
                }
            }
        }
    }
}

@Composable
private fun LaunchBarRail(theme: IdleScreenLayout, items: List<LaunchBarItem>) {
    val railWidth = theme.style.launchBar.asVerticalWidthDp?.dp ?: (theme.style.launchBar.iconSizeDp.dp * 2)
    Box(
        modifier = Modifier
            .fillMaxHeight()
            .width(railWidth)
    ) {
        LaunchBar(theme, items)
    }
}

@Composable
private fun LaunchBarStrip(theme: IdleScreenLayout, items: List<LaunchBarItem>) {
    LaunchBar(theme, items)
}

@Composable
private fun IdleMainContent(
    theme: IdleScreenLayout,
    widgetsState: List<WidgetPayload>,
    statusBarState: StatusBarPayload?,
    advertisingState: AdvertisingPayload?,
    badges: List<AppLineBadge>,
    setWidgetGridAutoColumns: (Int) -> Unit,
    launcherState: Boolean,
) {
    Column(Modifier.fillMaxSize()) {
        val (systemBarWidgets, nonSystemBarWidgets) =
            widgetsState.partition { it.section == WidgetSection.SYSTEM_BAR }

        val (topSectionWidgets, bottomSectionWidgets1) =
            nonSystemBarWidgets.partition { it.section == WidgetSection.TOP }

        val (bottomSectionWidgets, _) =
            bottomSectionWidgets1.partition { it.section == WidgetSection.BOTTOM }

        val containerStyle = theme.style.widgetSectionContainer
        val gap = containerStyle.gapDp?.dp ?: 4.dp

        val autoCols = rememberWidgetGridAutoColumns()
        LaunchedEffect(autoCols) { setWidgetGridAutoColumns(autoCols) }

        if (systemBarWidgets.isNotEmpty()) {
            WidgetGrid(theme, systemBarWidgets, PluginManager.dispatch)
            Spacer(Modifier.height(gap))
        }

        statusBarState?.let { sb ->
            StatusBar(theme, sb)

            val cardLogoPos = theme.style.cardLogoBar?.position ?: CardLogoPosition.NONE.name
            val badgePos = theme.style.badgeBar?.position ?: BadgeBarPosition.NONE.name
            val badgeOnStatusBar = (badgePos == BadgeBarPosition.ON_STATUS_BAR.name)

            LaunchedEffect(cardLogoPos, badgePos) {
                val shouldDrawCardLogosAsWidget =
                    cardLogoPos != CardLogoPosition.NONE.name &&
                            (cardLogoPos == CardLogoPosition.BOTTOM_OF_SCREEN.name ||
                                    cardLogoPos == CardLogoPosition.AFTER_STATUS_BAR.name ||
                                    cardLogoPos == CardLogoPosition.TOP_OF_SCREEN.name)

                if (shouldDrawCardLogosAsWidget) drawCardLogoAsWidget(theme)

                val shouldDrawBadgesAsWidget =
                    badgePos != BadgeBarPosition.NONE.name && !badgeOnStatusBar

                if (shouldDrawBadgesAsWidget) drawBadgesAsWidget(theme, badges)
            }
        }

        DrawWidgetSection(theme, topSectionWidgets, gap)

        if (advertisingState != null) {
            Box(modifier = Modifier.weight(1f)){
                Advertising(theme, advertisingState)
            }
        } else {
            Spacer(Modifier.weight(1f))
        }

        DrawWidgetSection(theme, bottomSectionWidgets, gap)
    }

    RenderIdleSprites(isLauncherOpen = launcherState)
}

@Composable
fun DrawWidgetSection(
    theme: IdleScreenLayout,
    widgets: List<WidgetPayload>,
    gap: Dp,
) {
    if (widgets.isEmpty()) return

    val (pinnedTop, rest) = widgets.partition { it.pinToTop }
    val (pinnedBottom, normal) = rest.partition { it.pinToBottom }

    @Composable
    fun draw(list: List<WidgetPayload>) {
        if (list.isNotEmpty()) {
            WidgetGrid(theme, list, PluginManager.dispatch)
            Spacer(Modifier.height(gap))
        }
    }

    draw(pinnedTop)
    draw(normal)
    draw(pinnedBottom)
}
