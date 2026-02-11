@file:Keep

package com.linkly.companion.api

import androidx.annotation.Keep
import com.linkly.companion.api.common.POS
import com.linkly.companion.api.common.Receipt
import com.linkly.companion.api.common.TokenObject
import com.linkly.companion.api.common.TransactionInformation
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

@Serializable
@SerialName(SLAVE_COMMAND_TYPE)
data class SlaveCommandResponse(
    override var sessionId: String = "",
    override var linklyId: String = "",
    override var cloudToken: String? = null,
    override var apiVersion: String = "",
    override var success: Boolean = false,
    override var txnInfo: TransactionInformation? = null,
    override var receipt: Receipt? = null,
    override var merchant: Int? = null,
    override var application: String? = null,
    override var configDateTime: String? = null,
    override var tokenObject: TokenObject? = null,
    @Transient
    override var originator: POS.Originator = POS.Originator(),
    // override var responseType: String = SLAVE_COMMAND_TYPE,
    var command: String = "",
) : CommonResponseProperties {
    @OptIn(ExperimentalEncodingApi::class)
    fun setCommand(cmd: ByteArray) {
        command = Base64.encode(cmd)
    }

    @OptIn(ExperimentalEncodingApi::class)
    fun getCommand(): ByteArray = Base64.decode(command)
}
