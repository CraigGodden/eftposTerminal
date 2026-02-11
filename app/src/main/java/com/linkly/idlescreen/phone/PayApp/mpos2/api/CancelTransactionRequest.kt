@file:Keep

package com.linkly.companion.api

import androidx.annotation.Keep
import com.linkly.companion.api.common.POS
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

const val CANCEL_TRANSACTION_TYPE = "CancelTransaction"

/**
 * Request to attempt cancellation of a transaction based on the original SessionId.
 *
 * **Notes:**
 * - This is a synchronous operation only. A sync client may drop the original transaction request and send a Cancel request on a new connection.
 * - It is not guaranteed to cancel the specified transaction.
 * - A Transaction Response will be sent in response, which will contain the actual transaction result, which may be Cancelled, Approved, or Declined.
 * - If the Payment App receives the Cancel request after a transaction is finished, it will return the result of the previous transaction.
 *
 * @inheritDoc
 */
@Serializable
@SerialName(CANCEL_TRANSACTION_TYPE)
data class CancelTransactionRequest(
    override var requestType: String = CANCEL_TRANSACTION_TYPE,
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
