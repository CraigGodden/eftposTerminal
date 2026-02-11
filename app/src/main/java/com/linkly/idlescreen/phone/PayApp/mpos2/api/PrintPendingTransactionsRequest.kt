@file:Keep

package com.linkly.companion.api

import androidx.annotation.Keep
import com.linkly.companion.api.common.POS
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

const val PRINT_PENDING_TRANSACTIONS = "PrintPendingTransactions"

/**
 * Request to print pending transactions.
 *
 * @inheritDoc
 */
@Serializable
@SerialName(PRINT_PENDING_TRANSACTIONS)
data class PrintPendingTransactionsRequest(
    override var requestType: String = PRINT_PENDING_TRANSACTIONS,
    override var linklyId: String,
    override var cloudToken: String,
    override var sessionId: String,
    override var asyncMode: Boolean? = null,
    override var printAsEvent: Boolean? = null,
    override var receiptMode: String? = null,
    override var merchant: Int? = null,
    override var application: String? = null,
    override var pos: POS = POS(),
) : CommonRequestProperties
