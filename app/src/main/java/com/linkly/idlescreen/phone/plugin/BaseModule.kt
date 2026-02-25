package com.linkly.idlescreen.phone.plugin

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import com.linkly.companion.api.CommonRequestProperties
import com.linkly.idlescreen.phone.PayApp.PayCfg
import com.linkly.idlescreen.phone.PayApp.TransRec
import com.linkly.idlescreen.phone.app.Action
import com.linkly.idlescreen.phone.app.AdItem
import com.linkly.idlescreen.phone.app.AppLineBadge
import com.linkly.idlescreen.phone.app.BadgeDotStyle
import com.linkly.idlescreen.phone.app.IconText
import com.linkly.idlescreen.phone.app.IdleScreenLayout
import com.linkly.idlescreen.phone.app.IdleToast
import com.linkly.idlescreen.phone.app.RenderNode
import com.linkly.idlescreen.phone.app.StatusBarCardLogos
import com.linkly.idlescreen.phone.app.WidgetSection
import com.linkly.idlescreen.phone.plugin.PluginManager.appCallbacks
import kotlinx.serialization.json.*
import java.util.AbstractMap
import kotlin.collections.plusAssign
import kotlin.reflect.KClass


abstract class BaseModule : ModuleContract {

    // holds all vars we get from TMS as well as any we create locally that we want to store
    final override var currentVars: JsonObject? = null

    // These are extracted from currentVars into these.
    final override var moduleEnabled: Boolean = false

    final override var allowWidget: Boolean = false
    final override var allowBadge: Boolean = false
    final override var allowToasts: Boolean = false
    final override var requiresMerchantPassword: Boolean = false
    final override var onlyLaunchIfStandalone: Boolean = false
    final override var widgetNodeName: String = ""
    final override var widgetFileName: String = ""

    override var launchableScreens: List<LaunchableScreen> = emptyList()


    /**
     * Typed helper to read a value from currentVars with a default.
     * Usage:
     *   val n: Int = getConfigVar("n", 0)
     *   val obj: JsonObject = getConfigVar("cfg", buildJsonObject { })
     */
    @Suppress("UNCHECKED_CAST")
    protected fun <T> getConfigVar(key: String, default: T): T {
        val vars = currentVars ?: return default
        val elem = vars[key] ?: return default
        return try {
            when (default) {
                is Int -> elem.jsonPrimitive.intOrNull as T? ?: default
                is Long -> elem.jsonPrimitive.longOrNull as T? ?: default
                is Boolean -> elem.jsonPrimitive.booleanOrNull as T? ?: default
                is Double -> elem.jsonPrimitive.doubleOrNull as T? ?: default
                is Float -> elem.jsonPrimitive.doubleOrNull?.toFloat() as T? ?: default
                is String -> elem.jsonPrimitive.contentOrNull as T? ?: default

                // JSON types: return the element directly if it matches
                is JsonObject -> (elem as? JsonObject ?: default) as T
                is JsonArray -> (elem as? JsonArray ?: default) as T
                is JsonElement -> elem as T

                else -> default
            }
        } catch (_: Exception) {
            default
        }
    }
    fun setConfigVar(key: String, value: Any) {
        val newVars = buildJsonObject {
            currentVars?.forEach { (k, v) -> put(k, v) }
            when (value) {
                is String -> put(key, value)
                is Boolean -> put(key, value)
                is Int -> put(key, value)
                is Long -> put(key, value)
                is Float -> put(key, value)
                is Double -> put(key, value)
                is JsonObject -> put(key, value)
                is JsonPrimitive -> put(key, value)
                else -> put(key, value.toString())
            }
        }
        // saveVars will persist and update currentVars without re-extracting
        saveVars(newVars)
    }
    fun removeConfigVar(key: String) {
        val newVars = buildJsonObject {
            currentVars?.forEach { (k, v) -> if (k != key) put(k, v) }
        }
        saveVars(newVars)
    }


    /**
     * Gets enum config from manifest or throws error
     * Usage:
     * val blah = getConfigVarFromManifest(MyEnum::class)
     */
    protected fun <T : Enum<T>> getConfigVarFromManifest(
        enumClass: KClass<T>
    ): T {
        val key = enumClass.simpleName
            ?: error("Enum class must have a name")
        val spec = manifest.moduleVars.firstOrNull { it.name.equals(key, ignoreCase = true) }
            ?: error("Config var '$key' is not defined in manifest.moduleVars for module '${manifest.moduleId}'")

        val value = getConfigVar(key, spec.defaultValue)

        return enumClass.java.enumConstants
            .firstOrNull { it.name.equals(value.toString(), ignoreCase = true) }
            ?: error("Value '$value' for config var '$key' is not a valid enum constant for ${enumClass.simpleName}")
    }

