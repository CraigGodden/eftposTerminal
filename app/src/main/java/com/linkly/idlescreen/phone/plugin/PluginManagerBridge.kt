package com.linkly.idlescreen.phone.plugin

import com.linkly.companion.api.CommonRequestProperties
import com.linkly.idlescreen.phone.app.Action
import com.linkly.idlescreen.phone.app.AdItem
import com.linkly.idlescreen.phone.app.AppLineBadge
import com.linkly.idlescreen.phone.app.BadgeDotStyle
import com.linkly.idlescreen.phone.app.IdleToast
import com.linkly.idlescreen.phone.app.RenderNode
import com.linkly.idlescreen.phone.app.StatusBarCardLogos
import com.linkly.idlescreen.phone.app.WidgetSection
import kotlinx.serialization.json.JsonObject

interface PluginManagerBridge {
    fun getWidgetGridAutoColumns(): Int

    fun registerUiScreenRequest(request: PluginUiShowScreen)
    fun registerUiScreenRequestIdle(request: PluginUiLaunchable)

    fun updateWidget(
        appId: String,
        render: RenderNode,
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

    fun updateStatusBarBadge(
        key: String,
        icon: String?,
        text: String?,
        onClick: Action?,
        badgeValue: Int?,
        badgeDotStyleOverride: BadgeDotStyle?,
    )

    fun removeStatusBarBadge(key: String)

    fun addSystemBarEntry(id: String, label: String?, icon: String?, hint: String?)
    fun removeSystemBarEntry(id: String)

    fun addGetCardButton(button: GetCardButton)
    fun removeGetCardButton(predicate: (GetCardButton) -> Boolean)

    fun addToast(toast: IdleToast)
    fun removeToast(toastId: String)
    fun removeAllToastsForModule(moduleId: String)
    fun getToastCountForModule(moduleId: String): Int

    fun setStatusBarCardLogos(cfg: StatusBarCardLogos)

    fun setLauncherEntry(category: String, screen: LaunchableScreen)
    fun removeLauncherEntry(screen: LaunchableScreen)
    fun setLaunchBarEntry(id: String, screen: LaunchableScreen)
    fun removeLaunchBarEntry(screen: LaunchableScreen)
    fun updateLaunchBarDotValue(id: String, screen: LaunchableScreen, dotValue: Int?, dotStyle: BadgeDotStyle?)

    fun addSecondaryScreen(ownerModuleId: String, node: RenderNode, removeOnExit: Boolean, screenName: String?, width: Int)
    fun removeSecondaryScreen(ownerModuleId: String, screenName: String? = null)
    fun removeSecondaryScreenByName(screenName: String?)
    fun updateSecondaryScreen(ownerModuleId: String, node: RenderNode, screenName: String?)

    fun addCardLogo(ownerModuleId: String, icon: String, hint: String?)
    fun getCardLogoList(): List<CardLogo>
    fun removeCardLogosForModule(ownerModuleId: String)

    fun updateSprites(ownerModuleId: String, spriteSetId: String, icon: String, count: Int)

    fun doMpos2Request(request: CommonRequestProperties, id: String)

    fun setAdvertisingImage(file: String, durationMs: Long?, onClick: Action?)
    fun appendAdvertisingItems(extraItems: List<AdItem>)
    fun clearAdvertising()

    fun setStatusBarBadgesEnabled(enabled: Boolean)
    fun getStatusBarBadges(): List<AppLineBadge>

    fun loadModuleVars(moduleId: String): JsonObject?
    fun storeModuleVars(moduleId: String, vars: JsonObject)

    fun scheduleIntervalTimer(ownerModuleId: String, id: String, intervalMs: Long): String
    fun scheduleOneShotTimer(ownerModuleId: String, id: String, atEpochMillis: Long): String
    fun cancelTimer(timerId: String)
    fun cancelTimersForModule(ownerModuleId: String)

    fun getModuleVarDefault(key: String): Any?

    fun startIdleCardRead(msr: Boolean, contactless: Boolean)
    fun stopCardReader()
}

object DefaultPluginManagerBridge : PluginManagerBridge {
    override fun getWidgetGridAutoColumns(): Int = PluginManager.getWidgetGridAutoColumns()

    override fun registerUiScreenRequest(request: PluginUiShowScreen) {
        PluginManager.setUiScreenRequest(request)
    }

    override fun registerUiScreenRequestIdle(request: PluginUiLaunchable) {
        PluginManager.setUiScreenRequestIdle(request)
    }

