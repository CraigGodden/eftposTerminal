package com.linkly.idlescreen.phone.plugin

import com.linkly.companion.api.CommonRequestProperties
import com.linkly.companion.api.CommonResponseProperties
import com.linkly.companion.api.GetTokenListRequest
import com.linkly.companion.api.TransactionRequest
import com.linkly.companion.api.TransactionResponse
import com.linkly.companion.api.common.Basket
import com.linkly.idlescreen.phone.PayApp.TransRec
import com.linkly.idlescreen.phone.app.AdItem
import com.linkly.idlescreen.phone.app.AppLineBadge
import com.linkly.idlescreen.phone.app.BadgeDotStyle
import com.linkly.idlescreen.phone.app.IconText
import com.linkly.idlescreen.phone.app.Action as IdleAction
import com.linkly.idlescreen.phone.app.RenderNode
import com.linkly.idlescreen.phone.app.WidgetSection
import kotlinx.serialization.json.JsonObject
import kotlin.Float


/** Simple description of a plugin-added button on the GetCard screen. */
data class GetCardButton(
    val label: String,
    val icon: String? = null,
    val cardType: String
)
/**
 * Engine-visible contract: what a plugin can do.
 * No state backing fields here.
 */
interface ModuleContract {
    val manifest: ModuleManifestInterface

    var currentVars: JsonObject?
    var moduleEnabled: Boolean

    var allowWidget: Boolean
    var allowBadge: Boolean
    var allowToasts: Boolean
    var requiresMerchantPassword: Boolean
    var onlyLaunchIfStandalone: Boolean
    var widgetNodeName: String
    var widgetFileName: String
    var launchableScreens: List<LaunchableScreen>

    // ---- Auto events that fire when a module is enabled or disabled via TMS
    fun onModuleEnabled(){}
    fun onModuleDisabled(){}
    // Every module gets this event.
    fun onPowerUp(){}
    // called after every module has been initialised.
    fun onSystemReady(){}

    //---- THS Events
    fun onHealthMessage(): Map.Entry<String, JsonObject>? = null
    fun onHealthMessageResponse(response: JsonObject){}
    // ---- Lifecycle / engine hooks (defaults)
    fun onTxn(transRec: TransRec): ModuleResult = ModuleResult.Continue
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
    fun onClientConnect(id:String){}
    fun onClientDisconnect(id:String){}


    fun onTxnTipping(transRec: TransRec): ModuleResult = ModuleResult.Continue
    fun onModuleData(jsonObject: JsonObject){}
    fun onMerchantSelect(transRec: TransRec): ModuleResult = ModuleResult.Continue
    fun onApplicationSelect(transRec: TransRec): ModuleResult = ModuleResult.Continue
    fun onApplicationSelected(transRec: TransRec): ModuleResult = ModuleResult.Continue
    fun onCancelled(transRec: TransRec): ModuleResult = ModuleResult.Continue



   // fun onPosMessageRequest(posMessage: Any): ModuleResult = ModuleResult.Continue


    // TODO
    fun onMPOS2Request(posMessageRequest: CommonRequestProperties) {}
    fun onMPOS2Response(posMessageResponse: CommonResponseProperties) {}
    fun onMPOS2TransactionResponse(transactionResponse: TransactionResponse) {}
    fun onMPOS2GetTokenListRequest(getTokenListRequest: GetTokenListRequest): ModuleResult = ModuleResult.Continue
    fun onMPOS2TransactionRequest(transactionRequest: TransactionRequest): ModuleResult = ModuleResult.Continue


//    fun onMPOS2ResponseRaw(posMessageRequest: JsonObject): Pair<JsonObject, Boolean> {
//        return posMessageRequest to false
//    }
//    fun onMPOS2RequetRaw(posMessageRequest: JsonObject): Pair<JsonObject, Boolean> {
//        return posMessageRequest to false
//    }



