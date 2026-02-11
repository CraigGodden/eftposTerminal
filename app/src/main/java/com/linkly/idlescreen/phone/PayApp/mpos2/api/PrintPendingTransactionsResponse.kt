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

const val PRINT_PENDING_TRANSACTIONS_TYPE = "PrintPendingTransaction"

/**
 * Response to a PrintPendingTransaction request.
 *
 * @inheritDoc
 * @property responseType The transaction type of the requested transaction. Must be "PrintPendingTransaction".
 * @property pendingCount Count of the pending transactions.
 * @property outStandingCount Count of outstanding transactions.
 */
@Serializable
@SerialName(PRINT_PENDING_TRANSACTIONS_TYPE)
data class PrintPendingTransactionsResponse(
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
    // override var responseType: String = PRINT_PENDING_TRANSACTIONS_TYPE,
    var pendingCount: UInt,
    var outStandingCount: UInt,
) : CommonResponseProperties
