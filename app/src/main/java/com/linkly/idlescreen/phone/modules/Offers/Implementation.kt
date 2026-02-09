package com.linkly.idlescreen.phone.modules.Offers

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.linkly.idlescreen.phone.PayApp.TransRec
import com.linkly.idlescreen.phone.app.Action
import com.linkly.idlescreen.phone.modules.Offers.ui.OfferUi
import com.linkly.idlescreen.phone.modules.Offers.ui.OffersAppUi
import com.linkly.idlescreen.phone.modules.weather.ui.WeatherAppUi
import com.linkly.idlescreen.phone.plugin.BaseModule
import com.linkly.idlescreen.phone.plugin.PayAppBaseModule
import com.linkly.idlescreen.phone.plugin.ModuleManifestInterface
import com.linkly.idlescreen.phone.plugin.ModuleResult
import com.linkly.idlescreen.phone.plugin.PluginUiLaunchable

class Offers : BaseModule() {

    override val manifest: ModuleManifestInterface = OffersManifest()

    override fun onModuleEnabled() {
    }

    override fun onPowerUp(): ModuleResult {
        return ModuleResult.Continue
    }

    override fun onLaunchScreen(action: Action) {
        launchScreen {modifier,  onExit ->
            val demoOffers = listOf(
                OfferUi(
                    title = "10% off your next purchase",
                    description = "Scan the QR code to claim a 10% discount on your next transaction.",
                    url = "https://example.com/offers/10off",
                    qrImage = "qr_10off.png"
                ),
                OfferUi(
                    title = "Free coffee",
                    description = "Scan to get a voucher for a free coffee at participating stores.",
                    url = "https://example.com/offers/free-coffee",
                    qrImage = "qr_freecoffee.png"

                )
            )
            OffersAppUi(offers = demoOffers, onExit = { onExit(true) })
        }
    }
}
