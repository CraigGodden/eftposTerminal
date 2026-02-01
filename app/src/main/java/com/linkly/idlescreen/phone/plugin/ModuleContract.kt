package com.linkly.idlescreen.phone.plugin

import com.linkly.idlescreen.phone.PayApp.TransRec
import com.linkly.idlescreen.phone.app.AdItem
import com.linkly.idlescreen.phone.app.AppLineBadge
import com.linkly.idlescreen.phone.app.BadgeDotStyle
import com.linkly.idlescreen.phone.app.IconText
import com.linkly.idlescreen.phone.app.Action as IdleAction
import com.linkly.idlescreen.phone.app.RenderNode
import com.linkly.idlescreen.phone.app.StatusBarBanner
import com.linkly.idlescreen.phone.app.StatusBarCardLogos
import com.linkly.idlescreen.phone.app.WidgetSection
import com.linkly.idlescreen.phone.plugin.PluginManager.idleHostCallbacks
import kotlinx.serialization.json.JsonObject

/**
 * Engine-visible contract: what a plugin can do.
 * No state backing fields here.
 */
interface ModuleContract {
    val manifest: ModuleManifestInterface

    var currentVars: JsonObject?

    // IdleScreen / TMS-controlled settings
    var moduleEnabled: Boolean
    var allowLaunch: Boolean
    var allowWidget: Boolean
    var allowBadge: Boolean

    var allowToasts: Boolean
    var requiresMerchantPassword: Boolean
    var onlyLaunchIfStandalone: Boolean
    var widgetNodeName: String
    var widgetFileName: String

    // UI intent flags (demo/phone)
    var wantsFullScreenUi: Boolean
    var wantsPopupUi: Boolean

    // ---- Auto events that fire when a module is enabled or disabled via TMS
    fun onModuleEnabled(){}
    fun onModuleDisabled(){}
    // Every module gets this event.
    fun onPowerUp(): ModuleResult = ModuleResult.Continue
    // Module that are configured get this event
    fun onNewConfiguration(config: JsonObject): ModuleResult = ModuleResult.Continue

    // called after every module has been initialised.
    fun onSystemReady(): ModuleResult = ModuleResult.Continue
    //---- THS Events
    fun onHealthMessage(): Map.Entry<String, JsonObject>? = null
    fun onHealthMessageResponse(response: JsonObject): ModuleResult = ModuleResult.Continue
    // ---- Lifecycle / engine hooks (defaults)
    fun onTxn(mpos2Request: Any): ModuleResult = ModuleResult.Continue
    fun onTxnStart(transRec: TransRec): ModuleResult = ModuleResult.Continue
    fun onGetCard(transRec: TransRec): ModuleResult = ModuleResult.Continue
    fun onCardRead(transRec: TransRec): ModuleResult = ModuleResult.Continue

    fun onFinancialCardRead(transRec: TransRec): ModuleResult = ModuleResult.Continue

    fun onAccountSelect(transRec: TransRec): ModuleResult = ModuleResult.Continue
    fun onAccountSelected(transRec: TransRec): ModuleResult = ModuleResult.Continue
    fun onPinEntry(transRec: TransRec): ModuleResult = ModuleResult.Continue
    fun onPinEntered(transRec: TransRec): ModuleResult = ModuleResult.Continue

    // Before we build or Send To Host
    fun OnProcessing(transRec: TransRec): ModuleResult = ModuleResult.Continue
    fun OnHostMessageSend(transRec: TransRec): ModuleResult = ModuleResult.Continue

    fun onPosResponse(transRec: TransRec): ModuleResult = ModuleResult.Continue

    fun onTxnComplete(transRec: TransRec): ModuleResult = ModuleResult.Continue

    fun onTxnRatingEnd(transRec: TransRec): ModuleResult = ModuleResult.Continue

    //---- Host Events
    fun onHostMessageSend(transRec: TransRec): ModuleResult = ModuleResult.Continue
    fun onHostMessageResponse(transRec: TransRec): ModuleResult = ModuleResult.Continue

    // --- Print Events
    fun onPrint(transRec: TransRec): ModuleResult = ModuleResult.Continue
    fun onPrinted(transRec: TransRec): ModuleResult = ModuleResult.Continue

    // ----- Client Comms Events
    fun onClientConnect(): ModuleResult = ModuleResult.Continue
    fun onClientDisconnect(): ModuleResult = ModuleResult.Continue


    fun onPosMessageRequest(posMessage: Any): ModuleResult = ModuleResult.Continue


    /**
     * Allow a module to inspect and optionally modify the outgoing MPOS2 JSON
     * response. The returned pair is (possiblyModifiedJson, wasModified).
     * If wasModified is false, the engine should ignore the JsonObject and
     * keep the original; if true, it should use the returned JsonObject.
     */
    fun onMpos2Response(mpos2: kotlinx.serialization.json.JsonObject): Pair<kotlinx.serialization.json.JsonObject, Boolean> {
        return mpos2 to false
    }

