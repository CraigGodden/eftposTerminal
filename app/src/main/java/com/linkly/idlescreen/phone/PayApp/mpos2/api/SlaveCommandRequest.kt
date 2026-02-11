@file:Keep

package com.linkly.companion.api

import androidx.annotation.Keep
import com.linkly.companion.api.common.POS
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

const val SLAVE_COMMAND_TYPE = "SlaveCommand"

// Command is a base64 encoded string that will be sent to the slave device.
@Serializable
@SerialName(SLAVE_COMMAND_TYPE)
data class SlaveCommandRequest(
    override var requestType: String = SLAVE_COMMAND_TYPE,
    override var linklyId: String,
    override var cloudToken: String = "",
    override var sessionId: String,
    override var asyncMode: Boolean? = null,
    override var printAsEvent: Boolean? = null,
    override var receiptMode: String? = null,
    override var merchant: Int? = null,
    override var application: String? = null,
    override var pos: POS = POS(),
    var command: String = "",
) : CommonRequestProperties {
    @OptIn(ExperimentalEncodingApi::class)
    fun setCommand(cmd: ByteArray) {
        command = Base64.encode(cmd)
    }

    @OptIn(ExperimentalEncodingApi::class)
    fun getCommand(): ByteArray = Base64.decode(command)
}
