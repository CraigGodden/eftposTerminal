@file:Keep

package com.linkly.companion.api

import androidx.annotation.Keep
import com.linkly.companion.api.common.POS
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

const val GET_TERMINAL_CONFIGURATION_TYPE = "GetTerminalConfiguration"

@Serializable
@SerialName(GET_TERMINAL_CONFIGURATION_TYPE)
data class GetTerminalConfigurationRequest(
    override var requestType: String = GET_TERMINAL_CONFIGURATION_TYPE,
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
