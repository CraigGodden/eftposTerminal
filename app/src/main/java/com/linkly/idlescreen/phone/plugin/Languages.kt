package com.linkly.idlescreen.phone.plugin


object Languages
{
    private var globalMap: Map<String, String> = emptyMap()
    enum class LanguagesSupported{
        ENGLISH,
        AUSTRALIAN,
        NEW_ZEALAND,
        SPANISH,
        FRENCH
    }
    data class LanguageStruct(
        var name: String = "",  // TMS reference
        var displayName: String = "",
        var isoCode: String = "",  // ISO Code
        var flag: String = ""   // Flag Emoji or icon path
    )

    private val allSupportedLanguageMap = mapOf<String,LanguageStruct >(
        "Australian" to LanguageStruct(name = "Australian", isoCode = "en", flag = "🇦🇺"),
        "NewZealand" to LanguageStruct(name = "NewZealand", isoCode = "en", flag = "🇳🇿🇺"),
        "English"    to LanguageStruct(name = "English",    isoCode = "en", flag = "🏴󠁧󠁢󠁥󠁮󠁧󠁿"),
        "America"    to LanguageStruct(name = "America",    isoCode = "en", flag = "🇺🇸"),

        "Spanish" to LanguageStruct(name = "Spanish", isoCode = "es", flag = "🇪🇸"),
    )

    //-------- Default Language for this terminal
    private var defaultLanguageName = "Australian"
    private var defaultLanguage: LanguageStruct = allSupportedLanguageMap[defaultLanguageName] ?: LanguageStruct()
    fun setDefaultLanguageByName(lang: String) {
        defaultLanguageName = lang
        defaultLanguage = allSupportedLanguageMap[defaultLanguageName] ?: defaultLanguage
    }
    fun getDefaultLanguage(): LanguageStruct { return defaultLanguage }

    //-------- Terminals Available Languages
    private val ourSupportedLanguages = mutableMapOf<String, LanguageStruct>()
    fun addToOurLanguages(langName :String) {
        allSupportedLanguageMap[langName]?.let {
            ourSupportedLanguages[it.name] = it
        }
    }
    fun clearSupportedLanguages() { ourSupportedLanguages.clear()    }
    fun getAvailableLanguages(): List<LanguageStruct> {  return ourSupportedLanguages.values.toList()}

    //-------- Current Language being used by the terminal
    private var currentLanguage: LanguageStruct = allSupportedLanguageMap["English"] ?: LanguageStruct()
    fun getLanguage(): LanguageStruct {  return currentLanguage }
    fun getLanguageName(): String { return currentLanguage.name }
    fun getLanguageIsoCode(): String { return currentLanguage.isoCode }
    fun setLanguage(lang: LanguageStruct) {
        currentLanguage = ourSupportedLanguages[lang.name] ?: currentLanguage
    }
    fun setLanguageByIsoCode(langIsoCode: String) {
        val langName = ourSupportedLanguages.filter { it.value.isoCode == langIsoCode }.keys.firstOrNull()
        currentLanguage = ourSupportedLanguages[langName] ?: currentLanguage
    }
    fun setLanguageByName(lang: String) {
        currentLanguage = ourSupportedLanguages[lang] ?: currentLanguage
    }

    // Change properties of a Language we currently support
    fun changeLanguageFlag(lang: LanguageStruct, flag:String) {
        ourSupportedLanguages[lang.name]?.flag = flag
    }





    data class LanguageStrings(
        val id: String,              // may be "@cancel" or "cancel"
        val en: String,
        val es: String? = null,
        val fr: String? = null
    )

    fun setGlobalMap(map: Map<String, String>) {
        globalMap = map
    }
//    fun setLanguage(lang: String) {
//        currentLanguage = lang
//    }

