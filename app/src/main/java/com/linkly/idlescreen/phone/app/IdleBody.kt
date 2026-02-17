package com.linkly.idlescreen.phone.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.linkly.idlescreen.phone.plugin.BaseModule
import com.linkly.idlescreen.phone.plugin.PluginManager


@Composable
fun IdleBody(
 //   theme: IdleScreenLayout,
    widgetsState: List<WidgetPayload>,
    statusBarState: StatusBarPayload?,
    advertisingState: AdvertisingPayload?,
    launchBarState: LaunchBarPayload?,
    launchBarPluginEntries: List<LaunchBarItem>,
    //modules: List<BaseModule>,
    badges: List<AppLineBadge>,
    setWidgetGridAutoColumns: (Int) -> Unit,
    launcherState: Boolean,
    isCovered: Boolean = false   // true if we dont need the Idle to render
) {
    val theme = PluginManager.getTheme()!!
    LaunchedEffect(isCovered) {
        if (isCovered) return@LaunchedEffect
    }
    Background()

    Column(Modifier.fillMaxSize()) {

        // Partition widgets once into sections
        val (systemBarWidgets, nonSystemBarWidgets) =
            widgetsState.partition { it.section == WidgetSection.SYSTEM_BAR }

        val (topSectionWidgets, bottomSectionWidgets1) =
            nonSystemBarWidgets.partition { it.section == WidgetSection.TOP }

        val (bottomSectionWidgets, _) =
            bottomSectionWidgets1.partition { it.section == WidgetSection.BOTTOM }

        val containerStyle = theme.style.widgetSectionContainer
        val gap = containerStyle.gapDp?.dp ?: 4.dp

        // Recompute and cache autoColumns so non-composable callbacks can query it.
        // NOTE: keep this assignment here so it updates as the UI measures.
        val autoCols = rememberWidgetGridAutoColumns()
        LaunchedEffect(autoCols) { setWidgetGridAutoColumns(autoCols) }

        // --- System-bar widget section (very top, above StatusBar) ---
        if (systemBarWidgets.isNotEmpty()) {
            WidgetGrid(theme, systemBarWidgets, PluginManager.dispatch)
            Spacer(Modifier.height(gap))
        }

        // --- Status bar + side-effect widgets (badges, card logos) ---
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

                if (shouldDrawCardLogosAsWidget) {
                    drawCardLogoAsWidget(theme)
                }

                val shouldDrawBadgesAsWidget =
                    badgePos != BadgeBarPosition.NONE.name && !badgeOnStatusBar

                if (shouldDrawBadgesAsWidget) {
                    drawBadgesAsWidget(theme, badges)
                }
            }
        }

        // --- Top widget section (above advertising) ---
        DrawWidgetSection(
            theme = theme,
            widgets = topSectionWidgets,
            gap = gap,
        )

        // Middle: advertising fills remaining space; if none, spacer keeps bottom anchored
        if (advertisingState != null) {
            Box(modifier = Modifier.weight(1f)) {
                Advertising(theme, advertisingState)
            }
        } else {
            Spacer(Modifier.weight(1f))
        }

        // --- Bottom widget + LaunchBar section ---
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight(unbounded = true)
        ) {

            DrawWidgetSection(
                theme = theme,
                widgets = bottomSectionWidgets,
                gap = gap,
            )

            launchBarPluginEntries.let {
                launchBarState?.let { baseLaunchBar ->
                    LaunchBar(theme, launchBarPluginEntries)
                }
            }
        }
    }

    // Wandering sprites over idle screen, driven by all active spriteConfigs
    RenderIdleSprites( isLauncherOpen = launcherState)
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

