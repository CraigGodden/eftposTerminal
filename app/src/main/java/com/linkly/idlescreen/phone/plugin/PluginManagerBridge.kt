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
//    fun addGetCardButton(button: GetCardButton)
//    fun removeGetCardButton(predicate: (GetCardButton) -> Boolean)

   // fun removeAllToastsForModule(moduleId: String)
//    fun getToastCountForModule(moduleId: String): Int
//    fun setStatusBarCardLogos(cfg: StatusBarCardLogos)

//    fun addCardLogo(ownerModuleId: String, icon: String, hint: String?)
//    fun getCardLogoList(): List<CardLogo>
//    fun removeCardLogosForModule(ownerModuleId: String)

//    fun updateSprites(ownerModuleId: String, spriteSetId: String, icon: String, count: Int)


//    fun scheduleIntervalTimer(ownerModuleId: String, id: String, intervalMs: Long): String
//    fun scheduleOneShotTimer(ownerModuleId: String, id: String, atEpochMillis: Long): String
//    fun cancelTimer(timerId: String)
//    fun cancelTimersForModule(ownerModuleId: String)

//    fun getModuleVarDefault(key: String): Any?

}

object DefaultPluginManagerBridge : PluginManagerBridge {

//    override fun addGetCardButton(button: GetCardButton) = BaseModule.addGetCardButton(button)
//    override fun removeGetCardButton(predicate: (GetCardButton) -> Boolean) = BaseModule.removeGetCardButton(predicate)

    //override fun removeAllToastsForModule(moduleId: String)= PluginManager.removeAllToastsForModule(moduleId)
//    override fun getToastCountForModule(moduleId: String): Int = PluginManager.getToastCountForModule(moduleId)
//    override fun setStatusBarCardLogos(cfg: StatusBarCardLogos) =  PluginManager.setStatusBarCardLogos(cfg)

//    override fun addCardLogo(ownerModuleId: String, icon: String, hint: String?) = PluginManager.addCardLogo(ownerModuleId, icon, hint)
//    override fun getCardLogoList(): List<CardLogo> = PluginManager.getCardLogoList()
//    override fun removeCardLogosForModule(ownerModuleId: String) = PluginManager.removeCardLogosForModule(ownerModuleId)

//    override fun updateSprites(ownerModuleId: String, spriteSetId: String, icon: String, count: Int) =
//        PluginManager.updateSprites(ownerModuleId, spriteSetId, icon, count)



//    override fun scheduleIntervalTimer(ownerModuleId: String, id: String, intervalMs: Long): String =
//        PluginManager.scheduleIntervalTimer(ownerModuleId, id, intervalMs)
//
//    override fun scheduleOneShotTimer(ownerModuleId: String, id: String, atEpochMillis: Long): String =
//        PluginManager.scheduleOneShotTimer(ownerModuleId, id, atEpochMillis)
//
//    override fun cancelTimer(timerId: String) {
//        PluginManager.cancelTimer(timerId)
//    }
//
//    override fun cancelTimersForModule(ownerModuleId: String) {
//        PluginManager.cancelTimersForModule(ownerModuleId)
//    }

//    override fun getModuleVarDefault(key: String): Any? = PluginManager.getModuleVarDefault(key)

}
