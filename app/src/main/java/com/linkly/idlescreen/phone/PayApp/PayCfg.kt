package com.linkly.idlescreen.phone.PayApp

import com.linkly.idlescreen.phone.app.IdleScreenLayout
import kotlinx.serialization.json.*

class PayCfg {
    var isPreAuthTopup: Boolean = false
    var isPreAuthExtension: Boolean= false
    var isPartialCompletion: Boolean = false
    var isPreAuthCancellation: Boolean = false
    var isPreAuthCompletion: Boolean = false
    val isPreauth: Boolean = false
    val isTelephone: Boolean = false
    val isMailOrder: Boolean = false
    val isCashout: Boolean = true
    val isRefund: Boolean = true
    val isPurchase: Boolean = true
    val saleLimitCents: String = "1000000"  // $10,000.00
    val maxRefundLimit: String = "1000000"
    val cashoutLimitCents: String = "1000000"

    companion object {
        // Holds the current idle-screen theme so PayApp or other components
        // can reference it as needed.
        var theme: IdleScreenLayout? = null
        var rawThemeJson: String? = null

        /**
         * Read a value from the raw theme JSON at the given dot-separated [path]
         * (for example: "style.modules.Bricked.displayType") and attempt to
         * convert it into the same type as [default]. If anything goes wrong
         * (no JSON, path not found, wrong type, parse error), [default] is
         * returned.
         */
        @Suppress("UNCHECKED_CAST")
        fun <T> getThemeVar(path: String, default: T): T {
            val raw = rawThemeJson ?: return default
            val json = try {
                Json { ignoreUnknownKeys = true }.decodeFromString(JsonObject.serializer(), raw)
            } catch (_: Exception) {
                return default
            }

            val parts = path.split('.').filter { it.isNotBlank() }
            if (parts.isEmpty()) return default

            var current: JsonElement = json
            for (part in parts) {
                val obj = current as? JsonObject ?: return default
                current = obj[part] ?: return default
            }

            val prim = current as? JsonPrimitive ?: return default

            return try {
                when (default) {
                    is String -> prim.contentOrNull as T? ?: default
                    is Int -> prim.intOrNull as T? ?: default
                    is Long -> prim.longOrNull as T? ?: default
                    is Boolean -> prim.booleanOrNull as T? ?: default
                    is Double -> prim.doubleOrNull as T? ?: default
                    is Float -> prim.doubleOrNull?.toFloat() as T? ?: default
                    else -> default
                }
            } catch (_: Exception) {
                default
            }
        }
    }
}