    /**
     * Gets config from Stored Var sd defined by the manifest
        - Var must be in the manifest, and the manifest defines the default value
        - varName is case-insensitive and if not found in the manifest, and error  is thrown
     * Usage:
     * val blah = getConfigVarFromManifest("my-config-var") as Int
     */
    protected fun getConfigVarFromManifest(name: String): Any {
        val spec = manifest.moduleVars.firstOrNull { it.name.equals(name, ignoreCase = true) }
            ?: error("Config var '$name' is not defined in manifest.moduleVars for module '${manifest.moduleId}'")

        return when (spec.type) {
            ModuleVarType.STRING -> {
                val def = spec.defaultValue?.toString()
                    ?: error("Config var '$name' in manifest for module '${manifest.moduleId}' has no defaultValue")
                getConfigVar(spec.name, def)
            }
            ModuleVarType.INT -> {
                val def = when (val raw = spec.defaultValue) {
                    is Int -> raw
                    is Number -> raw.toInt()
                    is String -> raw.toIntOrNull()
                    else -> null
                } ?: error("Config var '$name' in manifest for module '${manifest.moduleId}' has no usable Int defaultValue")
                getConfigVar(spec.name, def)
            }
            ModuleVarType.BOOLEAN -> {
                val def = when (val raw = spec.defaultValue) {
                    is Boolean -> raw
                    is Number -> raw.toInt() != 0
                    is String -> raw.equals("true", true) || raw == "1"
                    else -> null
                } ?: error("Config var '$name' in manifest for module '${manifest.moduleId}' has no usable Boolean defaultValue")
                getConfigVar(spec.name, def)
            }
            ModuleVarType.DOUBLE -> {
                val def = when (val raw = spec.defaultValue) {
                    is Double -> raw
                    is Number -> raw.toDouble()
                    is String -> raw.toDoubleOrNull()
                    else -> null
                } ?: error("Config var '$name' in manifest for module '${manifest.moduleId}' has no usable Double defaultValue")
                getConfigVar(spec.name, def)
            }
            ModuleVarType.JSON -> {
                val def = spec.defaultValue as? JsonElement
                    ?: error("Config var '$name' in manifest for module '${manifest.moduleId}' has no usable JsonElement defaultValue")
                getConfigVar(spec.name, def)
            }
            ModuleVarType.FILE -> {
                val def = spec.defaultValue?.toString()
                    ?: error("Config var '$name' in manifest for module '${manifest.moduleId}' has no defaultValue")
                getConfigVar(spec.name, def)
            }
//            ModuleVarType.THEME -> {
//                // Treat ENUM similarly to STRING: the defaultValue must be a string representing one
//                // of the allowedValues; we then read the stored value (if any) as a String.
//                val def = spec.defaultValue?.toString()
//                    ?: error("Config var '$name' in manifest for module '${manifest.moduleId}' has no defaultValue for ENUM type")
//                getConfigVar(spec.name, def)
//            }
        }
    }

    /**
     * Read a theme-backed config var for this module from the raw theme JSON,
     * using the default value defined in manifest.moduleVars for [name].
     *
     * It looks up the ModuleVarSpec with that name, uses its defaultValue as
     * the fallback, and attempts to read a value from the raw theme JSON at
     * "style.modules.<moduleId>.<name>". If anything fails (no spec, no
     * raw theme, path missing, bad type), the manifest defaultValue is
     * returned.
     */
    protected fun getModuleThemeVar(name: String): Any? {
        val spec = manifest.moduleVars.firstOrNull { it.name.equals(name, ignoreCase = true) }
            ?: return null
        val default = spec.defaultValue ?: return null
        val basePath = "style.modules.${manifest.moduleId}"
        val fullPath = "$basePath.$name"
        return PayCfg.getThemeVar(fullPath, default)
    }

