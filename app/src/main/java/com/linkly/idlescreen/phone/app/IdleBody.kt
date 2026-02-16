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


@Composable
fun IdleBody(
    theme: IdleScreenLayout,
    widgetsState: List<WidgetPayload>,
    statusBarState: StatusBarPayload?,
    advertisingState: AdvertisingPayload?,
    launchBarState: LaunchBarPayload?,
    launchBarPluginEntries: List<LaunchBarItem>,
    modules: List<BaseModule>,
    badges: List<AppLineBadge>,
    setWidgetGridAutoColumns: (Int) -> Unit,
    dispatch: (Action?) -> Unit,
    launcherState: Boolean,
    isCovered: Boolean = false   // true if we dont need the Idle to render
) {

    LaunchedEffect(isCovered) {
        if (isCovered) return@LaunchedEffect
    }
    //if (isCovered) return

    Background(theme)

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
            WidgetGrid(theme, systemBarWidgets, dispatch)
            Spacer(Modifier.height(gap))
        }

        // --- Status bar + side-effect widgets (badges, card logos) ---
        statusBarState?.let { sb ->
            StatusBar(theme, sb, dispatch)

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
            dispatch = dispatch
        )

        // Middle: advertising fills remaining space; if none, spacer keeps bottom anchored
        if (advertisingState != null) {
            Box(modifier = Modifier.weight(1f)) {
                Advertising(theme, advertisingState,dispatch)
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
                dispatch = dispatch
            )

            launchBarPluginEntries.let {
                launchBarState?.let { baseLaunchBar ->

//                    val en = baseLaunchBar.copy(items = launchBarPluginEntries)
 //                   LaunchBar(theme, en,  dispatch)
                    LaunchBar(theme, launchBarPluginEntries,  dispatch)


//                    val merged = mergeLaunchBarPayload(
//                        theme = theme,
//                        baseLaunchBar = baseLaunchBar,
//                        pluginEntries = launchBarPluginEntries,
//                        modules = modules
//                    )
//
//                    if (merged.items.isNotEmpty()) {
//                        LaunchBar(theme, merged,  dispatch)
//                    }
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
    dispatch: (Action?) -> Unit
) {
    if (widgets.isEmpty()) return

    val (pinnedTop, rest) = widgets.partition { it.pinToTop }
    val (pinnedBottom, normal) = rest.partition { it.pinToBottom }

    @Composable
    fun draw(list: List<WidgetPayload>) {
        if (list.isNotEmpty()) {
            WidgetGrid(theme, list, dispatch)
            Spacer(Modifier.height(gap))
        }
    }

    draw(pinnedTop)
    draw(normal)
    draw(pinnedBottom)
}

//
//fun mergeLaunchBarPayload(
//    theme: IdleScreenLayout,
//    baseLaunchBar: LaunchBarPayload,
//    pluginEntries: List<LaunchBarItem>,
//    modules: List<BaseModule>, // <- your real type
//): LaunchBarPayload {
//
//    val themeLaunchBarStyle = theme.style.launchBar
//
//    val autoBuild = true;//themeLaunchBarStyle.autoBuild ?: true
//
////    return if (!autoBuild)
////    {
////        val themeItems: List<LaunchBarItem> =
////            themeLaunchBarStyle.items?.map { cfg ->
////
////                val module = modules.find { it.manifest.moduleId == cfg.appId }
////                val manifest = module?.manifest
////                val screen = manifest?.findScreenByName(cfg.screenName)
////
////                val launchIcon: String = cfg.icon ?: screen?.icon ?: "icons/apps.png"
////                val label: String = cfg.label ?: screen?.label ?: "App"
////
////                val action = when (cfg.type) {
////                    "launchApp" -> Action(
////                        type = ActionType.LAUNCH_APP,
////                        appId = cfg.appId,
////                        reason = cfg.screenName
////                    )
////                    "openLauncher" -> Action(type = ActionType.OPEN_APP_LAUNCHER)
////                    else -> null
////                } ?: Action(type = ActionType.OPEN_APP_LAUNCHER)
////
////                LaunchBarItem(
////                    id = label,
////                    appId = action.appId,
////                    icon = launchIcon,
////                    label = label,
////                    badge = null,
////                    onClick = action
////                )
////            } ?: emptyList()
////
////        baseLaunchBar.copy(items = themeItems)
////    } else
////    {
//        // Merge plugin entries and base entries, and de-dupe while preserving first occurrence.
//        val combinedItems = (pluginEntries + baseLaunchBar.items)
//        val deduped = combinedItems
//            .distinctBy { (it.appId ?: "") + "|" + it.id }
//       return  baseLaunchBar.copy(items = deduped)
//   // }
//}

