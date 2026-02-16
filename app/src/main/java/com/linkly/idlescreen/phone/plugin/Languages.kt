package com.linkly.idlescreen.phone.plugin

object Dictionary
{
    private var globalMap: Map<String, String> = emptyMap()
    private const val commonScope: String = "common"
    private const val defaultLanguage: String = "en"
    var currentLanguage: String = "en"

    data class LanguageStrings(
        val id: String,              // may be "@cancel" or "cancel"
        val en: String,
        val es: String? = null,
        val fr: String? = null
    )

    fun setGlobalMap(map: Map<String, String>) {
        globalMap = map
    }
    fun setLanguage(lang: String) {
        currentLanguage = lang
    }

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
        val lang = (language ?: currentLanguage)
            .trim()
            .ifBlank { currentLanguage }

        if (id.isBlank()) return ""

        val raw = id.trim()
        val explicitGlobal = raw.startsWith("@")

        // Normalize key id: "@Cancel" -> "cancel", "Cancel" -> "cancel"
        val keyId = (if (explicitGlobal) raw.drop(1) else raw)
            .trim()
            .lowercase()

        // Your map currently stores globals as "@.cancel.en"
        val moduleBase = "$moduleId.$keyId"
        val globalBase = "@.$keyId"

        fun lookup(base: String, l: String): String? =
            globalMap["$base.$l"]

        return if (explicitGlobal) {
            // "@Cancel" -> global only
            lookup(globalBase, lang)
                ?: lookup(globalBase, defaultLanguage)
                ?: keyId
        } else {
            // "Cancel" -> module first, else global fallback
            lookup(moduleBase, lang)
                ?: lookup(globalBase, lang)
                ?: lookup(moduleBase, defaultLanguage)
                ?: lookup(globalBase, defaultLanguage)
                ?: keyId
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