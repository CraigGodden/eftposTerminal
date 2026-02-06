package com.linkly.idlescreen.phone.plugin

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.linkly.idlescreen.phone.PayApp.PayCfg
import com.linkly.idlescreen.phone.PayApp.TransRec
import com.linkly.idlescreen.phone.app.Action
import com.linkly.idlescreen.phone.app.BadgeDotStyle
import com.linkly.idlescreen.phone.app.RenderNode
import kotlinx.serialization.json.*
import java.util.AbstractMap
import kotlin.reflect.KClass




typealias ScreenOnBack = (Boolean) -> Unit
typealias ScreenContent = @Composable (Modifier, ScreenOnBack) -> Unit
typealias BlockingScreenOnComplete = () -> Unit
typealias BlockingScreenContent = @Composable (Modifier, ScreenOnBack, BlockingScreenOnComplete) -> Unit


abstract class BaseModule : ModuleContract {

    // holds all vars we get from TMS as well as any we create locally that we want to store
    final override var currentVars: JsonObject? = null

    // These are extracted from currentVars into these.
    final override var moduleEnabled: Boolean = false

    // to be deprecated
    final override var allowLaunch: Boolean = false

    final override var allowWidget: Boolean = false
    final override var allowBadge: Boolean = false
    final override var allowToasts: Boolean = false
    final override var requiresMerchantPassword: Boolean = false
    final override var onlyLaunchIfStandalone: Boolean = false
    final override var widgetNodeName: String = ""
    final override var widgetFileName: String = ""

    // new vars from TMS?

    // Let TMS specify the LaunchableScreens for this module,
    //var launchableScreens: MutableList<LaunchableScreen> = mutableListOf()

    //override var launchableScreens = emptyList<LaunchableScreen>()
    var launchableScreens: List<LaunchableScreen> = emptyList()
    @kotlinx.serialization.Serializable
    data class LaunchableScreenPatch(
        val id: String,
        val onLaunchBarForAutoBuild: Boolean? = null,
        val onLauncher: Boolean? = null,
        val moduleId: String? = null,
        val label: String? = null,
        val icon: String? = null,
    )

    private fun LaunchableScreen.applyPatch(p: LaunchableScreen): LaunchableScreen =
        copy(
            onLaunchBarForAutoBuild = p.onLaunchBarForAutoBuild ?: onLaunchBarForAutoBuild,
            onLauncher              = p.onLauncher              ?: onLauncher,
            moduleId                = p.moduleId                ?: moduleId,
            label                   = p.label                   ?: label,
            icon                    = p.icon                    ?: icon,
        )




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
        val manifestDefault = PluginManager.getModuleVarDefault(key)
        return if (manifestDefault != null) {
            PayCfg.getThemeVar(path, manifestDefault)
        } else {
            // No manifest default anywhere: still try to read from theme JSON.
            // Use an empty String as a neutral default; callers can cast/handle.
            PayCfg.getThemeVar(path, "")
        }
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
    fun getWidgetGridAutoColumns(): Int = PluginManager.getWidgetGridAutoColumns()

    fun debug(msg: String) =
        Log.d(
            manifest.moduleId.takeIf { it.isNotBlank() }
                ?: this::class.simpleName
                ?: "Plugin",
            msg
        )

    /**
     * Update this module's stored secondary screen RenderNode without
     * changing whether it is currently visible. If one of this module's
     * screens is active, it will pick up the new node on the next render;
     * otherwise the updated node will be used when this module's screen
     * comes to the front.
     */
    fun updateSecondaryScreen(node: RenderNode, screenName: String? = null) {
        PluginManager.updateSecondaryScreen(manifest.moduleId, node, screenName)
    }

    //--------- Implementation Specific UI helpers for Modules ---------
    protected fun showScreen(
        screen: @Composable (TransRec, Modifier, (ModuleResult) -> Unit) -> Unit
    ): ModuleResult {
        val uir = object : PluginUiShowScreen {
            @Composable
            override fun Content(tr: TransRec, modifier: Modifier, onExit: (ModuleResult) -> Unit) {
                screen(tr, modifier, onExit)
            }
        }
        PluginManager.setUiScreenRequest(uir)
        return ModuleResult.Continue
    }
    fun launchScreen( content: @Composable (onExit: () -> Unit) -> Unit) {
        val uir = object: PluginUiLaunchable {
            @Composable
            override fun Content(onExit: () -> Unit) {
                content(onExit)
            }
        }
        PluginManager.setUiScreenRequestIdle(uir)
    }

//-------------------------------------------------------------------

    // ---- Built-in handlers (kept from your interface)
    fun PowerUpEvent(): ModuleResult {
        loadVars()
        Log.d(manifest.moduleId, "onPowerUp: currentVars=$currentVars")
        return onPowerUp()
    }

    fun NewConfiguration(config: JsonObject): ModuleResult {
        updateConfig(config)
        onNewConfiguration(config)
        return ModuleResult.Continue
    }

    /**
     * Merge incoming cfg into currentVars, then extract idle + module vars, then persist.
     */
    fun updateConfig(cfg: JsonObject) {
        val merged = buildJsonObject {
            currentVars?.forEach { (k, v) -> put(k, v) }
            cfg.forEach { (k, v) -> put(k, v) }
        }
        currentVars = merged

        Log.d(manifest.moduleId, "onNewConfig: currentVars=$currentVars")

        extractIdleScreenVars()
        saveVars(merged)
    }

