package com.linkly.idlescreen.phone.PayApp

import android.util.Log
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull

/**
 * Utility class to translate an MPOS2 JSON request into a TransRec.
 *
 * At the moment it understands a simple shape like:
 *   { "txnType": "Purchase", "amountCents": 1234 }
 * and maps that onto a TransRec instance. You can extend this class
 * as new MPOS2 fields are needed.
 */
object Mpos2ToTransRec {

    private val json = Json { ignoreUnknownKeys = true }

    /**
     * Parse an MPOS2 request that is either a [String] containing JSON
     * or an existing [JsonObject] and populate the supplied [transRec].
     *
     * Returns true if a supported transaction was parsed and applied,
     * false if the request was not understood.
     */
    fun applyToTransRec(mpos2Request: Any, transRec: TransRec): Boolean {
        val obj: JsonObject = when (mpos2Request) {
            is JsonObject -> mpos2Request
            is String -> try {
                json.decodeFromString(JsonObject.serializer(), mpos2Request)
            } catch (e: Exception) {
                Log.w("Mpos2ToTransRec", "Failed to decode MPOS2 string", e)
                return false
            }
            else -> return false
        }

        val txnType = obj["txnType"]?.jsonPrimitive?.content
        if (txnType == null) {
            Log.w("Mpos2ToTransRec", "Missing txnType in MPOS2 request: $obj")
            return false
        }
        transRec.reset()
        transRec.txnType = txnType

        return when (txnType.uppercase()) {
            "PURCHASE", "REFUND" -> {
                val amountCents = obj["amountCents"]?.jsonPrimitive?.longOrNull ?: 0L
                // Seed the core amount for both purchase and refund; the
                // semantics differ based on txnType stored above.
                transRec.tamounts.amount = amountCents
                true
            }
            else -> {
                Log.w("Mpos2ToTransRec", "Unsupported txnType=$txnType in MPOS2 request: $obj")
                false
            }
        }
    }
}