    private fun normIdKeepAt(raw: String): Pair<Boolean, String> {
        val t = raw.trim()
        val isGlobal = t.startsWith("@")
        val id = if (isGlobal) t.drop(1).trim().lowercase() else t.lowercase()
        return isGlobal to id
    }
    fun resolveString(
        moduleId: String,
        id: String,
        language: String? = null
    ): String {

        // Use override language if provided, otherwise currentLanguage
        val lang = (language ?: currentLanguage.isoCode)
            .trim()
            .ifBlank { currentLanguage.isoCode }

        if (id.isBlank()) return ""

        val raw = id.trim()
        val explicitGlobal = raw.startsWith("@")

        // Normalize key id: "@Cancel" -> "cancel", "Cancel" -> "cancel"
        val keyId = (if (explicitGlobal) raw.drop(1) else raw)
            .trim()
            .lowercase()

        // Your map currently stores globals as "@cancel.en"
        val moduleBase = "$moduleId.$keyId"
        val globalBase = "@$keyId"

        fun lookup(base: String, l: String): String? =
            globalMap["$base.$l"]

        return if (explicitGlobal) {
            // "@Cancel" -> global only
            lookup(globalBase, lang)
                ?: lookup(globalBase, defaultLanguage.isoCode)
                ?: id
        } else {
            // "Cancel" -> module first, else global fallback
            lookup(moduleBase, lang)
                ?: lookup(globalBase, lang)
                ?: lookup(moduleBase, defaultLanguage.isoCode)
                ?: lookup(globalBase, defaultLanguage.isoCode)
                ?: id
        }
    }

    // Helper to create a common/shared string (adds '@' automatically)
    fun sharedString(
        id: String,
        en: String,
        es: String? = null,
        fr: String? = null
    ) = LanguageStrings(id = "@$id", en = en, es = es, fr = fr)

    // Helper to create a module-scoped string (no '@')
    fun moduleString(
        id: String,
        en: String,
        es: String? = null,
        fr: String? = null
    ) = LanguageStrings(id = id, en = en, es = es, fr = fr)

}

//object Dictionary
//{
//    private var globalMap: Map<String, String> = emptyMap()
//    private const val defaultLanguage: String = "en"
//    var currentLanguage: String = "en"
//
//    data class LanguageStrings(
//        val id: String,              // may be "@cancel" or "cancel"
//        val en: String,
//        val es: String? = null,
//        val fr: String? = null
//    )
//
//    fun setGlobalMap(map: Map<String, String>) {
//        globalMap = map
//    }
//    fun setLanguage(lang: String) {
//        currentLanguage = lang
//    }
//
//    private fun normIdKeepAt(raw: String): Pair<Boolean, String> {
//        val t = raw.trim()
//        val isGlobal = t.startsWith("@")
//        val id = if (isGlobal) t.drop(1).trim().lowercase() else t.lowercase()
//        return isGlobal to id
//    }
//    fun resolveString(
//        moduleId: String,
//        id: String,
//        language: String? = null
//    ): String {
//
//        // Use override language if provided, otherwise currentLanguage
//        val lang = (language ?: currentLanguage)
//            .trim()
//            .ifBlank { currentLanguage }
//
//        if (id.isBlank()) return ""
//
//        val raw = id.trim()
//        val explicitGlobal = raw.startsWith("@")
//
//        // Normalize key id: "@Cancel" -> "cancel", "Cancel" -> "cancel"
//        val keyId = (if (explicitGlobal) raw.drop(1) else raw)
//            .trim()
//            .lowercase()
//
//        // Your map currently stores globals as "@cancel.en"
//        val moduleBase = "$moduleId.$keyId"
//        val globalBase = "@$keyId"
//
//        fun lookup(base: String, l: String): String? =
//            globalMap["$base.$l"]
//
//        return if (explicitGlobal) {
//            // "@Cancel" -> global only
//            lookup(globalBase, lang)
//                ?: lookup(globalBase, defaultLanguage)
//                ?: id
//        } else {
//            // "Cancel" -> module first, else global fallback
//            lookup(moduleBase, lang)
//                ?: lookup(globalBase, lang)
//                ?: lookup(moduleBase, defaultLanguage)
//                ?: lookup(globalBase, defaultLanguage)
//                ?: id
//        }
//    }
//
//    // Helper to create a common/shared string (adds '@' automatically)
//    fun sharedString(
//        id: String,
//        en: String,
//        es: String? = null,
//        fr: String? = null
//    ) = LanguageStrings(id = "@$id", en = en, es = es, fr = fr)
//
//    // Helper to create a module-scoped string (no '@')
//    fun moduleString(
//        id: String,
//        en: String,
//        es: String? = null,
//        fr: String? = null
//    ) = LanguageStrings(id = id, en = en, es = es, fr = fr)
//
//}