    /**
     * Read a theme-backed var from the raw theme JSON at [path]. We first try
     * to resolve a default via PluginManager.getModuleVarDefault for the last
     * segment of the path; if that fails, we still attempt to read the value
     * using an empty-string default so the lookup can succeed when the theme
     * actually defines the var but no manifest default exists. Returns the
     * resolved value (or the fallback used by PayCfg.getThemeVar).
     */
    protected fun getThemeVar(path: String): Any? {
        val key = path.substringAfterLast('.')
        val manifestDefault = getModuleVarDefault(key)
        return if (manifestDefault != null) {
            PayCfg.getThemeVar(path, manifestDefault)
        } else {
            PayCfg.getThemeVar(path, "")
        }
    }
    fun getModuleVarDefault(varName: String): Any? {
        val modules = PluginManager.getOrCreateModules()
        modules.forEach { wrapper ->
            val manifest = wrapper.manifest ?: return@forEach
            val spec = manifest.moduleVars.firstOrNull { it.name.equals(varName, ignoreCase = true) }
            if (spec != null && spec.defaultValue != null) {
                return spec.defaultValue
            }
        }
        return null
    }
    /**
     * Backwards-compatible helper: read a theme var at [path] with an explicit
     * [default]. Prefer the overload without [default] when the var is defined
     * in some module's manifest.moduleVars.
     */
    protected fun <T> getThemeVar(path: String, default: T): T {
        return PayCfg.getThemeVar(path, default)
    }

    /** Return the current autoColumns value used by the host's WidgetGrid. */
    fun getWidgetGridAutoColumns(): Int = appCallbacks?.getWidgetGridAutoColumns() ?: 0

    fun updateSecondaryScreen(node: RenderNode, screenName: String? = null) {
        appCallbacks?.updateSecondaryScreen(manifest.moduleId, node, screenName)
    }

//--------- Implementation Specific UI helpers for Modules ---------

protected fun showScreen(
    asDialog: Boolean = false,
    blocked: Boolean = true,
    screen: @Composable (modifier: Modifier, onExit:(Boolean) -> Unit) -> Unit)
{
    val uir = object : PluginUiShowScreen {
        @Composable
        override fun Content(modifier: Modifier, onExit: (Boolean) -> Unit) {

            CompositionLocalProvider(LocalModule provides manifest.moduleId) {
                screen(modifier, onExit)
            }
        }
    }
    appCallbacks?.setUiScreenRequest(uir)
}
fun launchScreen(screen: @Composable (modifier: Modifier, onExit:(Boolean) -> Unit) -> Unit) {
        val uir = object: PluginUiLaunchable {
        @Composable
        override fun Content(modifier:Modifier, onExit: (Boolean) -> Unit) {
            CompositionLocalProvider(LocalModule provides manifest.moduleId) {
                screen(modifier, onExit)
            }
        }
    }
    appCallbacks?.setUiScreenRequestIdle(uir)
}

//-------------------------------------------------------------------

    // ---- Built-in handlers (kept from your interface)
    fun PowerUpEvent() {
        loadVars()
        Log.d(manifest.moduleId, "onPowerUp: currentVars=$currentVars")
        onPowerUp()
    }

    fun NewConfiguration(config: JsonObject): ModuleResult {
        updateConfig(config)
     //  onNewConfiguration(config)
        return ModuleResult.Continue
    }

    /**
     * Merge incoming cfg into currentVars, then extract idle + module vars, then persist.
     */
    private fun updateConfig(cfg: JsonObject) {
        val merged = buildJsonObject {
            currentVars?.forEach { (k, v) -> put(k, v) }
            cfg.forEach { (k, v) -> put(k, v) }
        }
        currentVars = merged
        Log.d(manifest.moduleId, "onNewConfiguration: currentVars=$currentVars")
        extractIdleScreenVars()
        saveVars(merged)
    }

