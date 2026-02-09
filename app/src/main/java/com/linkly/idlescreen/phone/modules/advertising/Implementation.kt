package com.linkly.idlescreen.phone.modules.advertising

import com.linkly.idlescreen.phone.app.AdItem
import com.linkly.idlescreen.phone.app.AdType
import com.linkly.idlescreen.phone.app.Action
import com.linkly.idlescreen.phone.app.ActionType
import com.linkly.idlescreen.phone.plugin.BaseModule
import com.linkly.idlescreen.phone.plugin.PayAppBaseModule
import com.linkly.idlescreen.phone.plugin.ModuleManifestInterface
import com.linkly.idlescreen.phone.plugin.ModuleResult

class AdvertisingModule : BaseModule() {

    override val manifest: ModuleManifestInterface = AdvertisingManifest()

    // Default ads copied from idle_payload.json's "advertising" section
    private val defaultAdsItems = listOf(
        AdItem(
            type = AdType.IMAGE,
            file = "ads/JB.png",
            durationMs = 10_000L
        ),
        AdItem(
            type = AdType.IMAGE,
            file = "ads/boxingday.jpg",
            durationMs = 6_000L
        ),
        AdItem(
            type = AdType.VIDEO,
            file = "ads/ad.mp4",
            mute = true
        )
    )

    private val defaultAdsOnClick = Action(
        type = ActionType.LAUNCH_APP,
        appId = "purchase"
    )

    override fun onPowerUp(): ModuleResult {
        moduleEnabled = true
        return ModuleResult.Continue
    }

    override fun onModuleEnabled() {
        // Install the default advertising set into the idle screen.
        // First image replaces any existing items, then we append the rest.
        if (defaultAdsItems.isNotEmpty()) {
            val first = defaultAdsItems.first()
            setAdvertisingImage(file = first.file, durationMs = first.durationMs, onClick = defaultAdsOnClick)

            if (defaultAdsItems.size > 1) {
                val tail = defaultAdsItems.drop(1)
                appendAdvertisingItems(tail)
            }
        }

        debug("AdvertisingModule onModuleEnabled: default ads installed")
    }

    override fun onModuleDisabled() {
        debug("AdvertisingModule onModuleDisabled")
        // Clear our ads from the idle screen when this module is disabled.
        clearAdvertising()
    }
}
