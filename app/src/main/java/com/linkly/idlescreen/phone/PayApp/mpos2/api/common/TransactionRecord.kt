@file:Keep

package com.linkly.companion.api.common

import android.annotation.SuppressLint
import androidx.annotation.Keep
import androidx.room.Embedded
import androidx.room.Ignore
import com.linkly.companion.api.TransactionRequest
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

/**
 * Represents an individual transaction record returned by the terminal.
 *
 * @property txnType Type of transaction. Echoed/copied from Transaction Request. For a donation transaction, this will have the value 'donation'.
 * @property txnInfo Common transaction info for this sale.
 * @property linklyId Linkly ID for this transaction.
 * @property application Application that did the payment.
 * @property acquirerCode Acquirer that processed this sale.
 * @property merchantName Optional. Name of the merchant that processed this sale.
 * @property idShift Optional. Shift's identifier.
 * @property idShiftName Optional. Shift name's identifier.
 * @property amount The 'base' transaction amount, including cash but excluding any adjustments (e.g. surcharge, donations, discounts etc) applied during processing.
 * @property amountTip Optional. The approved tip amount.
 * @property amountGst Optional. GST portion of the sale if provided by the POS.
 * @property amountCash Optional. The approved cash amount. Mandatory for Purchase + Cashback and Cash out transactions.
 * @property amountCashOutFee Optional. The cash out transaction fees.
 * @property amountBalance Optional. Balance amount of the card used for the sale.
 * @property amountClearedFundsBalance Optional. Balance amount that the card has for already cleared funds.
 * @property amountPreviousBalance Optional. Previous balance of the card before this sale.
 * @property amountSurcharge Optional. Surcharge amount.
 * @property amountSurchargeTax Optional. The tax surcharge.
 * @property amountDiscount Optional. Discount amount of the transaction.
 * @property discountPercent Optional. Discount percentage of the transaction.
 * @property amountReward Optional. The transaction reward.
 * @property amountAuthorised The total approved amount of the transaction. This is the actual amount charged to the cardholder, after any adjustments.
 * @property accountType Card account type. @see [AccountType]
 * @property currencyCode The 3-character currency code (ISO 4217).
 * @property customerLanguage The customer language (see language codes).
 * @property settlementDate Optional. Acquirer settlement date for the transaction.
 * @property authCode Optional. Acquirer authorisation code.
 * @property approvedOffline Optional. If true, the sale was approved offline.
 * @property uid Optional. Unique ID of transaction (from SQLite database).
 * @property rrn Optional. Retrieval Reference Number of the transaction.
 * @property stan Optional. STAN of the sale that just occurred.
 * @property hostReferenceNumber Optional. Unique ID from the processing host.
 * @property customer Optional. Customer object.
 * @property receipt Optional. The receipt for this transaction record. This will be the customer receipt.
 * @property cardName Text description of card type.
 * @property linklyBin Numeric Linkly 'Bin' or card type identifier.
 * @property entryMode Card entry mode. @see [EntryMode]
 * @property maskedCardNumber Optional. The card number has been masked.
 * @property cardPar Optional. PAR tag from the transaction if present.
 * @property cardToken Optional. Tokenised card number.
 * @property cardFormFactor Optional. Allowed values: watch, phone, paytag, card.
 * @property schemeToken Optional. Scheme token.
 * @property customData Optional. A JSON object where the host may return data that is specific to them.
 * @property geoLocationLatLong Optional. Latitude and longitude where the sale occurred, in decimal format.
 * @property saleOrigination @see [SaleOrigination]
 * @property donations Optional. An array of Donation objects that occurred from the start of this sale.
 * @property dcc Optional. Details of the Currency Conversion that occurred for this sale.
 * @property reversalOrAdviceReason Optional. Conditional reason for reversal or advice. This is only present if the transaction was a reversal or advice type.
 * @property originalTransactionId Optional. Conditional original transaction ID. This is only present if the transaction was a reversal or advice type, and it contains the ID of the original transaction that this record is a reversal or advice.
 * @property approved True if the transaction was approved, false if it was declined or failed.
 */
