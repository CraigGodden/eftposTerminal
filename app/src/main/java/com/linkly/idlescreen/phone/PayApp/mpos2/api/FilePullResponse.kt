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

object FileError {
    const val FILE_NOT_FOUND = "file_not_found"
    const val IO_ERROR = "io_error"
}

@Serializable
@SerialName(FILE_PULL_TYPE)
data class FilePullResponse(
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
    // override val responseType: String = FILE_PULL_TYPE,
    var error: String? = null,
    var base64: String? = null,
    var url: String? = null,
    var totalPackets: Long? = null,
    var packetNumber: Long? = null,
    var fileSize: Long,
    var fileCheckSum: Long? = null,
) : CommonResponseProperties
