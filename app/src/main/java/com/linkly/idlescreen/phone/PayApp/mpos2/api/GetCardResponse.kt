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
 * Response to a GetCard request.
 * **NOTE** – loyalty cards that are whitelisted will return full track data. Other cards will return masked card data.
 *
 * @inheritDoc
 * @property responseType The transaction type of the requested transaction. Must be "GetCard".
 * @property linklyBin Numeric Linkly ‘Bin’ or card type identifier.
 * @property cardName Cardholder name, e.g., "AMEX".
 * @property accountType Type of account.
 * @property track1 Card Track 1 data.
 * @property track2 Card Track 2 data.
 * @property track3 Card Track 3 data.
 * @property entryMode Entry mode.

 */
@Serializable
@SerialName(GET_CARD_TYPE)
data class GetCardResponse(
    override var sessionId: String,
    override var linklyId: String,
    override var cloudToken: String? = null,
    override var apiVersion: String,
    override var success: Boolean,
    override var txnInfo: TransactionInformation? = null,
    override var receipt: Receipt? = null,
    override var merchant: Int? = null,
    override var application: String? = null,
    override var configDateTime: String? = null,
    override var tokenObject: TokenObject? = null,
    @Transient
    override var originator: POS.Originator = POS.Originator(),
    // override var responseType: String = GET_CARD_TYPE,
    var linklyBin: UInt? = null,
    var cardName: String? = null,
    var accountType: String? = null,
    var track1: String? = null,
    var track2: String? = null,
    var track3: String? = null,
    var entryMode: String? = null,
) : CommonResponseProperties {
    companion object {
        fun busyGetCardResponse(
            request: GetCardRequest,
            originator: POS.Originator,
        ): GetCardResponse =
            GetCardResponse(
                sessionId = request.sessionId,
                linklyId = request.linklyId,
                cloudToken = request.cloudToken,
                apiVersion = "2.0",
                success = false,
                txnInfo =
                    TransactionInformation(
                        responseCode = "BY",
                        responseText = "Terminal Busy",
                    ),
                originator = originator,
            )
    }
}
