package com.linkly.idlescreen.phone.modules.bricked

import android.annotation.SuppressLint
import com.linkly.idlescreen.phone.app.QuickLaunchBarPosition
import com.linkly.idlescreen.phone.plugin.ModuleControlType
import com.linkly.idlescreen.phone.plugin.ModuleVarSpec
import com.linkly.idlescreen.phone.plugin.ModuleEntryPoints
import com.linkly.idlescreen.phone.plugin.ModuleManifestInterface
import com.linkly.idlescreen.phone.plugin.ModuleVarType
import kotlinx.serialization.Serializable

@SuppressLint("UnsafeOptInUsageError")
@Serializable
enum class BrickedDisplayType{
    SPRITES,
    WIDGET
}

class BrickedManifest : ModuleManifestInterface {
    override val moduleId: String = "Bricked"
    override val launchIcon: String = ""
    override val launchName: String = "Bricked"
    override val supportLaunch: Boolean = false
    override val supportWidgets: Boolean = true
    override val supportBadges: Boolean = true
    override val mustHaveMerchantPassword: Boolean = false
    override val onlyLaunchIfStandalone: Boolean = false

    override val collidesWithTags: List<String> = emptyList()

    override var moduleVars: List<ModuleVarSpec> = listOf(
        ModuleVarSpec(
            name = "displayType",
           // themePath = "style.modules.$moduleId",
            themePath = defaultModuleStyleThemePath(),
            type = ModuleVarType.STRING,
            allowedValues = BrickedDisplayType.entries.map { it.name },
            defaultValue = BrickedDisplayType.SPRITES.name,
            controlType = ModuleControlType.SELECT,
            description = "Bricked Screen Display"
        ),
    )

    override val registeredEntryPoints: Set<ModuleEntryPoints> = setOf(
        ModuleEntryPoints.OnPowerUp,
        ModuleEntryPoints.OnTxnStart
    )
}
