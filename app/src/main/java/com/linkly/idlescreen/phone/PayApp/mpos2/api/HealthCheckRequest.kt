@file:Keep

package com.linkly.companion.api

import androidx.annotation.Keep
import com.linkly.companion.api.common.POS
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

const val HEALTH_CHECK_TYPE = "HealthCheck"

/**
 * Request to verify that the server is still working.
 *
 * **Notes:**
 * - In Sync mode, if the POS wants to send this command while a transaction is in progress, it must be sent on a separate REST request to the transaction request.
 * - In Async mode, this can be sent at any time on the active connection.
 *
 * @inheritDoc
 */
@Serializable
@SerialName(HEALTH_CHECK_TYPE)
data class HealthCheckRequest(
    override var requestType: String = HEALTH_CHECK_TYPE,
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
