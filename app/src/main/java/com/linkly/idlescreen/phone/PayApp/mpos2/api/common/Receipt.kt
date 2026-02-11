package com.linkly.companion.api.common

import android.annotation.SuppressLint
import kotlinx.serialization.Serializable

/**
 * Contains receipt data. This object could be present in any response.
 *
 * @property receiptType Present only if receipt data is also present. Allowed values: @see [ReceiptType].
 * @property receiptText Refer to receiptMode for more information.
 * @property lineLength Max line length (number of characters), used when receiptText is present.
 * @property receiptHtml Refer to receiptMode for more information.
 * @property receiptPng Refer to receiptMode for more information.
 * @property receiptJson Refer to receiptMode for more information.
 * @property receiptQrCode The URL address storing the transaction receipt.
 * @property copies Number of receipts to be printed on the POS.
 * @property bankApproved True if the receipt being printed is for an APPROVED bank sale.
 * @property printed Indicates if the receipt was printed to the terminal printer or POS during the sale.
 */
@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class Receipt(
    val receiptType: String? = null,
    val receiptText: String? = null,
    val lineLength: Int? = null,
    val receiptHtml: String? = null,
    val receiptPng: String? = null,
    val receiptJson: String? = null,
    val receiptQrCode: String? = null,
    val copies: Int? = 1,
    val bankApproved: Boolean? = null,
    val printed: Boolean? = null,
)

object ReceiptType {
    const val CUSTOMER = "Customer"
    const val MERCHANT = "Merchant"
    const val SETTLEMENT = "Settlement"
    const val LOGON = "Logon"
    const val AUDIT = "Audit"
    const val DUPLICATE = "Duplicate"
}