    /**
     * Extract common IdleScreen vars from currentVars,
     * then apply policy and call extractVarsFromConfig().
     */
    private fun extractIdleScreenVars() {
        // check for enabled flag from TMS
        val enabled = currentVars?.get("enabled")?.jsonPrimitive?.booleanOrNull ?: false
        moduleEnabled = enabled

        // We are Enabled if we are a mandatory module.
        if (manifest.mandatory)
            moduleEnabled = true

        allowWidget = currentVars?.get("allowWidget")?.jsonPrimitive?.boolean ?: false
        allowBadge = currentVars?.get("allowBadge")?.jsonPrimitive?.boolean ?: false
        allowToasts = currentVars?.get("allowToasts")?.jsonPrimitive?.boolean ?: false

        requiresMerchantPassword = currentVars?.get("requiresMerchantPassword")?.jsonPrimitive?.boolean ?: false
        onlyLaunchIfStandalone = currentVars?.get("onlyLaunchIfStandalone")?.jsonPrimitive?.boolean ?: false
        widgetNodeName = currentVars?.get("widgetNodeName")?.jsonPrimitive?.content ?: ""
        widgetFileName = currentVars?.get("widgetFileName")?.jsonPrimitive?.content ?: ""

        // Start with the manifest's launchable screens.
        launchableScreens = manifest.launchableScreens

        if (currentVars?.contains("launchableScreens") == true) {
            val fromTmsLaunchableScreens = currentVars?.get("launchableScreens")?.jsonArray?.mapNotNull { elem ->
                try {
                    Json.decodeFromJsonElement<LaunchableScreen>(elem)
                } catch (e: Exception) {
                    Log.e(manifest.moduleId, "Failed to decode LaunchableScreen: $elem", e)
                    null
                }
            }
            // merge what we got from TMS with launchableScreens
            launchableScreens = launchableScreens.toMutableList().apply {
                fromTmsLaunchableScreens?.forEach { patch ->
                    val existingIndex = indexOfFirst { it.id == patch.id }
                    if (existingIndex != -1) {
                        this[existingIndex] = patch
                    } else {
                        add(patch)
                    }
                }
            }
        }

        val jsonLaunchableScreens: JsonElement =
            Json.encodeToJsonElement(launchableScreens)

        currentVars = buildJsonObject {
            currentVars?.forEach { (k, v) ->
                put(k, v)
            }
            put("launchableScreens", jsonLaunchableScreens)
        }
        updateIdleScreenSettings()
        saveVars(currentVars)

        if (moduleEnabled) {
            addLaunchCapabilities(launchableScreens);
            onModuleEnabled()
        } else {
            // When a module is disabled, ensure any removeOnExit=true secondary screens are removed.
            appCallbacks?.removeSecondaryScreen(manifest.moduleId)
            removeLaunchCapabilities(launchableScreens);
            onModuleDisabled()
        }
    }

    private fun addLaunchCapabilities(screens: List<LaunchableScreen>)
    {
        screens.forEach { screen ->
            if (screen.onLauncher == true)
               appCallbacks?.setLauncherEntry(manifest.moduleId, screen)
            else
                appCallbacks?.removeLauncherEntry(screen)

            if(screen.onLaunchBar ==true)
                appCallbacks?.setLaunchBarEntry(manifest.moduleId,screen)
            else
                appCallbacks?.removeLaunchBarEntry(screen)
        }
    }
    private fun removeLaunchCapabilities(screens: List<LaunchableScreen>)
    {
        screens.forEach { screen ->
            appCallbacks?.removeLaunchBarEntry(screen)
            appCallbacks?.removeLauncherEntry(screen)
        }
    }
    fun updateLaunchIconBadge( screen: LaunchableScreen,  dotValue: Int? = null, dotStyle: BadgeDotStyle? = null, ) {
        appCallbacks?.updateLaunchBarDotValue(manifest.moduleId, screen, dotValue, dotStyle)
    }

    /**
     * Enforce pluginManifest capabilities vs TMS desires.
     */
    fun updateIdleScreenSettings() {
        if (allowWidget && !manifest.supportWidgets) {
            allowWidget = false
        }
        if (allowBadge && !manifest.supportBadges) {
            allowBadge = false
        }
        if (allowToasts && !manifest.supportToasts) {
            allowToasts = false
        }
    }
    // ---- Persistence helpers

    fun loadVars(): JsonObject? {
        val loaded = appCallbacks?.loadModuleVars(manifest.moduleId)
        if (loaded != null) {
            // keep in-memory + derived flags in sync
            currentVars = loaded
        }
        else
            Log.d(manifest.moduleId, "No persisted vars found")
        extractIdleScreenVars()
        saveVars(currentVars)
        return loaded
    }

    fun saveVars(vars: JsonObject? = null) {
        // Prefer explicitly-passed vars when provided and non-empty; otherwise
        // fall back to the current in-memory vars, and finally to an empty object.
        val effective = when {
            vars != null && vars.isNotEmpty() -> vars
            currentVars != null && currentVars!!.isNotEmpty() -> currentVars!!
            else -> buildJsonObject { }
        }
        currentVars = effective
        appCallbacks?.storeModuleVars(manifest.moduleId, effective)
    }

    fun buildHealthEntry(value: JsonObject): Map.Entry<String, JsonObject> =
        AbstractMap.SimpleEntry(manifest.moduleId, value)



    // ---- Timer scheduling helpers for modules ----
    fun scheduleIntervalTimer(id: String, intervalMs: Long): String {
        return scheduleIntervalTimer(
            ownerModuleId = manifest.moduleId,
            id = id,
            intervalMs = intervalMs
        )
    }

