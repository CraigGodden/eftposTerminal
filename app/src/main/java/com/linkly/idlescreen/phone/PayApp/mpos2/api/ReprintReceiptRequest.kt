@file:Keep

package com.linkly.companion.api

import androidx.annotation.Keep
import com.linkly.companion.api.common.POS
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

const val REPRINT_TYPE = "Reprint"

/**
 * Request to reprint a transaction receipt.
 *
 * @inheritDoc
 * @property transactionSessionId If absent, reprints the last transaction receipt. If present, retrieves and reprints the receipt for the specified transaction.
 */
@Serializable
@SerialName(REPRINT_TYPE)
data class ReprintReceiptRequest(
    override var requestType: String = REPRINT_TYPE,
    override var linklyId: String,
    override var cloudToken: String,
    override var sessionId: String,
    override var asyncMode: Boolean? = null,
    override var printAsEvent: Boolean? = null,
    override var receiptMode: String? = null,
    override var merchant: Int? = null,
    override var application: String? = null,
    override var pos: POS = POS(),
    var transactionSessionId: String? = null,
) : CommonRequestProperties
