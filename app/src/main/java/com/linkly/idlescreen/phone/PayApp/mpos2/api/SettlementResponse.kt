@file:Keep

package com.linkly.companion.api

import android.annotation.SuppressLint
import androidx.annotation.Keep
import com.linkly.companion.api.common.POS
import com.linkly.companion.api.common.Receipt
import com.linkly.companion.api.common.TokenObject
import com.linkly.companion.api.common.TransactionInformation
//import com.linkly.companion.utils.TimeStamp.generateTimeStamp
//import com.linkly.companion.utils.TimeStampFormat
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

/**
 * Response to a Settlement Cutover or Enquiry request.
 *
 * @inheritDoc
 * @property responseType The transaction type of the requested transaction. Must be "Settlement".
 * @property totals Settlement Card Totals object containing totals for all card types.
 * @property cardTotals Optional. Array of Settlement Card Totals objects.
 * @property pendingTotals Optional. Array of Settlement Card Totals objects for pending transactions.
 * @property pendingCardTotals Optional. Array of Settlement Card Totals objects for pending transactions, grouped by card type.
 */
@SuppressLint("UnsafeOptInUsageError")
@Serializable
@SerialName(SETTLEMENT_TYPE)
data class SettlementResponse(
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
    // override var responseType: String = SETTLEMENT_TYPE,
    var totals: SettlementCardTotals? = null,
    var cardTotals: List<SettlementCardTotals>? = null,
    var pendingTotals: List<SettlementCardTotals>? = null,
    var pendingCardTotals: List<SettlementCardTotals>? = null,
) : CommonResponseProperties {
    companion object {
        // Generate busy response
        fun busySettlementResponse(
            request: SettlementRequest,
            originator: POS.Originator,
        ): SettlementResponse =
            SettlementResponse(
                sessionId = request.sessionId,
                linklyId = request.linklyId,
                cloudToken = request.cloudToken,
                apiVersion = "2.0",
                success = false,
                txnInfo =
                    TransactionInformation(
                        responseCode = "BY",
                        responseText = "Terminal Busy",
                  //      txnDateTime = generateTimeStamp(TimeStampFormat.ISO_8601),
                    ),
                originator = originator,
            )
    }

    /**
     * Settlement Card Totals object.
     *
     * @property cardName Scheme card name, or "ALL" for all card types.
     * @property amountPurchase Total amount (in cents) of Purchases for this card type.
     * @property numPurchase Total number of Purchase transactions.
     * @property amountCashOut Total amount (in cents) of Cash Outs for this card type.
     * @property numCashOut Total number of Cash Out/Cash advance transactions.
     * @property amountRefund Total amount (in cents) of Refunds for this card type.
     * @property numRefund Total number of Refund transactions.
     * @property amountTotal Signed total net amount (in cents) of all transactions.
     * @property numTotal Total number of transactions.
     */
    @Serializable
    data class SettlementCardTotals(
        val cardName: String,
        val amountPurchase: Long,
        val numPurchase: Int,
        val amountCashOut: Long,
        val numCashOut: Int,
        val amountRefund: Long,
        val numRefund: Int,
        val amountTotal: Long,
        val numTotal: Int,
    )
}