    fun scheduleOneShotTimer(id: String, atEpochMillis: Long): String {
        return scheduleOneShotTimer(
            ownerModuleId = manifest.moduleId,
            id = id,
            atEpochMillis = atEpochMillis
        )
    }

    /**
     * Schedule a one-shot timer at the next occurrence of the given 24-hour time
     * ("HH:mm"), in the device's local time zone. If the time is already past
     * for today, it will schedule for tomorrow at that time.
     */
    fun scheduleTimerAt(id: String, time24h: String): String {
        // Parse "HH:mm" safely
        val parts = time24h.split(":")
        require(parts.size == 2) { "time24h must be in HH:mm format" }
        val hour = parts[0].toIntOrNull() ?: error("Invalid hour in time24h: $time24h")
        val minute = parts[1].toIntOrNull() ?: error("Invalid minute in time24h: $time24h")
        require(hour in 0..23) { "Hour must be 0-23 in time24h: $time24h" }
        require(minute in 0..59) { "Minute must be 0-59 in time24h: $time24h" }

        val zone = java.time.ZoneId.systemDefault()
        val now = java.time.ZonedDateTime.now(zone)
        var target = now.withHour(hour).withMinute(minute).withSecond(0).withNano(0)
        if (target.isBefore(now) || target.isEqual(now)) {
            target = target.plusDays(1)
        }
        val atEpochMillis = target.toInstant().toEpochMilli()
        return scheduleOneShotTimer(id, atEpochMillis)
    }


    fun cancelAllMyTimers() {
        cancelTimersForModule(manifest.moduleId)
    }

    override fun addCardLogo(icon: String, hint: String? ) {
        addCardLogo(manifest.moduleId, icon, hint)
    }
    override fun getCardLogoList(): List<CardLogo> = BaseModule.getCardLogoList()

    override fun clearMyCardLogos() {
        removeCardLogosForModule(manifest.moduleId)
    }
    override fun updateSprites(spriteSetId: String, icon: String, count: Int) {
        updateSprites(manifest.moduleId, spriteSetId, icon, count)
    }
    override fun doMPOS2Request(request: CommonRequestProperties){
        appCallbacks?.doMpos2Request(request, manifest.moduleId)
    }

    /**
     * Update or create an idle widget for this plugin and attach an optional
     * click Action. If onClick is null, the existing onClick (if any) is
     * preserved.
     */
    fun updateWidget(appId: String, render: RenderNode, spanColumns: Int = 1,onClick: Action? = null) {

        updateWidget(
            widgetAppId = appId,
            newRender = render,
            onClick = onClick,
            spanColumns = spanColumns
        )

     //   appCallbacks?.updateWidget(appId, render, onClick, spanColumns = spanColumns)
    }
    // ---- Convenience helpers that do NOT require stored state (just PluginManager)
    override fun updateWidget(
        widgetAppId: String,
        newRender: RenderNode,
        onClick: Action?,
        spanColumns: Int,
        section: WidgetSection?,
        pinToTop: Boolean,
        pinToBottom: Boolean,
        backgroundColor: String?,
        showBorder: Boolean?,
        autoDismissAfterMs: Long?,
    ) {
        if (!allowWidget) return

        // Resolve widget section:
        // - prefer explicit section from caller
        // - else map the theme's widgets.defaultSection (String) to WidgetSection
        // - else fallback to BOTTOM
        val themeDefaultSection: WidgetSection? = PluginManager.getTheme()
            ?.style
            ?.widgets
            ?.defaultSection
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
            ?.let { raw ->
                WidgetSection.entries.firstOrNull { it.name.equals(raw, ignoreCase = true) }
            }

        val widgetSection: WidgetSection = section ?: themeDefaultSection ?: WidgetSection.BOTTOM

        appCallbacks?.updateWidget(
            widgetAppId,
            newRender,
            onClick,
            spanColumns,

            widgetSection,

            pinToTop,
            pinToBottom,
            backgroundColor,
            showBorder,
            autoDismissAfterMs
        )
    }

    override fun removeWidget(widgetAppId: String) {
        appCallbacks?.removeWidget(widgetAppId)
    }
    override fun updateStatusBarBadge(
        key: String,
        icon: String?,
        text: String?,
        onClick: Action?,
        badgeValue: Int?,
        badgeDotStyleOverride: BadgeDotStyle?,
        iconGreyedOut: Boolean?,
        iconRotation: Float?,
        iconAlpha: Float?,
        iconOverlay: String?
    ) {
        if (!allowBadge) return
        appCallbacks?.updateStatusBarBadge(
            key,
            icon,
            text,
            onClick,
            badgeValue,
            badgeDotStyleOverride,
            iconGreyedOut,
            iconRotation,
            iconAlpha,
            iconOverlay
        )
    }
    override fun removeStatusBarBadge(key: String) {
        appCallbacks?.removeStatusBarBadge(key)
    }
    override fun addToSystemBar(id: String, label: String?, icon: String? , hint: String? ) {

        appCallbacks?.addSystemIcon(manifest.moduleId, id, icon)
    }

