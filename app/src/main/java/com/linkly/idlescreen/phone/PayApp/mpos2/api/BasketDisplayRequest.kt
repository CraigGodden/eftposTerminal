@file:Keep

package com.linkly.companion.api

import androidx.annotation.Keep
import com.linkly.companion.api.common.Basket
import com.linkly.companion.api.common.POS
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

const val BASKET_DISPLAY_TYPE = "BasketDisplay"

/**
 * Request to display basket data on the terminal screen while the POS is collecting sale data.
 *
 * The actual basket is managed by the POS. This command represents a running view of the basket at this moment.
 *
 * @inheritDoc
 * @property basketObject The basket object to be displayed on the terminal screen.
 */
@Serializable
@SerialName(BASKET_DISPLAY_TYPE)
data class BasketDisplayRequest(
    override var requestType: String = BASKET_DISPLAY_TYPE,
    override var linklyId: String,
    override var cloudToken: String,
    override var sessionId: String,
    override var asyncMode: Boolean? = null,
    override var printAsEvent: Boolean? = null,
    override var receiptMode: String? = null,
    override var merchant: Int? = null,
    override var application: String? = null,
    override var pos: POS = POS(),
    var basketObject: Basket? = null,
) : CommonRequestProperties
