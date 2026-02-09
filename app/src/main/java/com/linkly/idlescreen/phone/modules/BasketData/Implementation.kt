package com.linkly.idlescreen.phone.modules.BasketData

import com.linkly.idlescreen.phone.PayApp.TransRec
import com.linkly.idlescreen.phone.app.RenderMetricConfig
import com.linkly.idlescreen.phone.app.RenderNode
import com.linkly.idlescreen.phone.app.RenderType
import com.linkly.idlescreen.phone.app.WidgetSection
import com.linkly.idlescreen.phone.plugin.BaseModule
import com.linkly.idlescreen.phone.plugin.PayAppBaseModule
import com.linkly.idlescreen.phone.plugin.ModuleManifestInterface
import com.linkly.idlescreen.phone.plugin.ModuleResult
import com.linkly.idlescreen.phone.plugin.PluginManager
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

class BasketData : BaseModule() {

    override val manifest: ModuleManifestInterface = BasketDataManifest()

    private var basketData: JsonObject = JsonObject(emptyMap())

    override fun onPowerUp(): ModuleResult {
        return ModuleResult.Continue
    }

    override fun onModuleEnabled() {
        debug("onModuleEnabled")
    }

    override fun onModuleDisabled() {
        debug("onModuleDisabled")
    }

    override fun onBasketData(basket: JsonObject) {
        // Store latest basket payload in case we want it later
        basketData = basket
        drawBasketWidget(basket)
    }

    override fun onTxnComplete(transRec: TransRec): ModuleResult {
        removeWidget("basket")
        return ModuleResult.Continue
    }

    private fun drawBasketWidget(basket: JsonObject) {
        // Build one row per basket item from the incoming JSON
        val itemsArray = basket["items"]?.jsonArray

        val basketRows: List<RenderNode> = itemsArray?.map { element ->
            val obj = element.jsonObject
            val name = obj["name"]?.jsonPrimitive?.content ?: ""
            val qty = obj["qty"]?.jsonPrimitive?.content?.toIntOrNull() ?: 0
            val unitPrice = obj["amountUnit"]?.jsonPrimitive?.content?.toDoubleOrNull() ?: 0.0
            val lineTotal = qty * unitPrice

            RenderNode(
                type = RenderType.METRIC_ROW,
                metric = RenderMetricConfig(
                    label = name,
                    value = "${qty} x ${"%.2f".format(unitPrice)} = ${"%.2f".format(lineTotal)}"
                )
            )
        } ?: emptyList()

        val totalAmount = basket["amount"]?.jsonPrimitive?.content?.toDoubleOrNull() ?: 0.0

        val basketWidget = RenderNode(
            type = RenderType.CARD,
            header = RenderNode(
                type = RenderType.ROW,
                children = listOf(
                    RenderNode(
                        type = RenderType.TEXT,
                        text = "Your Basket"
                    ),
                    RenderNode(
                        type = RenderType.TEXT,
                        text = "Total: ${"%.2f".format(totalAmount)}"
                    ),
                )
            ),
            rows = basketRows
        )

        PluginManager.updateWidget(
            appId = "basket",
            newRender = basketWidget,
            spanColumns = -1,
            section = WidgetSection.TOP,
            pinToBottom = false,
            pinToTop = true,
            onClick = null
        )
    }
}