    override fun removeFromSystemBar(id: String) {
        appCallbacks?.removeSystemIcon(id)
    }

    override fun addGetCardButton(label: String, icon: String?, cardType: String) {
        addGetCardButton(GetCardButton(label = label, icon = icon, cardType = cardType))
    }

    override fun removeGetCardButton(label: String? , cardType: String? ) {
        removeGetCardButton { btn ->
            (label == null || btn.label == label) &&
                    (cardType == null || btn.cardType == cardType)
        }
    }
    override fun addToast(icon: String? , text: String, onClick: Action?, timeoutMs: Long ): String {
        val toast = IdleToast(
            ownerModuleId = manifest.moduleId,
            icon = icon,
            text = text,
            onClick = onClick,
            timeoutMs = timeoutMs
        )
        if (!allowToasts) return ""
        appCallbacks?.addToast(toast)
        return toast.id
    }

    override fun removeToast(toastId: String) {
        appCallbacks?.removeToast(toastId)
    }

    /** Remove all toasts that were created by this module. */
    override fun removeAllMyToasts() {
        appCallbacks?.removeToastsByOwner(manifest.moduleId)
    }
    override fun getMyToastCount(): Int {
        return getToastCountForModule(manifest.moduleId)
    }
    override fun setCardLogos(items: List<IconText>) {
        appCallbacks?.setStatusBarCardLogos(
            StatusBarCardLogos(items = items)
        )
    }
    fun getToastCountForModule(moduleId: String): Int =
        appCallbacks?.getToastCountForOwner(moduleId) ?: 0

    // --- Launch Bar helpers ---

    override fun updateLaunchBarDotValue(screen: LaunchableScreen, dotValue: Int? , dotStyle: BadgeDotStyle? , ){
        appCallbacks?.updateLaunchBarDotValue(manifest.moduleId, screen, dotValue, dotStyle)
    }
    override fun setAdvertisingImage(file: String, durationMs: Long? , onClick: Action? ) {
        appCallbacks?.setAdvertisingImage(file, durationMs, onClick)
    }

    /** Append multiple advertising items to the current list. */
    override fun appendAdvertisingItems(extraItems: List<AdItem>) {
        appCallbacks?.appendAdvertisingItems(extraItems)
    }
    override fun clearAdvertising() {
        appCallbacks?.updateAdvertisingItems(emptyList(), null)
    }
    // --- Advertising helpers forwarded to idle host ---
    fun updateAdvertisingItems(
        newItems: List<AdItem>,
        onClick: Action? = null
    ) {
        appCallbacks?.updateAdvertisingItems(newItems, onClick)
    }

    fun setOrAppendAdvertisingImage(
        file: String,
        durationMs: Long? = null,
        onClick: Action? = null
    ) {
        appCallbacks?.setOrAppendAdvertisingImage(file, durationMs, onClick)
    }

    fun setAdvertisingImageClick(onClick: Action?) {
        appCallbacks?.setAdvertisingImageClick(onClick)
    }

    /** Get the current list of status-bar badges. */
    override fun getStatusBarBadges(): List<AppLineBadge> {
        return appCallbacks?.getStatusBarBadges() ?: emptyList()
    }
    fun clearStatusBarBadges() {
        appCallbacks?.clearStatusBarBadges()
    }
    override fun addSecondaryScreen(node: RenderNode, screenName:String?,
                                    width: Int ) {
        appCallbacks?.addSecondaryScreen(
            ownerModuleId= manifest.moduleId,
            node = node,
            removeOnExit = true,
            screenName = screenName,
            width = width
        )
    }
    override fun removeSecondaryScreen(screenName:String? ) {
        appCallbacks?.removeSecondaryScreen(manifest.moduleId, screenName)
    }

    override fun removeSecondaryScreen() {
        appCallbacks?.removeSecondaryScreen(manifest.moduleId)
    }

    fun startIdleCardRead(msr:Boolean, contactless: Boolean) {
        appCallbacks?.startIdleCardRead(msr, contactless)
    }

    fun stopIdleCardRead() {
        appCallbacks?.stopCardReader()
    }

