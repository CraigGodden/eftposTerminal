package com.linkly.idlescreen.phone.modules.BasketData

import com.linkly.idlescreen.phone.PayApp.TransRec
import com.linkly.idlescreen.phone.app.Action
import com.linkly.idlescreen.phone.app.ActionType
import com.linkly.idlescreen.phone.app.ImageContentScale
import com.linkly.idlescreen.phone.app.RenderNode
import com.linkly.idlescreen.phone.app.RenderType
import com.linkly.idlescreen.phone.app.WidgetSection
import com.linkly.idlescreen.phone.plugin.PayAppBaseModule
import com.linkly.idlescreen.phone.plugin.ModuleManifestInterface
import com.linkly.idlescreen.phone.plugin.ModuleResult
import com.linkly.idlescreen.phone.plugin.PluginManager
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put

class BasketData : PayAppBaseModule() {

    override val manifest: ModuleManifestInterface = BasketDataManifest()

    private var basketData: JsonObject = JsonObject(emptyMap())
    private var drawingWidget = false

    override fun onPowerUp(): ModuleResult {
        return ModuleResult.Continue
    }

    override fun onModuleEnabled() {
        drawingWidget = false
//drawBasketWidget();

        scheduleIntervalTimer(id = "updateBasket", intervalMs = 3000)

        debug("onModuleEnabled")
    }

    override fun onModuleDisabled() {
        drawingWidget = false
        debug("onModuleDisabled")
    }



    override fun onBasketData(basket: JsonObject) {

        drawBasketWidget(basket);


        if (drawingWidget) {
            return
        }

    }

    override fun onTxnComplete(transRec: TransRec): ModuleResult {

        removeWidget("basket")
        return ModuleResult.Continue

    }


    override fun onTimedEvent(id: String): ModuleResult {
        return when (id) {
            "updateBasket" -> {
                debug("updateBasket")
                drawBasketWidget()
                ModuleResult.Continue
            }
            else -> ModuleResult.Continue
        }
    }

    data class Item(val qty: Int, val unitPrice: Double, val name: String)
    var item_list = listOf(
        Item(2, 1.99, "Bananas (kg)"),
        Item(1, 3.49, "Wholemeal Bread"),
        Item(6, 0.79, "Free Range Eggs"),
        Item(1, 4.99, "Cheddar Cheese"),
        Item(1, 4.99, "Cheddar Cheese"),
        Item(1, 4.99, "Cheddar Cheese"),
        Item(1, 4.99, "Cheddar Cheese"),
        Item(1, 4.99, "Cheddar Cheese"),
        Item(1, 4.99, "Cheddar Cheese"),

        Item(3, 1.59, "Greek Yogurt")
    )
    var items = listOf<Item>()

    private fun drawBasketWidget(basket: JsonObject? = null) {
        val basket: JsonObject = run {

            // get the first item from item_list and append it to items
            // then remove that item from item_list
            // if item_list is empty, return and remove widget

            if (item_list.isEmpty()) {
                removeWidget("basket")
                return
            }

            // Grow the displayed items list and shrink the remaining pool.
            val nextItem = item_list.first()
            items = items + nextItem
            item_list = item_list.drop(1)

            val total = items.sumOf { it.qty * it.unitPrice }

            buildJsonObject {
                put("amount", total)
                put("items", buildJsonArray {
                    items.forEach { item ->
                        add(
                            buildJsonObject {
                                put("qty", item.qty)
                                put("amountUnit", item.unitPrice)
                                put("name", item.name)
                            }
                        )
                    }
                })
            }
        }

        // Build one row per basket item from the JSON above
        val itemsArray = basket["items"]?.jsonArray

        val basket_rows: List<RenderNode> = itemsArray?.map { element ->
            val obj = element.jsonObject
            val name = obj["name"]?.jsonPrimitive?.content ?: ""
            val qty = obj["qty"]?.jsonPrimitive?.content?.toIntOrNull() ?: 0
            val unitPrice = obj["amountUnit"]?.jsonPrimitive?.content?.toDoubleOrNull() ?: 0.0
            val lineTotal = qty * unitPrice

            // A row with item name on the left and qty x price = total on the right
            RenderNode(
                type = RenderType.ROW,
                children = listOf(
                    RenderNode(
                        type = RenderType.TEXT,
                        text = name
                    ),
                    RenderNode(
                        type = RenderType.TEXT,
                        text = "${qty} x ${"%.2f".format(unitPrice)} = ${"%.2f".format(lineTotal)}"
                    )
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
                        type = RenderType.IMAGE,
                        file = manifest.launchIcon,
                        size = "SMALL",
                        shape = "ROUNDED",
                        contentScale = ImageContentScale.FIT,
                        onClick = Action(
                            type = ActionType.LAUNCH_APP,
                            appId = "TestModule"
                        )
                    ),
                    RenderNode(
                        type = RenderType.TEXT,
                        text = "Total: ${"%.2f".format(totalAmount)}"
                    ),
                )
            ),
            rows = basket_rows
        )

        PluginManager.updateWidget(
            appId = "basket",
            newRender = basketWidget,
            spanColumns = -1,
            section = WidgetSection.TOP,
            pinToBottom = false,
            pinToTop = true,
           // isolate = true,
            // allignement = left, right, centre
            // widget override to must draw
            onClick = null
        )
    }
}
