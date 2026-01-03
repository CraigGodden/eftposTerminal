package com.linkly.idlescreen.phone.PayApp

import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject

class HostExtensionData(
    private var backing: JsonObject = buildJsonObject { }
) {
    fun asJson(): JsonObject = backing

    fun put(key: String, value: String) = apply {
        backing = buildJsonObject {
            backing.forEach { (k, v) -> put(k, v) }
            put(key, JsonPrimitive(value))
        }
    }

    fun put(key: String, value: Number) = apply {
        backing = buildJsonObject {
            backing.forEach { (k, v) -> put(k, v) }
            put(key, JsonPrimitive(value.toString()))
        }
    }

    fun put(key: String, value: Boolean) = apply {
        backing = buildJsonObject {
            backing.forEach { (k, v) -> put(k, v) }
            put(key, JsonPrimitive(value))
        }
    }

    fun put(key: String, value: JsonElement) = apply {
        backing = buildJsonObject {
            backing.forEach { (k, v) -> put(k, v) }
            put(key, value)
        }
    }
}


public class TransRec {

    var currentState: PayState = PayState.START

    // Optional hint from plugins: if non-null after an event, PayAppScreen may
    // choose to transition to this state instead of the default next state.
    var requestedNextState: PayState? = null
    var currentEngine = "default"
    var cardType: String? = null
    var standardCard: Boolean = true
    var cardEntryMode: String = "Contactless" // Contactless, Contact, Magstripe, QR

    var approved: Boolean = false
        private set
    var cancelled: Boolean = false
        private set
    var declined: Boolean = false
        private set

    // Core amount holder for the transaction.
    // TAmounts.amount is the single source of truth for the base sale amount.
    val tamounts: TAmounts = TAmounts()

 //   var currentEngine: String = ""
    val posOriginator = ""

    var txnType: String = "";

    var receiptPatch: ReceiptPatch = ReceiptPatch()

    // Arbitrary payload to be sent to the host with this transaction.
    // Modules or core code can stuff additional metadata here via helper methods.
    val hostExtensionData: HostExtensionData = HostExtensionData()

    // Basic sale fields (can be extended later as needed)

    var cardPanMasked: String? = null
    var accountType: String? = null
    var authCode: String? = null

    fun markApproved(authCode: String? = null) {
        approved = true
        cancelled = false
        declined = false
        this.authCode = authCode
    }

    fun markCancelled() {
        approved = false
        cancelled = true
        declined = false
    }

    fun markDeclined() {
        approved = false
        cancelled = false
        declined = true
    }

    fun reset(){
        approved = false
        cancelled = false
        declined = false
        requestedNextState = null
        currentState = PayState.START
        tamounts.amount = 0;
    }

}