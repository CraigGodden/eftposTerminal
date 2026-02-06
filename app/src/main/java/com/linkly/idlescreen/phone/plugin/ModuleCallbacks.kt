package com.linkly.idlescreen.phone.plugin

import com.linkly.idlescreen.phone.app.Action
import com.linkly.idlescreen.phone.app.AdItem
import com.linkly.idlescreen.phone.app.AppLineBadge
import com.linkly.idlescreen.phone.app.RenderNode
import com.linkly.idlescreen.phone.app.StatusBarBanner
import com.linkly.idlescreen.phone.app.StatusBarCardLogos
import com.linkly.idlescreen.phone.app.WidgetSection
import com.linkly.idlescreen.phone.app.BadgeDotStyle
import com.linkly.idlescreen.phone.app.IdleToast
import com.linkly.idlescreen.phone.modules.PluginUiComposable
import kotlinx.serialization.json.JsonObject

/**
 * Callbacks exposed by the Idle host so modules/plugins can update
 * widgets, badges, system icons, and persist their own JSON vars.
 */
interface ModuleCallbacks {
//    fun updateWidget(appId: String, newRender: RenderNode)

    /** Globally enable or disable all module-driven widgets on the idle screen. */
    fun setWidgetsEnabled(enabled: Boolean)

    fun updateWidget(
        appId: String,
        newRender: RenderNode,
        onClick: Action?,
        spanColumns: Int = 1,
        section: WidgetSection = WidgetSection.BOTTOM,
        pinToTop: Boolean = false,
        pinToBottom: Boolean = false,
        backgroundColor: String? = null,
        showBorder: Boolean? = null,
        autoDismissAfterMs: Long? = null,
    )
    fun removeWidget(appId: String)

//    fun updateBadge(appId: String, badge: Int?)
    fun updateStatusBarBadge(
        key: String,
        icon: String?,
        text: String?,
        onClick: Action? = null,
        badgeValue: Int? = null,
        badgeDotStyleOverride: BadgeDotStyle? = null,
    )
    fun removeStatusBarBadge(key: String)

    /** Enable or disable rendering of status-bar badges globally. */
    fun setStatusBarBadgesEnabled(enabled: Boolean)

    /** Return the current list of status-bar badges as seen by the host. */
    fun getStatusBarBadges(): List<AppLineBadge>

    fun addSystemIcon(name: String, icon: String, text: String?)
    fun removeSystemIcon(name: String)

    // New: status bar time/date/banner controls
//    fun updateStatusBarTime(show: Boolean? = null, format: String? = null, icon: String? = null)
//    fun updateStatusBarDate(show: Boolean? = null, format: String? = null, icon: String? = null)
    fun setStatusBarBanner(banner: StatusBarBanner?)
    fun setStatusBarCardLogos(cfg: StatusBarCardLogos)

    fun loadModuleVars(pluginId: String): JsonObject?
    fun storeModuleVars(pluginId: String, vars: JsonObject)

//    fun setLauncherEntryEnabled(pluginId: String, label: String, icon: String?, enabled: Boolean)

    fun setLauncherEntryEnabled(category: String, screen: LaunchableScreen)

    fun removeLauncherEntry(screen: LaunchableScreen)

    fun setLaunchBarEntryEnabled(id: String, screen: LaunchableScreen)

    fun removeLaunchBarEntry(screen: LaunchableScreen)


    fun updateLaunchBarDotValue(id: String, screen: LaunchableScreen, dotValue: Int? = null, dotStyle: BadgeDotStyle? = null)

//    fun setLaunchBarEntryEnabled(
//        id: String,
//        label: String,
//        icon: String,
//        onClick: Action?,
//        enabled: Boolean,
//        dotValue: Int? = null,
//        dotStyle: BadgeDotStyle? = null,
//    )

  //  fun updateLaunchBarBadgeValue(id:String, value: Any?)

    /** Clear all plugin-driven entries from the launch bar. */
    fun clearLaunchBarEntries()

    fun doMpos2Request(mpos2Request: JsonObject, id: String="")

    fun updatePosDialog(
        line1: String,
        line2: String = "",
        okButton: Boolean = false,
        cancelButton: Boolean = false,
        noButton: Boolean = false,
        yesButton: Boolean = false,
        inputButton: Boolean = false
    )

    // New: globally enable or disable module-driven toasts on the idle screen.
    fun setToastsEnabled(enabled: Boolean)

    // New: toast callbacks for idle host
    fun addToast(toast: IdleToast)
    fun removeToast(id: String)
    fun removeToastsByOwner(ownerModuleId: String)
    fun getToastCountForOwner(ownerModuleId: String): Int

    fun updateAdvertisingItems(newItems: List<AdItem>, onClick: Action? = null)
    fun appendAdvertisingItems(extraItems: List<AdItem>)

    // Convenience helpers for a single image ad
    fun setAdvertisingImage(file: String, durationMs: Long? = null, onClick: Action? = null)
    fun setOrAppendAdvertisingImage(file: String, durationMs: Long? = null, onClick: Action? = null)

    /**
     * Update only the onClick handler for the current advertising content,
     * leaving the existing images/items unchanged.
     */
    fun setAdvertisingImageClick(onClick: Action? = null)

    // Card logos for idle screen
    fun updateCardLogos(newLogos: List<CardLogo>)

    // Secondary screen APIs: rendered as a widget-like area on the idle screen.
 //   fun addSecondaryScreen(node: RenderNode, removeOnExit: Boolean = true)
  //  fun removeSecondaryScreen()

    // Owner-aware secondary screen operations
    fun addSecondaryScreen(ownerModuleId: String, node: RenderNode, removeOnExit: Boolean = true, screenName: String? = null, width:Int)
    fun removeSecondaryScreen(ownerModuleId: String,  screenName: String? = null)
    fun removeSecondaryScreen( screenName: String? = null)


    /** Remove all secondary screens for this owner that were registered with removeOnExit=true. */
    //fun removeSecondaryScreensOnExit(ownerModuleId: String)

    /**
     * Update the stored secondary-screen RenderNode for this owner without
     * changing which entry is active. Useful when preparing the next view
     * while another module’s screen is on top.
     */
    fun updateSecondaryScreen(ownerModuleId: String, node: RenderNode, screenName: String? = null)

    // Allow modules to query the current autoColumns used by WidgetGrid.
    fun getWidgetGridAutoColumns(): Int





    //val uiRequestState: StateFlow<PluginUi?>
    //val uiRequestStateIdle: StateFlow<PluginUi?>

    fun setUiScreenRequest(uiRequest: PluginUiShowScreen)

    fun setUiScreenRequestIdle(uiRequest: PluginUiLaunchable)


}