    override fun updateWidget(
        appId: String,
        render: RenderNode,
        onClick: Action?,
        spanColumns: Int,
        section: WidgetSection,
        pinToTop: Boolean,
        pinToBottom: Boolean,
        backgroundColor: String?,
        showBorder: Boolean?,
        autoDismissAfterMs: Long?,
    ) {
        PluginManager.updateWidget(
            appId,
            render,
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

    override fun removeWidget(appId: String) = PluginManager.removeWidget(appId)

    override fun updateStatusBarBadge(
        key: String,
        icon: String?,
        text: String?,
        onClick: Action?,
        badgeValue: Int?,
        badgeDotStyleOverride: BadgeDotStyle?,
    ) {
        PluginManager.updateStatusBarBadge(key, icon, text, onClick, badgeValue, badgeDotStyleOverride)
    }

    override fun removeStatusBarBadge(key: String) = PluginManager.removeStatusBarBadge(key)

    override fun addSystemBarEntry(id: String, label: String?, icon: String?, hint: String?) {
        PluginManager.addSystemBarEntry(id, label, icon, hint)
    }

    override fun removeSystemBarEntry(id: String) = PluginManager.removeSystemBarEntry(id)

    override fun addGetCardButton(button: GetCardButton) = PluginManager.addGetCardButton(button)

    override fun removeGetCardButton(predicate: (GetCardButton) -> Boolean) {
        PluginManager.removeGetCardButton(predicate)
    }

    override fun addToast(toast: IdleToast) = PluginManager.addToast(toast)

    override fun removeToast(toastId: String) = PluginManager.removeToast(toastId)

    override fun removeAllToastsForModule(moduleId: String) {
        PluginManager.removeAllToastsForModule(moduleId)
    }

    override fun getToastCountForModule(moduleId: String): Int =
        PluginManager.getToastCountForModule(moduleId)

    override fun setStatusBarCardLogos(cfg: StatusBarCardLogos) {
        PluginManager.setStatusBarCardLogos(cfg)
    }

    override fun setLauncherEntry(category: String, screen: LaunchableScreen) {
        PluginManager.setLauncherEntry(category, screen)
    }

    override fun removeLauncherEntry(screen: LaunchableScreen) {
        PluginManager.removeLauncherEntry(screen)
    }

    override fun setLaunchBarEntry(id: String, screen: LaunchableScreen) {
        PluginManager.setLaunchBarEntry(id, screen)
    }

    override fun removeLaunchBarEntry(screen: LaunchableScreen) {
        PluginManager.removeLaunchBarEntry(screen)
    }

    override fun updateLaunchBarDotValue(
        id: String,
        screen: LaunchableScreen,
        dotValue: Int?,
        dotStyle: BadgeDotStyle?
    ) {
        PluginManager.updateLaunchBarDotValue(id, screen, dotValue, dotStyle)
    }

    override fun addSecondaryScreen(
        ownerModuleId: String,
        node: RenderNode,
        removeOnExit: Boolean,
        screenName: String?,
        width: Int
    ) {
        PluginManager.addSecondaryScreen(ownerModuleId, node, removeOnExit, screenName, width)
    }

    override fun removeSecondaryScreen(ownerModuleId: String, screenName: String?) {
        PluginManager.removeSecondaryScreen(ownerModuleId, screenName)
    }

    override fun removeSecondaryScreenByName(screenName: String?) {
        if (screenName != null) {
            PluginManager.removeSecondaryScreen(screenName)
        }
    }

    override fun updateSecondaryScreen(ownerModuleId: String, node: RenderNode, screenName: String?) {
        PluginManager.updateSecondaryScreen(ownerModuleId, node, screenName)
    }

    override fun addCardLogo(ownerModuleId: String, icon: String, hint: String?) {
        PluginManager.addCardLogo(ownerModuleId, icon, hint)
    }

    override fun getCardLogoList(): List<CardLogo> = PluginManager.getCardLogoList()

    override fun removeCardLogosForModule(ownerModuleId: String) {
        PluginManager.removeCardLogosForModule(ownerModuleId)
    }

    override fun updateSprites(ownerModuleId: String, spriteSetId: String, icon: String, count: Int) {
        PluginManager.updateSprites(ownerModuleId, spriteSetId, icon, count)
    }

    override fun doMpos2Request(request: CommonRequestProperties, id: String) {
        PluginManager.doMpos2Request(request, id)
    }

    override fun setAdvertisingImage(file: String, durationMs: Long?, onClick: Action?) {
        PluginManager.setAdvertisingImage(file, durationMs, onClick)
    }

    override fun appendAdvertisingItems(extraItems: List<AdItem>) {
        PluginManager.appendAdvertisingItems(extraItems)
    }

    override fun clearAdvertising() {
        PluginManager.clearAdvertising()
    }

    override fun setStatusBarBadgesEnabled(enabled: Boolean) {
        PluginManager.setStatusBarBadgesEnabled(enabled)
    }

    override fun getStatusBarBadges(): List<AppLineBadge> = PluginManager.getStatusBarBadges()

    override fun loadModuleVars(moduleId: String): JsonObject? = PluginManager.loadModuleVars(moduleId)

    override fun storeModuleVars(moduleId: String, vars: JsonObject) {
        PluginManager.storeModuleVars(moduleId, vars)
    }

    override fun scheduleIntervalTimer(ownerModuleId: String, id: String, intervalMs: Long): String =
        PluginManager.scheduleIntervalTimer(ownerModuleId, id, intervalMs)

    override fun scheduleOneShotTimer(ownerModuleId: String, id: String, atEpochMillis: Long): String =
        PluginManager.scheduleOneShotTimer(ownerModuleId, id, atEpochMillis)

    override fun cancelTimer(timerId: String) {
        PluginManager.cancelTimer(timerId)
    }

    override fun cancelTimersForModule(ownerModuleId: String) {
        PluginManager.cancelTimersForModule(ownerModuleId)
    }

    override fun getModuleVarDefault(key: String): Any? = PluginManager.getModuleVarDefault(key)

    override fun startIdleCardRead(msr: Boolean, contactless: Boolean) {
        PluginManager.idleHostCallbacks?.startIdleCardRead(msr, contactless)
    }

    override fun stopCardReader() {
        PluginManager.idleHostCallbacks?.stopCardReader()
    }
}
