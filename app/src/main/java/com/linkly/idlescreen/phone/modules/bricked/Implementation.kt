package com.linkly.idlescreen.phone.modules.bricked

import com.linkly.idlescreen.phone.PayApp.PayCfg
import com.linkly.idlescreen.phone.PayApp.TransRec
import com.linkly.idlescreen.phone.app.ImageContentScale
import com.linkly.idlescreen.phone.app.RenderImageConfig
import com.linkly.idlescreen.phone.app.RenderNode
import com.linkly.idlescreen.phone.app.RenderType
import com.linkly.idlescreen.phone.app.WidgetSection
import com.linkly.idlescreen.phone.plugin.BaseModule
import com.linkly.idlescreen.phone.plugin.PayAppBaseModule
import com.linkly.idlescreen.phone.plugin.ModuleManifestInterface
import com.linkly.idlescreen.phone.plugin.ModuleResult
import com.linkly.idlescreen.phone.plugin.PluginManager
import com.linkly.idlescreen.phone.plugin.PluginManager.getTheme

class BrickedModule : BaseModule() {

    override val manifest: ModuleManifestInterface = BrickedManifest()

    val brickedName = "bricked_widget"

    override fun onPowerUp(): ModuleResult {
        return ModuleResult.Continue
    }

    override fun onModuleEnabled() {
        val brickedDisplayType  = getModuleThemeVar("displayType",) as String
        val brickedImage        = getModuleThemeVar("displayImage",) as String
        val brickedSpriteCount  = getModuleThemeVar("spriteCount", ) as Int

        if (brickedDisplayType == "SPRITES") {
            updateSprites(brickedName, brickedImage, brickedSpriteCount)
        } else {
            val node = RenderNode(
                type = RenderType.IMAGE,

                imageConfig = RenderImageConfig(
                   // file = brickedImage,
                    file = "🧱",
                    contentScale = ImageContentScale.FILL_BOUNDS,
                    fullWidth = true,
                    heightDp = 200,
                ),
            )
            updateWidget(
                widgetAppId = brickedName,
                newRender = node,
                spanColumns = -1,
                section = WidgetSection.TOP,
                pinToTop = true,
            )
        }

        debug("onModuleEnabled")
    }

    override fun onModuleDisabled() {
        // For now we don't need displayType/dt; we just clean up sprites/widgets.
        updateSprites(brickedName, "icons/redbrick.png", 0)
        removeWidget(brickedName)
        debug("onModuleDisabled")


    }

    override fun onTxnStart(transRec: TransRec): ModuleResult {
        debug("onTxnStart Terminal Bricked")
        addToast(text = "Terminal Bricked! Contact Support.", timeoutMs = 5000)
        return ModuleResult.EndCancel
    }
}
