package com.linkly.idlescreen.phone.plugin

import com.linkly.companion.api.CommonRequestProperties
import com.linkly.idlescreen.phone.PayApp.TransRec
import com.linkly.idlescreen.phone.app.Action
import com.linkly.idlescreen.phone.app.AdItem
import com.linkly.idlescreen.phone.app.AppLineBadge
import com.linkly.idlescreen.phone.app.RenderNode
import com.linkly.idlescreen.phone.app.StatusBarCardLogos
import com.linkly.idlescreen.phone.app.WidgetSection
import com.linkly.idlescreen.phone.app.BadgeDotStyle
import com.linkly.idlescreen.phone.app.IdleToast
import kotlinx.serialization.json.JsonObject

interface ModuleCallbacks {

    fun openAppLauncher()
    fun callModule(action : Action)
    fun launchApp(action : Action)
    fun reRenderIdleScreen()


    /** Globally enable or disable all module-driven widgets on the idle screen. */
    fun setWidgetsEnabled(enabled: Boolean)

    fun updateWidget(
        appId: String,
        newRender: RenderNode,
        onClick: Action?,
        spanColumns: Int = 1,
        section: WidgetSection? = null,
        pinToTop: Boolean = false,
        pinToBottom: Boolean = false,
        backgroundColor: String? = null,
        showBorder: Boolean? = null,
        autoDismissAfterMs: Long? = null,
    )
    fun removeWidget(appId: String)
    fun removeAllWidgets()
    fun updateStatusBarBadge(
        key: String,
        icon: String?,
        text: String?,
        onClick: Action? = null,
        badgeValue: Int? = null,
        badgeDotStyleOverride: BadgeDotStyle? = null,
        iconGreyedOut: Boolean? = null,
        iconRotation: Float? = null,
        iconAlpha: Float? = null,
        iconOverlay: String? = null
    )
    fun removeStatusBarBadge(key: String)

    /** Enable or disable rendering of status-bar badges globally. */
    fun setStatusBarBadgesEnabled(enabled: Boolean)

    /** Return the current list of status-bar badges as seen by the host. */
    fun getStatusBarBadges(): List<AppLineBadge>
    fun clearStatusBarBadges()

    fun addSystemIcon(name: String, icon: String, text: String?)
    fun removeSystemIcon(name: String)

//    fun setStatusBarBanner(banner: StatusBarBanner?)
    fun setStatusBarCardLogos(cfg: StatusBarCardLogos)

    fun loadModuleVars(pluginId: String): JsonObject?
    fun storeModuleVars(pluginId: String, vars: JsonObject)

    fun setLauncherEntry(category: String, screen: LaunchableScreen)
    fun removeLauncherEntry(screen: LaunchableScreen)

    fun setLaunchBarEntry(id: String, screen: LaunchableScreen)
    fun removeLaunchBarEntry(screen: LaunchableScreen)
    fun clearLaunchBarEntries()


    fun updateLaunchBarDotValue(id: String, screen: LaunchableScreen, dotValue: Int? = null, dotStyle: BadgeDotStyle? = null)

    fun doMpos2Request(mpos2Request: CommonRequestProperties, id: String="")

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

    // Owner-aware secondary screen operations
    fun addSecondaryScreen(ownerModuleId: String, node: RenderNode, removeOnExit: Boolean = true, screenName: String? = null, width:Int)
    fun updateSecondaryScreen(ownerModuleId: String, node: RenderNode, screenName: String? = null)
    fun removeSecondaryScreen(ownerModuleId: String,  screenName: String? = null)
    fun removeSecondaryScreen( screenName: String? = null)


    // Allow modules to query the current autoColumns used by WidgetGrid.
    fun getWidgetGridAutoColumns(): Int


    fun setUiScreenRequest(uiRequest: PluginUiShowScreen)
    fun setUiScreenRequestIdle(uiRequest: PluginUiLaunchable)

    fun stopCardReader()
    fun startIdleCardRead(msr:Boolean, contactless: Boolean)
    fun doTxRx(msgType: String, transRec: TransRec, timeoutSeconds: Long, onInterimUiUpdate: (String) -> Unit): Boolean
    fun doRestTxRx(
        method: String,
        url: String,
        headers: kotlin.collections.Map<String, String>,
        body: String?,
        timeoutSeconds: Long
    ): Pair<Int, String?>
}