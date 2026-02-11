@file:Keep

package com.linkly.companion.api

import com.linkly.idlescreen.phone.PayApp.mpos2.api.common.TimeStamp.generateTimeStamp
import android.annotation.SuppressLint
import androidx.annotation.Keep
import com.linkly.companion.api.common.POS
import com.linkly.companion.api.common.Receipt
import com.linkly.companion.api.common.TokenObject
import com.linkly.companion.api.common.TransactionInformation
import com.linkly.companion.api.common.TransactionRecord
import com.linkly.idlescreen.phone.PayApp.mpos2.api.common.TimeStampFormat
import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

/**
 * Represents a response containing a list of transaction records and common response properties.
 *
 * @inheritDoc
 * @property responseType The type of this response (default: TRANSACTION_TYPE).
 * @property transactions The list of transaction records included in this response.
 * - Each element is an individual sale.
 * - Records related to the POS-requested sale have the supplied txnRef; others (e.g. donations) have an empty txnRef.
 * - The POS should sum all amountAuthorised fields for records with the same txnRef and verify the total matches the original amount.
 * - The terminal may return an authorised amount less than requested.
 * - Each record contains a receipt; the POS should print each available receipt.
 * - Donation records are included if a donation occurred, with merchantName indicating the charity.
 */
@SuppressLint("UnsafeOptInUsageError")
@Serializable
@SerialName(TRANSACTION_TYPE)
data class TransactionResponse(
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
    // override var responseType: String = TRANSACTION_TYPE,
    var transactions: List<TransactionRecord>,
) : CommonResponseProperties {
    companion object {
        // Generate busy response
        fun busyTransactionResponse(
            request: TransactionRequest,
            originator: POS.Originator,
        ): TransactionResponse =
            TransactionResponse(
                sessionId = request.sessionId,
                linklyId = request.linklyId,
                cloudToken = request.cloudToken,
                apiVersion = "2.0",
                success = false,
                txnInfo =
                    TransactionInformation(
                        responseCode = "BY",
                        responseText = "Terminal Busy",
                        txnDateTime = generateTimeStamp(TimeStampFormat.ISO_8601),
                    ),
                originator = originator,
                transactions =
                    listOf(
                        TransactionRecord(
                            txnType = request.txnType,
                            txnInfo =
                                TransactionInformation(
                                    responseCode = "BY",
                                    responseText = "Terminal Busy",
                                    txnRef = request.txnRef,
                                    txnDateTime = generateTimeStamp(TimeStampFormat.ISO_8601),
                                ),
                            linklyId = request.linklyId,
                            application = request.application ?: "",
                            acquirerCode = "",
                            merchantName = null,
                            idShift = null,
                            idShiftName = null,
                            amount = request.amount ?: 0L,
                            amountTip = request.amountTip,
                            amountGst = null,
                            amountCash = request.amountCash,
                            amountCashOutFee = null,
                            amountBalance = null,
                            amountClearedFundsBalance = null,
                            amountPreviousBalance = null,
                            amountSurcharge = null,
                            amountSurchargeTax = null,
                            amountDiscount = null,
                            discountPercent = null,
                            amountReward = null,
                            amountAuthorised = 0L,
                            accountType = "",
                            currencyCode = "",
                            customerLanguage = "",
                            settlementDate = null,
                            authCode = null,
                            approvedOffline = false,
                            uid = request.sessionId,
                            rrn = null,
                            stan = null,
                            hostReferenceNumber = null,
                            customer = null,
                            receipt = null,
                            cardName = "",
                            linklyBin = 0L,
                            entryMode = "",
                            maskedCardNumber = null,
                            cardPar = null,
                            cardToken = null,
                            cardFormFactor = null,
                            schemeToken = null,
                            geoLocationLatLong = null,
                            saleOrigination = 0,
                            donations = null,
                            dcc = null,
                            reversalOrAdviceReason = null,
                            originalTransactionId = null,
                            approved = false,
                        ),
                    ),
            )
    }
}
