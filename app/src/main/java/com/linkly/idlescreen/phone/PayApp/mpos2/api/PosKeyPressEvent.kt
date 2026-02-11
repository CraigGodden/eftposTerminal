@file:Keep

package com.linkly.companion.api

import androidx.annotation.Keep
import com.linkly.companion.api.common.KeyCode
import com.linkly.companion.api.common.POS
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

const val POS_KEY_PRESS_TYPE = "PosKeyPress"

/**
 * Async mode message sent from the POS to the Terminal to indicate that the POS operator
 * has pressed a dialog button on the POS.
 *
 * There is no response message for this event.
 *
 * @inheritDoc
 * @property keyCode String identifying the button that was pressed. Allowed values: Ok, Cancel, Yes, No, Authorise.
 * @see KeyCode
 * @property inputData Optional input string for POS dialogs that can prompt the user for input.
 */
@Serializable
@SerialName(POS_KEY_PRESS_TYPE)
data class PosKeyPressEvent(
    override var requestType: String = POS_KEY_PRESS_TYPE,
    override var linklyId: String,
    override var cloudToken: String,
    override var sessionId: String,
    override var asyncMode: Boolean? = null,
    override var printAsEvent: Boolean? = null,
    override var receiptMode: String? = null,
    override var merchant: Int? = null,
    override var application: String? = null,
    override var pos: POS = POS(),
    var keyCode: String,
    var inputData: String? = null,
) : CommonRequestProperties
