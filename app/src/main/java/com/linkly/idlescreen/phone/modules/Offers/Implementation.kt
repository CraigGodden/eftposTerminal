package com.linkly.idlescreen.phone.modules.Offers

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.linkly.idlescreen.phone.PayApp.TransRec
import com.linkly.idlescreen.phone.modules.Offers.ui.OfferUi
import com.linkly.idlescreen.phone.modules.Offers.ui.OffersAppUi
import com.linkly.idlescreen.phone.plugin.PayAppBaseModule
import com.linkly.idlescreen.phone.plugin.ModuleManifestInterface
import com.linkly.idlescreen.phone.plugin.ModuleResult
import com.linkly.idlescreen.phone.plugin.PluginUiLaunchable

class Offers : PayAppBaseModule() {

    override val manifest: ModuleManifestInterface = OffersManifest()

    override fun onModuleEnabled() {
    }

    override fun onPowerUp(): ModuleResult {
        return ModuleResult.Continue
    }

    // --- Launchable UI from the app launcher or App Launch Bar
    override val pluginUiLaunchable: PluginUiLaunchable?
        get() = object : PluginUiLaunchable {
            @Composable
            override fun Content(onExit: () -> Unit) {
                // In a real app, offers would come from config/TMS; for now, use a demo list.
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
                OffersAppUi(offers = demoOffers, onExit = onExit)
            }
        }

    // required in the demo so that the app can draw on the PayApp Screen.
    @Composable
    override fun FullScreenDisplay(
        transRec: TransRec,
        modifier: Modifier,
        onFinished: (ModuleResult) -> Unit
    ) {
        val custom = pendingFullScreen
        if (custom != null) {
            // one-shot: clear before invoking so we don't loop
            pendingFullScreen = null
            custom(transRec, modifier) { result ->
                useNoUi()
                onFinished(result)
            }
        } else {
            onFinished(ModuleResult.Continue)
        }
    }
}
