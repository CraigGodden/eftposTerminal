package com.linkly.idlescreen.phone.modules.multimerchant

import com.linkly.idlescreen.phone.plugin.Dictionary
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
import org.intellij.lang.annotations.Language
import org.json.JSONObject




class MultiMerchantManifest : ModuleManifestInterface {
    // Unique ID for this module within the terminal.
    override val moduleId: String = "MultiMerchant"
    override val supportWidgets: Boolean = false
    override val supportBadges: Boolean = false
    override val supportToasts: Boolean = false
    override val mustHaveMerchantPassword: Boolean = false
    override val onlyLaunchIfStandalone: Boolean = false


//    var resolvedLanguage: Languages? = null
//    //------ Helper in BaseModule that is called from Someone to get this modules strings


    override val languageStrings: List<Dictionary.LanguageStrings> = listOf(
        moduleString(id = "Purchase", en = "Purchase", es = "Compra",   fr = "Achat" ),
        sharedString(id = "Cancel",   en = "Cancel",   es = "Cancelar", fr = "Annuler" )
    )


    override var moduleVars: List<ModuleVarSpec> = listOf(


    )

    // OnEvents that this Module registers for.
    override val registeredEntryPoints: Set<ModuleEntryPoints> = setOf(
        ModuleEntryPoints.OnPowerUp,
        ModuleEntryPoints.OnTxnStart
    )
}
