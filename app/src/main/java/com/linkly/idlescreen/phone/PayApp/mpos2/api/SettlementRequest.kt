@file:Keep

package com.linkly.companion.api

import androidx.annotation.Keep
import androidx.room.Ignore
import com.linkly.companion.api.common.POS
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

const val SETTLEMENT_TYPE = "Settlement"

/**
 * Settlement types for the settlement request.
 *
 * - `totals`: Get totals for today if no date is provided. This is the replacement for Settlement/Pre-settlement for orbit.
 * - `shift`: Settle shift totals.
 * - `transactionListing`: Get transaction listing.
 * - `summary`: Get summary of transactions.
 */
object SettlementType {
    const val TOTALS = "totals"
    const val SETTLE = "settlement"
    const val PRE_SETTLE = "presettlement"
    const val LAST_SETTLE = "lastsettlement"
    const val SHIFT_TOTALS = "shift"
    const val TRANSACTION_LISTING = "txnlisting"
    const val SUMMARY = "summary"
}

/**
 * Request to perform a settlement enquiry or cutover.
 *
 * @inheritDoc
 * @property settlementType Type of Settlement. "E" for Enquiry, "C" for Cutover.
 * @property settlementDate The date to settle. Format: DD/MM/YYYY. - Required for Enquiry only.
 * @property resetTotals If type is shift totals, this will "reset" the local shift back to 0 after printing. If "today" & the host supports manual cutover/settlement this will perform a host settlement/cutover
 */
@Serializable
@SerialName(SETTLEMENT_TYPE)
data class SettlementRequest(
    override var requestType: String = SETTLEMENT_TYPE,
    override var linklyId: String,
    override var cloudToken: String,
    override var sessionId: String,
    override var asyncMode: Boolean? = null,
    override var printAsEvent: Boolean? = null,
    override var receiptMode: String? = null,
    override var merchant: Int? = null,
    override var application: String? = null,
    override var pos: POS = POS(),
    var settlementType: String,
    var settlementDate: String? = null,
    var resetTotals: Boolean? = null,
) : CommonRequestProperties {
    // our list of records to pass to the pa.
    @Ignore
    @Transient
    var records: List<SettlementTransactionDetails>? = null

    // If we have a range, provide the end date.
    @Ignore
    @Transient
    var endDate: String? = null

    // Allow a report title to be set for overriding the default title.
    @Ignore
    @Transient
    var reportTitle: String? = null
}

/**
 * Settlement record list to help reduce the overhead of sending unnecessary data.
 */
data class SettlementTransactionDetails(
    val txnType: String,
    val txnInfo_responseCode: String?,
    val txnInfo_responseText: String?,
    val txnInfo_stan: String?,
    val txnInfo_txnRef: String?,
    val txnInfo_txnDateTime: String?,
    val linklyId: String?,
    val application: String?,
    val acquirerCode: String?,
    val merchantName: String?,
    val idShift: Long?,
    val idShiftName: String?,
    val amount: Long,
    val amountTip: Long?,
    val amountGst: Long?,
    val amountCash: Long?,
    val amountCashOutFee: Long?,
    val amountBalance: Long?,
    val amountClearedFundsBalance: Long?,
    val amountPreviousBalance: Long?,
    val amountSurcharge: Long?,
    val amountSurchargeTax: Long?,
    val amountDiscount: Long?,
    val discountPercent: Long?,
    val amountReward: Long?,
    val amountAuthorised: Long,
    val accountType: String?,
    val currencyCode: String?,
    val customerLanguage: String?,
    val settlementDate: String?,
    val authCode: String?,
    val approvedOffline: Boolean?,
    val uid: String?,
    val rrn: String?,
    val stan: String?,
    val hostReferenceNumber: String?,
    val cardName: String?,
    val linklyBin: Long?,
    val entryMode: String?,
    val maskedCardNumber: String?,
    val cardPar: String?,
    val cardToken: String?,
    val cardFormFactor: String?,
    val schemeToken: String?,
    val approved: Boolean,
)