@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class TransactionRecord(
    val txnType: String,
    @Embedded(prefix = "txnInfo_")
    val txnInfo: TransactionInformation,
    val linklyId: String,
    val application: String,
    val acquirerCode: String,
    val merchantName: String? = null,
    val idShift: Long? = null,
    val idShiftName: String? = null,
    val amount: Long,
    val amountTip: Long? = null,
    val amountGst: Long? = null,
    val amountCash: Long? = null,
    val amountCashOutFee: Long? = null,
    val amountBalance: Long? = null,
    val amountClearedFundsBalance: Long? = null,
    val amountPreviousBalance: Long? = null,
    val amountSurcharge: Long? = null,
    val amountSurchargeTax: Long? = null,
    val amountDiscount: Long? = null,
    val discountPercent: Long? = null,
    val amountReward: Long? = null,
    val amountAuthorised: Long,
    val accountType: String,
    val currencyCode: String,
    val customerLanguage: String,
    val settlementDate: String? = null,
    val authCode: String? = null,
    val approvedOffline: Boolean? = null,
    val uid: String? = null,
    val rrn: String? = null,
    val stan: Int? = null,
    val hostReferenceNumber: String? = null,
    @Embedded(prefix = "customer_")
    val customer: TransactionRequest.Customer? = null,
    @Embedded(prefix = "receipt_")
    val receipt: Receipt? = null,
    val cardName: String,
    val linklyBin: Long,
    val entryMode: String,
    val maskedCardNumber: String? = null,
    val cardPar: String? = null,
    val cardToken: String? = null,
    val cardFormFactor: String? = null,
    val schemeToken: String? = null,
    val geoLocationLatLong: String? = null,
    val saleOrigination: Int,
    val donations: List<Donation>? = null,
    @Embedded(prefix = "dcc_")
    val dcc: Dcc? = null,
    val reversalOrAdviceReason: String? = null,
    val originalTransactionId: String? = null,
    val approved: Boolean,
) {
    // Ignore fields that are not part of the database schema need to be here.
    @Ignore
    var customData: JsonObject? = null

    /**
     * Represents details of the Dynamic Currency Conversion (DCC) for a transaction.
     *
     * @property foreignCurrency The foreign currency code (e.g. "USD").
     * @property baseCurrency The base currency code (e.g. "AUD").
     * @property foreignCurrencyAmount Amount of the sale in the foreign currency.
     * @property baseCurrencyAmount Amount of the sale in the base currency.
     * @property exchangeRate Exchange rate used for the conversion.
     * @property exchangeRateFee Exchange rate fee applied.
     */
    @Serializable
    data class Dcc(
        val foreignCurrency: String,
        val baseCurrency: String,
        val foreignCurrencyAmount: Long,
        val baseCurrencyAmount: Long,
        val exchangeRate: Long,
        val exchangeRateFee: Long,
    )

    /**
     * Represents the simple details of a donation that occurred during the lifetime of a sale.
     *
     * @property merchantName Name of the charity.
     * @property amount Donation amount.
     * @property rrn Reference number of the donation sale.
     * @property success True if the donation was processed and approved.
     */
    @Serializable
    data class Donation(
        val merchantName: String,
        val amount: Long,
        val rrn: String,
        val success: Boolean,
    )
}

object EntryMode {
    const val MAGNETIC_STRIPE = "magnetic_stripe"
    const val ICC_INSERT = "icc_insert"
    const val ICC_CONTACTLESS = "icc_contactless"
    const val MANUAL_ENTRY = "manual_entry"
    const val HOST_LOOKUP = "host_lookup"
}

object SaleOrigination {
    const val MPOS_REST = 0
    const val MPOS_WEBSOCKET = 1
    const val MPOS_INTENT = 2
    const val INTEGRATED_EFT_CLIENT_TCP = 3
    const val INTEGRATED_EFT_CLIENT_SERIAL = 4
    const val CLOUD_EFTPOS = 5
}

object AccountType {
    const val CHEQUE = "cheque"
    const val SAVINGS = "savings"
    const val CREDIT = "credit"
}
