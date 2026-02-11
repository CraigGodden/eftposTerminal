@file:Keep

package com.linkly.companion.api

import androidx.annotation.Keep
import com.linkly.companion.api.common.POS
import com.linkly.companion.api.common.Receipt
import com.linkly.companion.api.common.TokenObject
import com.linkly.companion.api.common.TransactionInformation
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

/**
 * Common properties included in all response API calls from the server.
 *
 * NOTE: All properties are mutable to allow for hooks for modules to modify them before handling.
 *
 * @property sessionId ID of the session that the POS requested. Should match the request.
 * @property linklyId Linkly Terminal Identifier (LID).
 * @property cloudToken If present, the POS must store this value and use it from now on.
 * @property apiVersion Indicates the Linkly Orbit MPOS API version.
 * @property success Boolean result of the request.
 * @property txnInfo A Transaction Information Object that contains details of the transaction that occurred.
 * @see com.linkly.companion.api.common.TransactionInformation for more details.
 * @property receipt The primary receipt to be printed.
 * @see com.linkly.companion.api.common.Receipt for more details.
 * @property merchant Direct the request to a particular merchant. 0 = default merchant. Other values come from the GetMerchantList call.
 * @property application Application that is responding to the request.
 * @property configDateTime Date/time stamp that the terminal last retrieved a new configuration set. Used by POS to know when to re-fetch configuration.
 * @property tokenObject List of tokens that the terminal accepts for cloud-based POS systems.
 * @see com.linkly.companion.api.common.TokenObject for more details.
 * @property originator Object added by the terminal to identify the origin of the request. This should be a copy of the [POS.Originator] object from the request.
 */
@Serializable
sealed interface CommonResponseProperties {
    // val responseType: String
    var sessionId: String
    var linklyId: String
    var cloudToken: String?
    var apiVersion: String
    var success: Boolean
    var txnInfo: TransactionInformation?
    var receipt: Receipt?
    var merchant: Int?
    var application: String?
    var configDateTime: String?
    var tokenObject: TokenObject?

    @Transient
    var originator: POS.Originator
}
