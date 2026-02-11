@file:Keep

package com.linkly.companion.api

import androidx.annotation.Keep
import com.linkly.companion.api.common.Basket
import com.linkly.companion.api.common.POS
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

const val TRANSACTION_TYPE = "Transaction"

/**
 * Transaction types that can be used in the transaction request.
 *
 * @see [TransactionRequest.txnType]
 */
object TransactionTypes {
    const val CASH_PAYMENT = "cash_payment"
    const val PURCHASE = "purchase"
    const val DEPOSIT = "deposit"
    const val PURCHASE_WITH_CASHOUT = "purchase_with_cashout"
    const val CASHOUT = "cashout"
    const val REFUND = "refund"
    const val VOID = "void"
    const val DEFERRED_AUTH = "deferred_auth"
    const val PREAUTH = "preauth"
    const val PREAUTH_COMPLETION = "preauth_completion"
    const val PREAUTH_CANCEL = "preauth_cancel"
    const val PREAUTH_TOPUP = "preauth_topup"
    const val PREAUTH_ENQUIRY = "preauth_enquiry"
    const val PREAUTH_COMPLETION_PARTIAL = "preauth_completion_partial"
    const val PREAUTH_PARTIAL_CANCEL = "preauth_partial_cancel"
    const val PREAUTH_EXTENSION = "preauth_extension"
    const val PREAUTH_QUERY = "preauth_query"
    const val PREAUTH_QUERY_OPEN = "preauth_query_open"
    const val TIP_ADJUST = "tip_adjust"
    const val BALANCE = "balance"
    const val DONATION = "donation"

    // Special transaction types. Only used for specific health server application request.
    const val REVERSAL = "reversal"
    const val ADVICE = "advice"
}

/**
 * MOTO (Mail Order/Telephone Order) types that can be used in the transaction request.
 *
 * @see [TransactionRequest.motoType]
 */
object MotoType {
    const val MAIL_ORDER = "mail_order"
    const val TELEPHONE_ORDER = "telephone_order"
}

/**
 * Card source types that can be used in the transaction request.
 *
 * @see [TransactionRequest.cardSource]
 */
object CardSource {
    const val SWIPED = "swiped"
    const val KEYED = "keyed"
}

/**
 * Represents a transaction request sent from the POS to the terminal.
 *
 * @inheritDoc
 * @property txnType The transaction type. Allowed values: cash_payment, purchase, deposit, purchase_with_cashout, cashout, refund, void, deferred_auth, preauth, preauth_completion, preauth_cancel, preauth_topup, preauth_partial_cancel, preauth_extension, tip_adjust, balance, donation.
 * @property motoType Optional. Indicates if this is a Mail Order/Telephone Order (MOTO) transaction. Allowed values: mail_order, telephone_order. @see [MotoType]
 * @property amount Optional. Total amount of sale in cents. Mandatory for all txnType values except donation.
 * @property amountCash Optional. Amount of cash in cents.
 * @property amountGST Optional. GST portion of the sale in cents.
 * @property amountShipping Optional. Shipping component of the sale in cents.
 * @property amountDiscount Optional. Discount applied to the sale in cents.
 * @property amountSurchargeable Optional. Surcharge-able component of the transaction total amount value.
 * @property amountTippable Optional. Tip-able component of the transaction total in cents.
 * @property txnRef The POS reference number to attach to this transaction (up to 16 characters).
 * @property rrn Optional. Retrieval Reference Number. Mandatory for preauth follow-up transaction types.
 * @property enableTip Optional. Indicates if tipping is enabled. Default is false.
 * @property amountTip Optional. Tip amount in cents. If specified, no tipping flow will execute on the terminal.
 * @property approvalCode Optional. Approval code of the transaction (for completions only).
 * @property language Optional. Language preference for this transaction.
 * @property basket Optional. Basket information for the transaction.
 * @property cardData Optional. Non-financial card number. Format: CardNumber=expiryDate(MMYY).
 * @property cardSource Optional. Card source, e.g., "swiped" or "keyed". @see [CardSource]
 * @property cvv Optional. Non-financial card CVV.
 * @property currencyCode Optional. 3-character currency code (ISO 4217), e.g., "AUD".
 * @property customer Optional. Information about the customer performing the sale.
 * @property customData Optional. Custom data from the POS to the terminal. Json data.
 * @property hasRestrictedItems Indicates if the transaction contains restricted items. Default is false.
 */
@Serializable
@SerialName(TRANSACTION_TYPE)
data class TransactionRequest(
    override var requestType: String = TRANSACTION_TYPE,
    override var linklyId: String,
    override var cloudToken: String,
    override var sessionId: String,
    override var asyncMode: Boolean? = null,
    override var printAsEvent: Boolean? = null,
    override var receiptMode: String? = null,
    override var merchant: Int? = null,
    override var application: String? = null,
    override var pos: POS = POS(),
    var txnType: String,
    var motoType: String? = null,
    var amount: Long? = null,
    var amountCash: Long? = null,
    var amountGST: Long? = null,
    var amountShipping: Long? = null,
    var amountDiscount: Long? = null,
    var amountSurchargeable: Long? = null,
    var amountTippable: Long? = null,
    var txnRef: String,
    var rrn: String? = null,
    var enableTip: Boolean? = null,
    var amountTip: Long? = null,
    var approvalCode: String? = null,
    var language: String? = null,
    var basket: Basket? = null,
    var cardData: String? = null,
    var cardSource: String? = null,
    var cvv: String? = null,
    var currencyCode: String? = null,
    var customer: Customer? = null,
    var customData: JsonObject? = null,
    var hasRestrictedItems: Boolean = false,
) : CommonRequestProperties {
    /**
     * Contains information about the customer that the host may require.
     *
     * @property postCode Optional. Customer's postcode.
     * @property name Optional. Customer's name.
     * @property address Optional. Customer's address.
     * @property mobilePhone Optional. Customer's mobile phone number.
     * @property phone Optional. Customer's phone number.
     * @property loyaltyId Optional. Customer's loyalty ID.
     * @property orderId Optional. Order ID that this transaction is referring to.
     * @property customerCode Optional. Code entered by the customer for identity.
     * @property voucherCode Optional. Voucher code.
     * @property linklyCustomerId Optional. Linkly customer ID.
     */
    @Serializable
    data class Customer(
        var postCode: String? = null,
        var name: String? = null,
        var address: String? = null,
        var mobilePhone: String? = null,
        var phone: String? = null,
        var loyaltyId: String? = null,
        var orderId: String? = null,
        var customerCode: String? = null,
        var voucherCode: String? = null,
        var linklyCustomerId: String? = null,
    )
}