    fun onBasketData(basket: kotlinx.serialization.json.JsonObject){ }
    fun onGetTokenList(): JsonObject? = null

    fun onAmountChanged(transRec: TransRec){}

    fun onActionClicked(action: IdleAction?){}

    // --- Only the app that called doMPOS2Request gets this event
    fun onPayAppReturn(transRec: TransRec){}

    // ----- Timer / scheduler events -----
    /**
     * Called when a scheduled timer for this module fires (interval or one-shot).
     * The module can use [id] to distinguish different timers.
     */
    fun onTimedEvent(id: String): ModuleResult = ModuleResult.Continue

    // --- Card logo helpers ---
    /** Add a card logo to the idle screen for this module. */
    fun addCardLogo(icon: String, hint: String? = null) {
        PluginManager.addCardLogo(manifest.moduleId, icon, hint)
    }
    fun getCardLogoList(): List<CardLogo> = PluginManager.getCardLogoList()

    /** Remove all card logos previously added by this module. */
    fun clearMyCardLogos() {
        PluginManager.removeCardLogosForModule(manifest.moduleId)
    }

    // --- Sprite helpers ---
    /**
     * Request idle sprites to be updated with the given icon and count.
     * When [count] > 0, this upserts a sprite set identified by [spriteSetId] for
     * this module; when [count] <= 0, that set is removed.
     */
    fun updateSprites(spriteSetId: String, icon: String, count: Int) {
        PluginManager.updateSprites(manifest.moduleId, spriteSetId, icon, count)
    }

    // PayApp Interface
    fun doMPOS2Request(mpos2Request: JsonObject){
        PluginManager.doMpos2Request(mpos2Request, manifest.moduleId);
    }

    // Optional UI surfaces (unchanged)
    val pluginUi: PluginUi?
        get() = null

    val pluginUiLaunchable: PluginUiLaunchable?
        get() = null

    // ---- Convenience helpers that do NOT require stored state (just PluginManager)
    fun updateWidget(
        widgetAppId: String,
        newRender: RenderNode,
        onClick: IdleAction? = null,
        spanColumns: Int = 1,
        section: WidgetSection = WidgetSection.BOTTOM,
        pinToTop: Boolean = false,
        pinToBottom: Boolean = false,
        backgroundColor: String? = null,
        showBorder: Boolean? = null,
        autoDismissAfterMs: Long? = null,
    ) {
        // Forward section, span, pin hints, background override, and border override so IdleRenderer can position and style widgets.
        PluginManager.updateWidget(
            widgetAppId,
            newRender,
            onClick,
            spanColumns,
            section,
            pinToTop,
            pinToBottom,
            backgroundColor,
            showBorder,
            autoDismissAfterMs
        )
    }

    fun removeWidget(widgetAppId: String) {
        PluginManager.removeWidget(widgetAppId)
    }

    fun updateStatusBarBadge(
        key: String,
        icon: String?,
        text: String?,
        onClick: IdleAction? = null,
        badgeValue: Int? = null,
        badgeDotStyleOverride: BadgeDotStyle? = null,
    ) {
        PluginManager.updateStatusBarBadge(key, icon, text, onClick, badgeValue, badgeDotStyleOverride)
    }

    fun removeStatusBarBadge(key: String) {
        PluginManager.removeStatusBarBadge(key)
    }

    // --- System bar helpers ---
    /**
     * Add or update a system-line icon identified by appId, shown on the
     * status bar's top row (systemLine.systemIcons).
     */
    fun addToSystemBar(id: String, label: String?=null, icon: String? = null, hint: String? = null) {
        PluginManager.addSystemBarEntry(id, label, icon, hint)
    }

    /**
     * Remove a previously added system-line icon by appId.
     */
    fun removeFromSystemBar(id: String) {
        PluginManager.removeSystemBarEntry(id)
    }

    // --- New: helper for adding buttons to the GetCard screen ---
    /**
     * Register an extra button on the Get Card screen.
     * @param label Text label shown on the button
     * @param icon Optional icon path, relative to idle asset base
     * @param cardType Value to assign to transRec.cardType when pressed
     */
    fun addGetCardButton(label: String, icon: String? = null, cardType: String) {
        PluginManager.addGetCardButton(GetCardButton(label = label, icon = icon, cardType = cardType))
    }

    /**
     * Remove previously added Get Card buttons that match the given label and/or cardType.
     * If either parameter is null, it is ignored in the match.
     */
    fun removeGetCardButton(label: String? = null, cardType: String? = null) {
        PluginManager.removeGetCardButton { btn ->
            (label == null || btn.label == label) &&
            (cardType == null || btn.cardType == cardType)
        }
    }

