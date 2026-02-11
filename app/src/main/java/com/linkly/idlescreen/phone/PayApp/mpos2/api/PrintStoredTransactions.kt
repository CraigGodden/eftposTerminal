@file:Keep

package com.linkly.companion.api

import androidx.annotation.Keep
import com.linkly.companion.api.common.POS
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

const val PRINT_STORED_TRANSACTIONS_TYPE = "PrintStoredTransactions"

/**
 * Request to print stored transactions.
 *
 * @inheritDoc
 */
@Serializable
@SerialName(PRINT_STORED_TRANSACTIONS_TYPE)
data class PrintStoredTransactionsRequest(
    override var requestType: String = PRINT_STORED_TRANSACTIONS_TYPE,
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