    fun onBasketData(basket: Basket) { }
    //fun onBasketData(basket: kotlinx.serialization.json.JsonObject){ }


    fun onMPOS2GetTokenListRequest(): JsonObject? = null


//    fun onAmountChanged(transRec: TransRec){}

    fun onLaunchScreen(action: IdleAction){ }

    fun onActionClicked(action: IdleAction?){}

    // --- Only the app that called doMPOS2Request gets this event
    fun onPayAppReturn(transRec: TransRec){}

    // ----- Timer / scheduler events -----
    /**
     * Called when a scheduled timer for this module fires (interval or one-shot).
     * The module can use [id] to distinguish different timers.
     */
    fun onTimedEvent(id: String){}

    // --- Card logo helpers ---
    /** Add a card logo to the idle screen for this module. */
    fun addCardLogo(icon: String, hint: String? = null) {}
    fun getCardLogoList(): List<CardLogo> {  return emptyList()
    }

    /** Remove all card logos previously added by this module. */
    fun clearMyCardLogos(){}

    fun updateSprites(spriteSetId: String, icon: String, count: Int) {}

    // PayApp Interface
    fun doMPOS2Request(request: CommonRequestProperties){}

    // ---- Convenience helpers that do NOT require stored state (just PluginManager)
    fun updateWidget(
        widgetAppId: String,
        newRender: RenderNode,
        onClick: IdleAction? = null,
        spanColumns: Int = 1,
        section: WidgetSection? = null,
        pinToTop: Boolean = false,
        pinToBottom: Boolean = false,
        backgroundColor: String? = null,
        showBorder: Boolean? = null,
        autoDismissAfterMs: Long? = null,
    ) {}

    fun removeWidget(widgetAppId: String) {}

    fun updateStatusBarBadge(
        key: String,
        icon: String?,
        text: String?,
        onClick: IdleAction? = null,
        badgeValue: Int? = null,
        badgeDotStyleOverride: BadgeDotStyle? = null,
        iconGreyedOut: Boolean? = null,
        iconRotation: Float? = null,
        iconAlpha: Float? = null,
        iconOverlay: String? = null
    ) {}

    fun removeStatusBarBadge(key: String) {}

    // --- System bar helpers ---
    /**
     * Add or update a system-line icon identified by appId, shown on the
     * status bar's top row (systemLine.systemIcons).
     */
    fun addToSystemBar(id: String, label: String?=null, icon: String? = null, hint: String? = null) {}

    /**
     * Remove a previously added system-line icon by appId.
     */
    fun removeFromSystemBar(id: String) {}
    fun addGetCardButton(label: String, icon: String? = null, cardType: String) {}
    fun removeGetCardButton(label: String? = null, cardType: String? = null) {}

    // --- Toast helpers ---
    fun addToast(icon: String? = null, text: String, onClick: IdleAction? = null, timeoutMs: Long = 3000L): String {
        return ""
    }
    fun removeToast(toastId: String) {}
    fun removeAllMyToasts() {}
    fun getMyToastCount(): Int {return 0}
    fun setCardLogos(items: List<IconText>) {}
    fun updateLaunchBarDotValue( screen: LaunchableScreen,  dotValue: Int? = null,dotStyle: BadgeDotStyle? = null, ){}

    // --- Advertising helpers ---
    fun setAdvertisingImage(file: String, durationMs: Long? = null, onClick: IdleAction? = null) {}
    fun appendAdvertisingItems(extraItems: List<AdItem>) {}
    fun clearAdvertising() {}
    fun setStatusBarBadgesEnabled(enabled: Boolean) {}
    fun getStatusBarBadges(): List<AppLineBadge> {return emptyList()}

    fun addSecondaryScreen(node: RenderNode, screenName:String? = null,width: Int = -1) {}
    fun removeSecondaryScreen(screenName:String? = null) {}
    fun removeSecondaryScreen() {}

    fun onIdleCardRead(track2: String){}

}

