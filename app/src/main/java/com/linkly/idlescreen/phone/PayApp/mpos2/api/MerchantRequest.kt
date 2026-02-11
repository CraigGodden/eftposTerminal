@file:Keep

package com.linkly.companion.api

import androidx.annotation.Keep
import com.linkly.companion.api.common.POS
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

const val GET_MERCHANT_LIST = "MerchantList"

/**
 * Request to get the list of merchants from the terminal.
 *
 * @inheritDoc
 */
@Serializable
@SerialName(GET_MERCHANT_LIST)
data class MerchantRequest(
    override var requestType: String,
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
