@file:Keep

package com.linkly.companion.api.common

import android.annotation.SuppressLint
import androidx.annotation.Keep
import kotlinx.serialization.Serializable

/**
 * Contains information about the request that was sent to the acquirer.
 * May be present in any response.
 *
 * @property responseCode The 2-character response code for the transaction. May be from the acquirer or internally generated.
 * @property responseText Text corresponding to the response code.
 * @property stan Optional STAN, if present.
 * @property txnRef The POS reference number to attach to this transaction. Max 16 chars.
 * @property txnDateTime Date and Time of the operation. Source is either acquirer transaction date/time (if authorized online) or terminal local date/time (if processed offline).
 * @property tid Terminal ID.
 * @property mid Merchant ID.
 * @property turnaroundTime Turnaround time in milliseconds of the sale.
 * @property totalTime Total time that the PayApp was processing the sale, including user input.
 * @property acquirerName Name of acquirer that processed this sale.
 * @property acquirerCode Single character code of the acquirer.
 * @property payAppVersion Version of PayApp that did this request.
 * @property merchantName Merchant name.
 */
@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class TransactionInformation(
    val responseCode: String? = null,
    val responseText: String? = null,
    val stan: String? = null,
    val txnRef: String? = null,
    val txnDateTime: String? = null,
    val tid: String? = null,
    val mid: String? = null,
    val turnaroundTime: Int? = null,
    val totalTime: Int? = null,
    val acquirerName: String? = null,
    val acquirerCode: String? = null,
    val payAppVersion: String? = null,
    val merchantName: String? = null,
)
