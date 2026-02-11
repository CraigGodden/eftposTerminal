@file:Keep

package com.linkly.companion.api

import androidx.annotation.Keep
import com.linkly.companion.api.common.POS
import com.linkly.companion.api.common.Receipt
import com.linkly.companion.api.common.TokenObject
import com.linkly.companion.api.common.TransactionInformation
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

/**
 * Response to a Merchant request.
 *
 * @inheritDoc
 * @property responseType The transaction type of the requested transaction. Must be "Merchant".
 * @property merchants List of merchants from the payment app.
 */
@Serializable
@SerialName(GET_MERCHANT_LIST)
data class MerchantResponse(
    override var sessionId: String,
    override var linklyId: String,
    override var cloudToken: String?,
    override var apiVersion: String,
    override var success: Boolean,
    override var txnInfo: TransactionInformation?,
    override var receipt: Receipt? = null,
    override var merchant: Int?,
    override var application: String?,
    override var configDateTime: String?,
    override var tokenObject: TokenObject?,
    @Transient
    override var originator: POS.Originator = POS.Originator(),
    // override var responseType: String = GET_MERCHANT_LIST,
    var merchants: List<Merchant>,
) : CommonResponseProperties {
    /**
     * Represents a merchant.
     *
     * @property id ID of the merchant. This must match the ID used when starting operations.
     * This is the value put in the merchant property for transactions, etc.
     * @property name Name of the merchant.
     * @property mode Optional merchant mode. Allowed values: LogOff, EOV, Online, RKIFail.
     */
    @Serializable
    data class Merchant(
        var id: Int,
        var name: String,
        var mode: String? = null,
    )
}