    // --- Toast helpers ---
    /**
     * Request a toast on the idle screen. If timeoutMs is 0, the toast will
     * persist until the user taps it.
     */
    fun addToast(icon: String? = null, text: String, onClick: IdleAction? = null, timeoutMs: Long = 3000L): String {
        val toast = IdleToast(
            ownerModuleId = manifest.moduleId,
            icon = icon,
            text = text,
            onClick = onClick,
            timeoutMs = timeoutMs
        )
        PluginManager.addToast(toast)
        return toast.id
    }

    /** Remove a toast previously added via addToast by id. */
    fun removeToast(toastId: String) {
        PluginManager.removeToast(toastId)
    }

    /** Remove all toasts that were created by this module. */
    fun removeAllMyToasts() {
        PluginManager.removeAllToastsForModule(manifest.moduleId)
    }

    /** Get the current number of active toasts created by this module. */
    fun getMyToastCount(): Int {
        return PluginManager.getToastCountForModule(manifest.moduleId)
    }

    // --- Status bar time/date/banner helpers ---
    fun updateStatusBarTime(show: Boolean? = null, format: String? = null, icon: String? = null) {
        PluginManager.updateStatusBarTime(show, format, icon)
    }

    fun updateStatusBarDate(show: Boolean? = null, format: String? = null, icon: String? = null) {
        PluginManager.updateStatusBarDate(show, format, icon)
    }

    fun setStatusBarBanner(
        file: String,
        heightDp: Int = 40,
        contentScale: String = "FIT",
        clickable: Boolean = false,
        action: IdleAction? = null
    ) {
        PluginManager.setStatusBarBanner(
            StatusBarBanner(
                file = file,
            //    heightDp = heightDp,
                contentScale = contentScale,
                clickable = clickable,
                action = action
            )
        )
    }

    fun clearStatusBarBanner() {
        PluginManager.setStatusBarBanner(null)
    }

    /** Replace the status bar's internal cardLogos array with the given list.
     *  Scrolling is enabled by default; layout details (position, gaps, theme speed)
     *  are controlled by the theme and StatusBarCardLogos defaults.
     */
    fun setCardLogos(items: List<IconText>) {
        PluginManager.setStatusBarCardLogos(
            StatusBarCardLogos(items = items)
        )
    }

    // --- Launch Bar helpers ---
    /** Request a launch bar entry (bottom row) for this module. */
    fun setLaunchBarEntryEnabled(
        id: String = manifest.moduleId,
        label: String = manifest.launchName,
        icon: String = manifest.launchIcon,
        onClick: IdleAction? = null,
        enabled: Boolean,
        dotValue: Int? = null,
        dotStyle: BadgeDotStyle? = null,
    ) {
        PluginManager.setLaunchBarEntryEnabled(id, label, icon, onClick, enabled, dotValue, dotStyle)
    }
    fun updateLaunchBarDotValue( dotValue: Int? = null,dotStyle: BadgeDotStyle? = null, ){
        setLaunchBarEntryEnabled(enabled = true, dotValue = dotValue, dotStyle = dotStyle)
    }

    // --- Advertising helpers ---
    /** Replace the current advertising items with a single image ad. */
    fun setAdvertisingImage(file: String, durationMs: Long? = null, onClick: IdleAction? = null) {
        PluginManager.setAdvertisingImage(file, durationMs, onClick)
    }

    /** Append multiple advertising items to the current list. */
    fun appendAdvertisingItems(extraItems: List<AdItem>) {
        PluginManager.appendAdvertisingItems(extraItems)
    }

    /** Clear all advertising content (no items, no click action). */
    fun clearAdvertising() {
        PluginManager.clearAdvertising()
    }

    /** Globally enable or disable status-bar badge rendering. */
    fun setStatusBarBadgesEnabled(enabled: Boolean) {
        PluginManager.setStatusBarBadgesEnabled(enabled)
    }

    /** Get the current list of status-bar badges. */
    fun getStatusBarBadges(): List<AppLineBadge> {
        return PluginManager.getStatusBarBadges()
    }


    fun addSecondaryScreen(node: RenderNode, screenName:String? = null,
                           removeOnExit: Boolean, width: Int = -1) {
        PluginManager.addSecondaryScreen(
            ownerModuleId= manifest.moduleId,
            node = node,
            removeOnExit = removeOnExit,
            screenName = screenName,
            width = width


        )
    }
    fun removeSecondaryScreen(screenName:String? = null) {
        idleHostCallbacks?.removeSecondaryScreen(ownerModuleId = manifest.moduleId,screenName = screenName)
    }

    fun removeSecondaryScreen() {
        idleHostCallbacks?.removeSecondaryScreen(ownerModuleId = manifest.moduleId)
    }

}

/** Simple description of a plugin-added button on the GetCard screen. */
data class GetCardButton(
    val label: String,
    val icon: String? = null,
    val cardType: String
)
