@file:Keep

package com.linkly.companion.api

import androidx.annotation.Keep
import com.linkly.companion.api.common.POS
import com.linkly.companion.api.common.Receipt
import com.linkly.companion.api.common.TokenObject
import com.linkly.companion.api.common.TransactionInformation
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

const val ASYNC_EVENT_TYPE = "AsyncEvent"

/**
 * Enum-like object providing allowed graphic codes for AsyncEvent.
 *
 * Used in conjunction with the `graphicCode` property of the AsyncEvent class.
 */
object GraphicCode {
    const val PROCESSING = "0" // processing icon
    const val VERIFICATION = "1" // verification icon
    const val QUESTION = "2" // question icon
    const val PRESENT_CARD = "3" // present card icon
    const val SELECT_ACCOUNT = "4" // select account icon
    const val ENTER_PIN = "5" // enter pin icon
    const val FINISHED = "6" // finished icon
    const val RESERVED = "7" // reserved
    const val INSERT_CARD = "8" // insert card icon
    const val WAVE = "9" // wave icon
    const val ALL_CARDS = "A" // all cards icon
    const val REMOVE_CARD = "B" // remove card icon
    // Extend as required
}

/**
 * Async mode message sent from the Terminal to the POS at any time.
 *
 * This message does not require a response and must contain the Common Response Properties.
 *
 * @inheritDoc
 * @property responseType Always "AsyncEvent".
 * @property display Optional. String to display to the POS operator. May contain newlines and be in any language.
 * @property state Optional. Enum field providing detailed state information (e.g., get_card, pin_entry, trans_approved, etc.).
 * @see State
 * @property graphicCode Optional. Indicates which graphic icon/animation to display on the POS (see allowed values).
 * @see GraphicCode
 * @property keyMask Optional. Comma-separated list of allowed keys (OK, Cancel, Yes, No, Authorise). If absent, no keys are displayed.
 * @see [com.linkly.companion.api.common.KeyCode]
 * @property configReceived Optional. If true, PayApp has just received a new configuration from the TMS. May occur outside a sale.
 * @property zDebug Optional. Debug commands for serial pos.
 * @property legacyPosConnected Optional. If true, indicates that the legacy POS has connected and the AsyncEvent is being sent to it.
 */
@Serializable
@SerialName(ASYNC_EVENT_TYPE)
data class AsyncEvent(
    override var sessionId: String,
    override var linklyId: String,
    override var cloudToken: String? = null,
    override var apiVersion: String,
    override var success: Boolean,
    override var txnInfo: TransactionInformation? = null,
    override var receipt: Receipt? = null,
    override var merchant: Int? = null,
    override var application: String? = null,
    override var configDateTime: String? = null,
    override var tokenObject: TokenObject? = null,
    @Transient
    override var originator: POS.Originator = POS.Originator(),
    // override val responseType: String = ASYNC_EVENT_TYPE,
    var display: String? = null,
    var state: String? = null,
    var graphicCode: String? = null,
    var keyMask: String? = null,
    var configReceived: Boolean? = null,
    var zDebug: String? = null,
    var legacyPosConnected: Boolean? = null,
) : CommonResponseProperties

/**
 * Enum-like object providing detailed state information for AsyncEvent.
 *
 * These values are constant regardless of the language used for display text content.
 *
 * Used in conjunction with the `state` property of the AsyncEvent class.
 */
object State {
    const val GET_CARD = "get_card"
    const val ACCOUNT_SELECTION = "account_selection"
    const val PIN_ENTRY = "pin_entry"
    const val TRANS_APPROVED = "trans_approved"
    const val TRANS_DECLINED = "trans_declined"
    const val TRANS_CANCELLED = "trans_cancelled"
    const val SIGNATURE_REQUIRED = "signature_required"
    const val REMOVE_CARD = "remove_card"
    const val COMPLETE = "complete"
    const val TMS_PARAMS_RECEIVED = "tms_params_received"
    const val NEW_FILE_RECEIVED = "new_file_received"
    const val TIP_ENTRY = "tip_entry"
    // extend as required

    /***
     * special use case state for new file received.
     *
     * @param fileName The name of the file that has been received.
     */
    fun getNewFileReceivedState(fileName: String): String = "new_file_received=$fileName"
}
