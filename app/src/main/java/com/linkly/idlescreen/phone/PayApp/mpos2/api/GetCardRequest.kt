@file:Keep

package com.linkly.companion.api

import androidx.annotation.Keep
import com.linkly.companion.api.common.POS
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

const val GET_CARD_TYPE = "GetCard"

/**
 * Request to prompt the terminal to read a card and optionally select an account.
 *
 * @inheritDoc
 * @param readCard Optional boolean to indicate if the terminal should read a card.
 * @param getAccount Optional boolean to indicate if the terminal should prompt the user to select an account.
 *
 */
@Serializable
@SerialName(GET_CARD_TYPE)
data class GetCardRequest(
    override var requestType: String = GET_CARD_TYPE,
    override var linklyId: String,
    override var cloudToken: String,
    override var sessionId: String,
    override var asyncMode: Boolean? = null,
    override var printAsEvent: Boolean? = null,
    override var receiptMode: String? = null,
    override var merchant: Int? = null,
    override var application: String? = null,
    override var pos: POS = POS(),
    var readCard: Boolean? = null,
    var getAccount: Boolean? = null,
) : CommonRequestProperties
