package com.linkly.idlescreen.phone.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.linkly.idlescreen.phone.plugin.ModuleCallbacks
import com.linkly.idlescreen.phone.plugin.PayAppInterface
import com.linkly.idlescreen.phone.plugin.PluginManager


@Composable
fun IdleBody(
    theme: IdleScreenLayout,
    widgetsState: List<WidgetPayload>,
    statusBarState: StatusBarPayload?,
    advertisingState: AdvertisingPayload?,
    launchBarState: LaunchBarPayload?,
    launchBarPluginEntries: List<LaunchBarItem>,
    modules: List<PayAppInterface>,
    moduleCallbacks: ModuleCallbacks,
    widgetGridAutoColumns: Int,
    setWidgetGridAutoColumns: (Int) -> Unit,
    asset: (String?) -> String?,
    dispatch: (Action?) -> Unit,
    launcherState: Boolean,
) {

    Background(theme, ::asset)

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
            WidgetGrid(theme, systemBarWidgets, asset, dispatch)
            Spacer(Modifier.height(gap))
        }

        // --- Status bar + side-effect widgets (badges, card logos) ---
        statusBarState?.let { sb ->
            StatusBar(theme, sb, asset, dispatch)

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
                    drawBadgesAsWidget(theme, moduleCallbacks)
                }
            }
        }

        // --- Top widget section (above advertising) ---
        DrawWidgetSection(
            theme = theme,
            widgets = topSectionWidgets,
            gap = gap,
            asset = asset,
            dispatch = dispatch
        )

        // Middle: advertising fills remaining space; if none, spacer keeps bottom anchored
        if (advertisingState != null) {
            Box(modifier = Modifier.weight(1f)) {
                Advertising(theme, advertisingState, asset, dispatch)
            }
        } else {
            Spacer(Modifier.weight(1f))
        }

        // --- Bottom widget + LaunchBar section ---
        Column(modifier = Modifier.wrapContentHeight()) {

            DrawWidgetSection(
                theme = theme,
                widgets = bottomSectionWidgets,
                gap = gap,
                asset = asset,
                dispatch = dispatch
            )

            launchBarState?.let { baseLaunchBar ->

                val merged = mergeLaunchBarPayload(
                    theme = theme,
                    baseLaunchBar = baseLaunchBar,
                    pluginEntries = launchBarPluginEntries,
                    modules = modules
                )

                if (merged.items.isNotEmpty()) {
                    LaunchBar(theme, merged, asset, dispatch)
                }
            }
        }
    }

    // Wandering sprites over idle screen, driven by all active spriteConfigs
    RenderIdleSprites(asset = ::asset, isLauncherOpen = launcherState)

}

@Composable
fun DrawWidgetSection(
    theme: IdleScreenLayout,
    widgets: List<WidgetPayload>,
    gap: Dp,
    asset: (String?) -> String?,
    dispatch: (Action?) -> Unit
) {
    if (widgets.isEmpty()) return

    val (pinnedTop, rest) = widgets.partition { it.pinToTop }
    val (pinnedBottom, normal) = rest.partition { it.pinToBottom }

    @Composable
    fun draw(list: List<WidgetPayload>) {
        if (list.isNotEmpty()) {
            WidgetGrid(theme, list, asset, dispatch)
            Spacer(Modifier.height(gap))
        }
    }

    draw(pinnedTop)
    draw(normal)
    draw(pinnedBottom)
}
fun mergeLaunchBarPayload(
    theme: IdleScreenLayout,
    baseLaunchBar: LaunchBarPayload,
    pluginEntries: List<LaunchBarItem>,
    modules: List<PayAppInterface>, // <- your real type
): LaunchBarPayload {

    val themeLaunchBarStyle = theme.style.launchBar
    val autoBuild = themeLaunchBarStyle.autoBuild ?: true

    return if (!autoBuild) {
        val themeItems: List<LaunchBarItem> =
            themeLaunchBarStyle.items?.map { cfg ->

                val module = modules.find { it.enginePlugin?.manifest?.moduleId == cfg.appId }
                val manifest = module?.enginePlugin?.manifest
                val screen = manifest?.findScreenByName(cfg.screenName)

                val launchIcon: String = cfg.icon ?: screen?.icon ?: "icons/apps.png"
                val label: String = cfg.label ?: screen?.label ?: "App"

                val action = when (cfg.type) {
                    "launchApp" -> Action(
                        type = ActionType.LAUNCH_APP,
                        appId = cfg.appId,
                        reason = cfg.screenName
                    )
                    "openLauncher" -> Action(type = ActionType.OPEN_APP_LAUNCHER)
                    else -> null
                } ?: Action(type = ActionType.OPEN_APP_LAUNCHER)

                LaunchBarItem(
                    id = label,
                    appId = action.appId,
                    icon = launchIcon,
                    label = label,
                    badge = null,
                    onClick = action
                )
            } ?: emptyList()

        baseLaunchBar.copy(items = themeItems)
    } else {
        val combinedItems = pluginEntries + baseLaunchBar.items
        baseLaunchBar.copy(items = combinedItems)
    }
}
