package com.linkly.idlescreen.phone.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.linkly.idlescreen.phone.plugin.PluginManager
import com.linkly.idlescreen.phone.components.resolveThemeColor
import com.linkly.idlescreen.phone.components.toColor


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

    val leftPaneStyle = theme.style.leftPane
    val rightPaneStyle = theme.style.rightPane
    val showLeftPane = (leftPaneStyle?.widthInWidgets ?: 0) > 0
    val showRightPane = (rightPaneStyle?.widthInWidgets ?: 0) > 0

    when (launchBarPosition) {
        LaunchBarPosition.LEFT, LaunchBarPosition.RIGHT -> {
            Row(Modifier.fillMaxSize()) {
                if (showLaunchBar && launchBarPosition == LaunchBarPosition.LEFT) {
                    LaunchBarRail(theme, launchBarPluginEntries)
                }

                // Pane is on the inside of the LaunchBar (between rail and center).
                if (showLeftPane) {
                    SidePane(
                        theme = theme,
                        style = leftPaneStyle!!,
                        widgets = widgetsState,
                        section = WidgetSection.LEFT_PANE
                    )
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

                // Pane is on the inside of the LaunchBar (between center and rail).
                if (showRightPane) {
                    SidePane(
                        theme = theme,
                        style = rightPaneStyle!!,
                        widgets = widgetsState,
                        section = WidgetSection.RIGHT_PANE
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

                Row(Modifier.weight(1f).fillMaxSize()) {
                    if (showLeftPane) {
                        SidePane(
                            theme = theme,
                            style = leftPaneStyle!!,
                            widgets = widgetsState,
                            section = WidgetSection.LEFT_PANE
                        )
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

                    if (showRightPane) {
                        SidePane(
                            theme = theme,
                            style = rightPaneStyle!!,
                            widgets = widgetsState,
                            section = WidgetSection.RIGHT_PANE
                        )
                    }
                }

                if (showLaunchBar && launchBarPosition == LaunchBarPosition.BOTTOM) {
                    LaunchBarStrip(theme, launchBarPluginEntries)
                }
            }
        }
    }
}

@Composable
private fun SidePane(
    theme: IdleScreenLayout,
    style: SidePaneStyle,
    widgets: List<WidgetPayload>,
    section: WidgetSection,
) {
    val wInWidgets = (style.widthInWidgets ?: 0).takeIf { it > 0 } ?: return

    // Inner container (widget section container styling) so pane widgets draw inside a dedicated container.
    val containerStyle = theme.style.widgetSectionContainer
    val containerBorderWidth = containerStyle.borderWidthDp.dp
    val containerPadding = containerStyle.paddingDp?.dp ?: 0.dp

    // Pane geometry:
    // widthInWidgets should mean: the INNER widget grid can fit exactly N fixed-width columns.
    // So we size the OUTER pane to include:
    // - requested grid width (N * targetWidgetWidth)
    // - outer pane padding (style.paddingDp)
    // - inner container padding + border (widgetSectionContainer)
    val gridWidth = getWidgetWidth() * wInWidgets
    val outerPadding = style.paddingDp.dp
    val innerChrome = (containerPadding * 2) + (containerBorderWidth * 2)
    val paneWidth = gridWidth + (outerPadding * 2) + innerChrome

    val h = style.heightDp ?: 0
    val fillHeight = h <= 0

    val defaultBg = "#33000000"
    val bg: Color = style.background
        ?.let { raw -> theme.resolveThemeColor(raw) ?: raw.toColor() }
        ?: defaultBg.let { raw -> theme.resolveThemeColor(raw) ?: raw.toColor() }
    val borderColor: Color? = style.borderColor?.let { raw -> theme.resolveThemeColor(raw) ?: raw.toColor() }
    val borderWidth = style.borderWidthDp.dp
    val shape = RoundedCornerShape(style.cornerRadiusDp.dp)

    val mustFit = style.mustFit
    val paneWidgets = widgets.filter {
        it.section == section &&
            if (mustFit) {
                it.spanColumns <= wInWidgets && it.spanColumns != -1
            } else true
    }

    val containerBg: Color = (theme.resolveThemeColor(containerStyle.background) ?: containerStyle.background.toColor())
    val containerBorderColor: Color? = containerStyle.borderColor?.let { raw -> theme.resolveThemeColor(raw) ?: raw.toColor() }
    val containerCornerRadius = containerStyle.cornerRadiusDp.dp
    val containerShape = RoundedCornerShape(containerCornerRadius)

    Box(
        modifier = Modifier
            .width(paneWidth)
            .let { base -> if (fillHeight) base.fillMaxHeight() else base.height(h.dp) }
            .clip(shape)
            .background(bg)
            .let { base ->
                if (borderColor != null && borderWidth > 0.dp) base.border(borderWidth, borderColor, shape) else base
            }
            .padding(outerPadding)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(containerShape)
                .background(containerBg)
                .let { base ->
                    if (containerBorderColor != null && containerBorderWidth > 0.dp) {
                        base.border(containerBorderWidth, containerBorderColor, containerShape)
                    } else base
                }
                .padding(containerPadding)
        ) {
            if (paneWidgets.isNotEmpty()) {
                WidgetGrid(theme, paneWidgets, columnsOverride = wInWidgets)
            }
        }
    }
}

@Composable
private fun LaunchBarRail(theme: IdleScreenLayout, items: List<LaunchBarItem>) {

    val railWidth =
        theme.style.launchBar.asVerticalWidthWidget?.let { multiplier ->
            getWidgetWidth() * multiplier
        }
            ?: theme.style.launchBar.asVerticalWidthDp?.dp
            ?: (theme.style.launchBar.iconSizeDp.dp * 2)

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
        // Exclude pane widgets from the center so they don't render twice.
        val centerWidgets = widgetsState.filter {
            it.section != WidgetSection.LEFT_PANE && it.section != WidgetSection.RIGHT_PANE
        }

        val (systemBarWidgets, nonSystemBarWidgets) =
            centerWidgets.partition { it.section == WidgetSection.SYSTEM_BAR }

        val (topSectionWidgets, bottomSectionWidgets1) =
            nonSystemBarWidgets.partition { it.section == WidgetSection.TOP }

        val (bottomSectionWidgets, _) =
            bottomSectionWidgets1.partition { it.section == WidgetSection.BOTTOM }

        val containerStyle = theme.style.widgetSectionContainer
        val gap = containerStyle.gapDp?.dp ?: 4.dp

        val autoCols = rememberWidgetGridAutoColumns()
        LaunchedEffect(autoCols) { setWidgetGridAutoColumns(autoCols) }

        if (systemBarWidgets.isNotEmpty()) {
            WidgetGrid(theme, systemBarWidgets)
            Spacer(Modifier.height(gap))
        }

        statusBarState?.let { sb ->
            StatusBar(theme, sb)

            val cardLogoPos = theme.style.cardLogoBar?.position ?: CardLogoPosition.NONE.name
            val badgePos = theme.style.badgeBar?.position ?: BadgeBarPosition.NONE
            val badgeOnStatusBar = (badgePos == BadgeBarPosition.ON_STATUS_BAR)

            LaunchedEffect(cardLogoPos, badgePos) {
                val shouldDrawCardLogosAsWidget =
                         cardLogoPos != CardLogoPosition.NONE &&
                         (cardLogoPos == CardLogoPosition.BOTTOM_OF_SCREEN ||
                          cardLogoPos == CardLogoPosition.AFTER_STATUS_BAR ||
                          cardLogoPos == CardLogoPosition.TOP_OF_SCREEN ||
                          cardLogoPos == CardLogoPosition.LEFT_PANE ||
                          cardLogoPos == CardLogoPosition.RIGHT_PANE
                        )

                if (shouldDrawCardLogosAsWidget)
                    drawCardLogoAsWidget(theme)

                val shouldDrawBadgesAsWidget =
                    badgePos != BadgeBarPosition.NONE && !badgeOnStatusBar

                if (shouldDrawBadgesAsWidget)
                    drawBadgesAsWidget(theme, badges)
            }
        }

        DrawWidgetSection(theme, topSectionWidgets, gap)

        if (advertisingState != null) {
            Box(modifier = Modifier.weight(1f)) {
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
            WidgetGrid(theme, list)
            Spacer(Modifier.height(gap))
        }
    }

    draw(pinnedTop)
    draw(normal)
    draw(pinnedBottom)
}