    fun setWidgetsEnabled(enabled: Boolean) {
        appCallbacks?.setWidgetsEnabled(enabled)
    }
    fun setToastsEnabled(enabled: Boolean) {
        appCallbacks?.setToastsEnabled(enabled)
    }
    override fun setStatusBarBadgesEnabled(enabled: Boolean) {
        appCallbacks?.setStatusBarBadgesEnabled(enabled)
    }

    fun clearLaunchBarEntries() { appCallbacks?.clearLaunchBarEntries() }

    fun updatePosDialog(
        line1: String,
        line2: String = "",
        okButton: Boolean = false,
        cancelButton: Boolean = false,
        noButton: Boolean = false,
        yesButton: Boolean = false,
        inputButton: Boolean = false
    ) {
        appCallbacks?.updatePosDialog(
            line1 = line1,
            line2 = line2,
            okButton = okButton,
            cancelButton = cancelButton,
            noButton = noButton,
            yesButton = yesButton,
            inputButton = inputButton
        )
    }

    fun debug(msg: String) =
        Log.d(
            manifest.moduleId.takeIf { it.isNotBlank() }
                ?: this::class.simpleName
                ?: "Plugin",
            msg
        )
    fun getModuleLanguageMap(): Map<String, String> {

        val out = mutableMapOf<String, String>()
        fun normalizeId(raw: String): String {
            val trimmed = raw.trim()
            if (trimmed.isEmpty()) return trimmed

            return when {
                trimmed.startsWith("@") -> {
                    val rest = trimmed.drop(1)
                    "@${rest.lowercase()}"
                }

                trimmed.contains('.') -> {
                    val firstDot = trimmed.indexOf('.')
                    val before = trimmed.substring(0, firstDot + 1) // keep including dot
                    val after = trimmed.substring(firstDot + 1).lowercase()
                    before + after
                }
                else -> trimmed
            }
        }

        fun put(id: String, lang: String, value: String?) {
            if (!value.isNullOrBlank()) {
                out["$id.$lang"] = value
            }
        }

        for (s in manifest.languageStrings) {

            // Normalize: "@Cancel" -> "@cancel"
            val id = normalizeId(s.id)

            put(id, "en", s.en)
            put(id, "es", s.es)
            put(id, "fr", s.fr)
        }

        return out
    }


    fun addCardLogo(ownerModuleId: String, icon: String, hint: String? = null) {
        val exists = cardLogos.any { it.ownerModuleId == ownerModuleId && it.icon == icon && it.hint == hint }
        if (!exists) {
            cardLogos += CardLogo(ownerModuleId = ownerModuleId, icon = icon, hint = hint)
            appCallbacks?.updateCardLogos(cardLogos.toList())
        }
    }
    fun removeCardLogosForModule(ownerModuleId: String) {
        val changed = cardLogos.removeAll { it.ownerModuleId == ownerModuleId }
        if (changed) {
            appCallbacks?.updateCardLogos(cardLogos.toList())
        }
    }


    fun doTxRx(msgType: String, transRec: TransRec, timeoutSeconds: Long, onInterimUiUpdate: (String) -> Unit): Boolean {
        return appCallbacks?.doTxRx(msgType, transRec, timeoutSeconds, onInterimUiUpdate) == true
    }

    fun doRestTxRx(
        method: String,
        url: String,
        headers: Map<String, String> = emptyMap(),
        body: String? = null,
        timeoutSeconds: Long = 30
    ): Pair<Int, String?> = appCallbacks?.doRestTxRx(
        method = method,
        url = url,
        headers = headers,
        body = body,
        timeoutSeconds = timeoutSeconds,
    )!!


