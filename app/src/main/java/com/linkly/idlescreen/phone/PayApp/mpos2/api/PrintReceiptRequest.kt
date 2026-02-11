@file:Keep

package com.linkly.companion.api

import androidx.annotation.Keep
import com.linkly.companion.api.common.POS
import com.linkly.companion.api.common.Receipt
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

const val PRINT_RECEIPT_TYPE = "PrintReceipt"

/**
 * Request to print a receipt on the terminal.
 *
 * This request is used to print a receipt on the terminal. The receipt is provided as a parameter.
 *
 * @inheritDoc
 * @property receipt The receipt object to be printed.
 */
@Serializable
@SerialName(PRINT_RECEIPT_TYPE)
data class PrintReceiptRequest(
    override var requestType: String = PRINT_RECEIPT_TYPE,
    override var linklyId: String,
    override var cloudToken: String,
    override var sessionId: String,
    override var asyncMode: Boolean? = null,
    override var printAsEvent: Boolean? = null,
    override var receiptMode: String? = null,
    override var merchant: Int? = null,
    override var application: String? = null,
    override var pos: POS = POS(),
    var receipt: Receipt,
) : CommonRequestProperties
