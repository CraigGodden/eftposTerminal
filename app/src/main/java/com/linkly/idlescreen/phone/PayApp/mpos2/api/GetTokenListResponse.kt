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

@Serializable
@SerialName(GET_TOKEN_LIST_TYPE)
data class GetTokenListResponse(
    // override val responseType: String = GET_TOKEN_LIST_TYPE,
    override var sessionId: String,
    override var linklyId: String,
    override var cloudToken: String?,
    override var apiVersion: String,
    override var success: Boolean,
    override var txnInfo: TransactionInformation?,
    override var receipt: Receipt?,
    override var merchant: Int?,
    override var application: String?,
    override var configDateTime: String?,
    override var tokenObject: TokenObject?,
    @Transient
    override var originator: POS.Originator = POS.Originator(),
) : CommonResponseProperties
