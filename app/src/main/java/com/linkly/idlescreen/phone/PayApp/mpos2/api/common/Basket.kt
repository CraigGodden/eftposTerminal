package com.linkly.companion.api.common

import android.annotation.SuppressLint
import kotlinx.serialization.Serializable

/**
 * Represents a basket for a transaction.
 *
 * @property id Unique ID for the basket.
 * @property posDatabaseId Unique ID of the POS DB System.
 * @property amount Total price for the basket, in cents, including tax and discount, but excluding surcharge.
 * @property tax Optional. Total tax for the basket, in cents.
 * @property discount Optional. Total discount for the basket, in cents.
 * @property surcharge Optional. Surcharge (e.g. for Credit Card), in cents.
 * @property customerId Optional. Customer ID.
 * @property serverId Optional. Server ID.
 * @property basketHasBlockedProducts Optional. Indicates if the basket contains products blocked by regulations for certain card types.
 * @property items Optional. Array of BasketItem objects. If empty, the terminal will use the previously added basket.
 */
@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class Basket(
    val id: Int,
    val posDatabaseId: Int,
    val amount: Int,
    val tax: Int? = null,
    val discount: Int? = null,
    val surcharge: Int? = null,
    val customerId: Int? = null,
    val serverId: Int? = null,
    val basketHasBlockedProducts: Boolean? = null,
    val items: List<BasketItem>? = null,
) {
    /**
     * Represents an item in a transaction basket.
     *
     * @property id Unique ID for the item.
     * @property sku Merchant assigned SKU for the item.
     * @property qty Quantity (number of units).
     * @property amountUnit Individual unit price for the item, in cents, including tax and discount.
     * @property dateTimeStamp Timestamp of when the item was added to the basket.
     * @property tax Optional. Individual unit tax for the item, in cents.
     * @property discount Optional. Individual unit discount for the item, in cents.
     * @property ean Optional. The EAN (European Article Number) for the item.
     * @property upc Optional. The UPC (Universal Product Code) for the item.
     * @property gtin Optional. The GTIN (Global Trade Item Number) for the item.
     * @property name Optional. A short name for the item.
     * @property desc Optional. A longer description for the item.
     * @property serialNumber Optional. Serial code or other identifying code for the item.
     * @property imageUrl Optional. URL to an image for the item.
     * @property link Optional. URL to a product page for the item.
     * @property isProductLevelBlocked Optional. Indicates if this item is in the POS Product Level Blocking list.
     * @property category Optional. The major category name that this item belongs to (e.g. grocery, beverage, electronics, etc.).
     * @property subCategory Optional. List of subcategory names for the item.
     * @property tag Optional. Comma separated category or type information for the item (e.g. "food, confectionery").
     */
    @Serializable
    data class BasketItem(
        val id: Int,
        val sku: String,
        val qty: Int,
        val amountUnit: Int,
        val dateTimeStamp: Int,
        val tax: Int? = null,
        val discount: Int? = null,
        val ean: String? = null,
        val upc: String? = null,
        val gtin: String? = null,
        val name: String? = null,
        val desc: String? = null,
        val serialNumber: String? = null,
        val imageUrl: String? = null,
        val link: String? = null,
        val isProductLevelBlocked: Boolean? = null,
        val category: String? = null,
        val subCategory: List<String>? = null,
        val tag: String? = null,
    )
}
