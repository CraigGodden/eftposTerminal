package com.linkly.idlescreen.phone.PayApp

import android.util.Log
import com.linkly.idlescreen.phone.plugin.ModuleEntryPoints
import com.linkly.idlescreen.phone.plugin.PluginManager
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/**
 * Utility to map a TransRec back into a minimal MPOS2-style payload.
 *
 * This is the logical inverse of [Mpos2ToTransRec]: given a TransRec that
 * represents a Purchase, we emit something like:
 *   { "txnType": "Purchase", "amountCents": 1234 }
 *
 * You can extend this as you add more MPOS2 fields.
 */
object TransRecToMpos2 {

    private val json = Json { prettyPrint = false }

    /**
     * Build an MPOS2 JSON object from the given [transRec].
     *
     * Currently we only emit txnType="Purchase" and amountCents from
     * [TransRec.tamounts.amount]. If the amount is <= 0, we log and
     * still emit 0 so the caller can decide how to handle it.
     */
    fun toJsonObject(transRec: TransRec): JsonObject {
        val amountCents = transRec.tamounts.amount
        if (amountCents <= 0L) {
            Log.w("TransRecToMpos2", "Building MPOS2 payload with non-positive amount: $amountCents")
        }

        return buildJsonObject {
            put("txnType", "Purchase")
            put("amountCents", amountCents)
        }
    }

    /**
     * Convenience: serialize the MPOS2 payload to a compact JSON string.
     */
    fun toJsonString(transRec: TransRec): String {
        val obj = toJsonObject(transRec)
        return json.encodeToString(JsonObject.serializer(), obj)
    }

    /**
     * Builds the MPOS2 response JSON object, allowing modules to modify it.
     */
//    @JvmStatic
//    fun buildMpos2ResponseJson(transRec: TransRec): JsonObject {
//        // Existing logic to build the base MPOS2 JSON from TransRec
//        val base = buildJsonObject {
//            // ...existing puts from transRec...
//        }
//
//        // Give all interested modules a chance to inspect/modify.
//        var current = base
//        PluginManager.runPlugins(ModuleEntryPoints.OnMpos2Response) { module ->
//            val (modified, changed) = module.onMpos2Response(current)
//            if (changed) {
//                current = modified
//            }
//        }
//
//        return current
//    }
}
