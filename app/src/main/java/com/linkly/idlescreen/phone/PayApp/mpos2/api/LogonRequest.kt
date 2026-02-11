@file:Keep

package com.linkly.companion.api

import androidx.annotation.Keep
import com.linkly.companion.api.common.POS
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

const val LOGON_TYPE = "Logon"

/**
 * Request to logon to the from the terminal.
 *
 * @inheritDoc
 */
@Serializable
@SerialName(LOGON_TYPE)
data class LogonRequest(
    override var requestType: String = LOGON_TYPE,
    override var linklyId: String,
    override var cloudToken: String = "",
    override var sessionId: String,
    override var asyncMode: Boolean? = null,
    override var printAsEvent: Boolean? = null,
    override var receiptMode: String? = null,
    override var merchant: Int? = null,
    override var application: String? = null,
    override var pos: POS = POS(),
) : CommonRequestProperties