    /**
     * Extract common IdleScreen vars from currentVars,
     * then apply policy and call extractVarsFromConfig().
     */
    fun extractIdleScreenVars() {
        // Keep moduleEnabled in sync with persisted vars; default to true if absent
        moduleEnabled = currentVars?.get("moduleEnabled")?.jsonPrimitive?.booleanOrNull ?: true

        // chek for enabled flag from TMS
        val enabled = currentVars?.get("enabled")?.jsonPrimitive?.booleanOrNull ?: false
        if (!enabled)
            moduleEnabled = false


    //    allowLaunch = currentVars?.get("allowLaunch")?.jsonPrimitive?.boolean ?: false
        allowWidget = currentVars?.get("allowWidget")?.jsonPrimitive?.boolean ?: false
        allowBadge = currentVars?.get("allowBadge")?.jsonPrimitive?.boolean ?: false
        requiresMerchantPassword = currentVars?.get("requiresMerchantPassword")?.jsonPrimitive?.boolean ?: false
        onlyLaunchIfStandalone = currentVars?.get("onlyLaunchIfStandalone")?.jsonPrimitive?.boolean ?: false
        widgetNodeName = currentVars?.get("widgetNodeName")?.jsonPrimitive?.content ?: ""
        widgetFileName = currentVars?.get("widgetFileName")?.jsonPrimitive?.content ?: ""


        // New....

        launchableScreens = manifest.launchableScreens;

        val tmsLaunchableScreensPatches = currentVars?.get("launchableScreens")?.jsonArray?.mapNotNull { elem ->
            try {
                Json.decodeFromJsonElement<LaunchableScreen>(elem)
            } catch (e: Exception) {
                Log.e(manifest.moduleId, "Failed to decode LaunchableScreen from config: $elem", e)
                null
            }
        }?.toMutableList() ?: mutableListOf()
        val base = launchableScreens // manifest list
        val patches: MutableList<LaunchableScreen> = tmsLaunchableScreensPatches
        val patchById = patches.associateBy { it.id }

        // Keep manifest order, patched
        val mergedBase: List<LaunchableScreen> =
            base.map { s -> patchById[s.id]?.let { s.applyPatch(it) } ?: s }

        // Add any new screens that exist only in TMS (optional, if you allow TMS to add)
        val baseIds = base.map { it.id }.toSet()
        val mergedExtras: List<LaunchableScreen> =
            patches.filter { it.id !in baseIds }
                .map { p ->
                    // create a new screen from defaults, then apply patch
                    LaunchableScreen(id = p.id).applyPatch(p)
                }

        launchableScreens = (mergedBase + mergedExtras).toMutableList()

        updateIdleScreenSettings()


        if (moduleEnabled) {
            addLaunchCapabilities(launchableScreens);
            onModuleEnabled()
        } else {
            // When a module is disabled, ensure any removeOnExit=true secondary screens are removed.
            PluginManager.removeSecondaryScreen(manifest.moduleId)
            removeLaunchCapabilities(launchableScreens);
            onModuleDisabled()
        }


       // extractVarsFromConfig()
    }

    private fun addLaunchCapabilities(screens: List<LaunchableScreen>)
    {
        screens.forEach { screen ->
            if (screen.onLauncher)
                addToLauncher(screen)

            if(screen.onLaunchBarForAutoBuild)
                addToLaunchBar(screen)
        }
    }
    private fun removeLaunchCapabilities(screens: List<LaunchableScreen>)
    {
        screens.forEach { screen ->
            removeFromLaunchBar(screen)
        }
    }
    private fun addToLaunchBar(screen: LaunchableScreen) {
        PluginManager.setLaunchBarEntryEnabled(manifest.moduleId,screen)
    }
   private  fun addToLauncher(screen: LaunchableScreen) {
        PluginManager.setLauncherEntryEnabled(manifest.moduleId, screen)
    }
    fun removeFromLaunchBar(screen: LaunchableScreen) {
        PluginManager.removeLaunchBarEntry(screen)
    }

    fun updateLaunchIconBadge( screen: LaunchableScreen,  dotValue: Int? = null, dotStyle: BadgeDotStyle? = null, ) {
        PluginManager.updateLaunchBarDotValue(manifest.moduleId, screen, dotValue, dotStyle)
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
        val loaded = PluginManager.loadModuleVars(manifest.moduleId)
        if (loaded != null) {
            // keep in-memory + derived flags in sync
            currentVars = loaded
            extractIdleScreenVars()
        }
        else
            Log.d(manifest.moduleId, "No persisted vars found")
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
        PluginManager.storeModuleVars(manifest.moduleId, effective)
    }

    fun buildHealthEntry(value: JsonObject): Map.Entry<String, JsonObject> =
        AbstractMap.SimpleEntry(manifest.moduleId, value)


    /**
     * Update or create an idle widget for this plugin and attach an optional
     * click Action. If onClick is null, the existing onClick (if any) is
     * preserved.
     */
    fun updateWidget(appId: String, render: RenderNode, spanColumns: Int = 1,onClick: Action? = null) {
        PluginManager.updateWidget(appId, render, onClick, spanColumns = spanColumns)
    }

    // ---- Timer scheduling helpers for modules ----
    fun scheduleIntervalTimer(id: String, intervalMs: Long): String {
        return PluginManager.scheduleIntervalTimer(
            ownerModuleId = manifest.moduleId,
            id = id,
            intervalMs = intervalMs
        )
    }

    fun scheduleOneShotTimer(id: String, atEpochMillis: Long): String {
        return PluginManager.scheduleOneShotTimer(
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

    fun cancelTimer(timerId: String) {
        PluginManager.cancelTimer(timerId)
    }

    fun cancelAllMyTimers() {
        PluginManager.cancelTimersForModule(manifest.moduleId)
    }

}