    companion object {

        val LocalModule = compositionLocalOf<String> {
           ""
        }
        val LocalTheme = staticCompositionLocalOf<IdleScreenLayout> {
            error("No IdleScreenLayout provided")
        }
        val LocalDispatch = staticCompositionLocalOf<(Action?) -> Unit> {
            error("No IdleScreenAction dispatcher provided")
        }



        @Composable
        fun getLanguageString(id: String, moduleId: String = LocalModule.current): String {
           return Languages.resolveString(moduleId = moduleId, id = id)
        }


        private val getCardButtons: MutableList<GetCardButton> = mutableListOf()
        fun addGetCardButton(button: GetCardButton) {
            synchronized(getCardButtons) {
                // Avoid duplicates: same label & cardType means it's already registered.
                val exists = getCardButtons.any {
                    it.label == button.label && it.cardType == button.cardType
                }
                if (!exists) {
                    getCardButtons += button
                }
            }
        }
        fun removeGetCardButton(predicate: (GetCardButton) -> Boolean) {
            synchronized(getCardButtons) {
                getCardButtons.removeAll(predicate)
            }
        }
        @JvmStatic
        fun getGetCardButtons(): List<GetCardButton> = synchronized(getCardButtons) {
            getCardButtons.toList()
        }

        private val inUseLogos: MutableList<IconText> = mutableListOf()
        fun getInUseLogos(): List<IconText> = inUseLogos.toList()
        fun setInUseLogos(logos: List<IconText>) { inUseLogos.clear(); inUseLogos.addAll(logos) }
        fun clearInUseLogos() { inUseLogos.clear() }
        fun addInUseLogo(logo: IconText) {
            // ensure the logo is not already in there.
            if (!inUseLogos.contains(logo))
                inUseLogos += logo
        }

        // ---- Simple in-memory timer scheduler ----
        data class ScheduledTimer(
            val timerId: String,
            val ownerModuleId: String,
            val logicalId: String,
            val intervalMs: Long?,      // non-null = repeating
            val atEpochMillis: Long?,   // non-null = one-shot
            var nextFireAt: Long
        )

        private val timers = mutableListOf<ScheduledTimer>()
        private fun removeExistingTimer(ownerModuleId: String, logicalId: String) {
            timers.removeAll { it.ownerModuleId == ownerModuleId && it.logicalId == logicalId }
        }

        fun scheduleIntervalTimer(ownerModuleId: String, id: String, intervalMs: Long): String {
            val now = System.currentTimeMillis()
            // Ensure uniqueness per module+logicalId by removing any existing timer with same id
            removeExistingTimer(ownerModuleId, id)
            val timerId = java.util.UUID.randomUUID().toString()
            timers += ScheduledTimer(
                timerId = timerId,
                ownerModuleId = ownerModuleId,
                logicalId = id,
                intervalMs = intervalMs,
                atEpochMillis = null,
                nextFireAt = now + intervalMs
            )
            return timerId
        }
        fun scheduleOneShotTimer(ownerModuleId: String, id: String, atEpochMillis: Long): String {
            // Ensure uniqueness per module+logicalId by removing any existing timer with same id
            removeExistingTimer(ownerModuleId, id)
            val timerId = java.util.UUID.randomUUID().toString()
            timers += ScheduledTimer(
                timerId = timerId,
                ownerModuleId = ownerModuleId,
                logicalId = id,
                intervalMs = null,
                atEpochMillis = atEpochMillis,
                nextFireAt = atEpochMillis
            )
            return timerId
        }
        fun cancelTimer(timerId: String) {
            timers.removeAll { it.timerId == timerId }
        }
        fun cancelTimersForModule(ownerModuleId: String) {
            timers.removeAll { it.ownerModuleId == ownerModuleId }
        }
        fun pollDueTimers(now: Long): List<ScheduledTimer> {
            val due = timers.filter { it.nextFireAt <= now }
            due.forEach { timer ->
                if (timer.intervalMs != null) {
                    // Repeating: schedule the next occurrence.
                    timer.nextFireAt += timer.intervalMs
                } else {
                    // One-shot: remove after first firing.
                    timers.remove(timer)
                }
            }
            return due
        }


        // Card logos registered by modules for the idle screen.
        private val cardLogos: MutableList<CardLogo> = mutableListOf()
        fun getCardLogoList(): List<CardLogo> = cardLogos.toList()


        data class SpriteConfig(
            val ownerModuleId: String,
            val spriteSetId: String,
            val icon: String,
            val count: Int
        )

        // Keyed by (ownerModuleId, spriteSetId) so each module can manage multiple sets.
        private val spriteConfigs: MutableMap<Pair<String, String>, SpriteConfig> = mutableMapOf()

        /**
         * Update or remove a sprite set for a given module.
         * - If count > 0, the set is added/updated.
         * - If count <= 0, the set is removed.
         */
        fun updateSprites(ownerModuleId: String, spriteSetId: String, icon: String, count: Int) {
            val key = ownerModuleId to spriteSetId
            if (count > 0) {
                spriteConfigs[key] = SpriteConfig(
                    ownerModuleId = ownerModuleId,
                    spriteSetId = spriteSetId,
                    icon = icon,
                    count = count
                )
            } else {
                spriteConfigs.remove(key)
            }
        }
        fun getSpriteConfigs(): List<SpriteConfig> = spriteConfigs.values.toList()



    }


}
