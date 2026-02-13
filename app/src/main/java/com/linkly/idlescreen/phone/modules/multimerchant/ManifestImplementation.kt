package com.linkly.idlescreen.phone.modules.multimerchant

import com.linkly.idlescreen.phone.plugin.ModuleControlType
import com.linkly.idlescreen.phone.plugin.ModuleEntryPoints
import com.linkly.idlescreen.phone.plugin.ModuleManifestInterface
import com.linkly.idlescreen.phone.plugin.ModuleVarSpec
import com.linkly.idlescreen.phone.plugin.ModuleVarType
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObjectBuilder
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.json.JSONObject

class MultiMerchantManifest : ModuleManifestInterface {
    // Unique ID for this module within the terminal.
    override val moduleId: String = "MultiMerchant"
    override val supportWidgets: Boolean = false
    override val supportBadges: Boolean = false
    override val supportToasts: Boolean = false
    override val mustHaveMerchantPassword: Boolean = false
    override val onlyLaunchIfStandalone: Boolean = false


    fun JsonObjectBuilder.string(
        id: String,
        block: JsonObjectBuilder.() -> Unit
    ) {
        put(id, buildJsonObject(block))
    }
    fun JsonObjectBuilder.english(value: String) {
        put("en", value)
    }
    fun JsonObjectBuilder.spanish(value: String) {
        put("es", value)
    }
    fun JsonObjectBuilder.french(value: String) {
        put("fr", value)
    }
    // No TMS-configurable vars yet for DCC; placeholder for future.
    override var moduleVars: List<ModuleVarSpec> = listOf(


//        ModuleVarSpec(
//            name = "moduleStrings",
//            type = ModuleVarType.JSON,
//
//            defaultValue = buildJsonObject {
//                put("_meta", buildJsonObject {
//                    put("version", 1)
//                })
//
//                string("purchase") {
//                    english("Purchase")
//                    spanish("Compra")
//                }
//                string("sales") {
//                    english("Sales")
//                    spanish("Ventas")
//                }
//                string("cancel") {
//                    english("Cancel")
//                    spanish("Cancelar")
//                }
//            },
//
////            //  "purchase": "Compra"
////            defaultValue = """{
////                "purchase": { "en": "Purchase", "es": "Compra" },
////                "sales": { "en": "Sales", "es": "Ventas" },
////                "cancel": { "en": "Cancel", "es": "Cancelar" }
////            }""",
//            description = "Strings for Multi-Merchant UI",
//            minInt = 0,
//            controlType = ModuleControlType.STRING_TABLE
//        )

    )

    // OnEvents that this Module registers for.
    override val registeredEntryPoints: Set<ModuleEntryPoints> = setOf(
        ModuleEntryPoints.OnPowerUp,
        ModuleEntryPoints.OnTxnStart
    )
}
