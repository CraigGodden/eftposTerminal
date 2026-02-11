package com.linkly.companion.api

import com.linkly.companion.api.common.POS
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

const val GET_TOKEN_LIST_TYPE = "GetTokenList"

@Serializable
@SerialName(GET_TOKEN_LIST_TYPE)
data class GetTokenListRequest(
    override var requestType: String = GET_TOKEN_LIST_TYPE,
    var serverId: String? = null,
    override var linklyId: String = "",
    override var cloudToken: String = "",
    override var sessionId: String = "",
    override var asyncMode: Boolean? = null,
    override var printAsEvent: Boolean? = null,
    override var receiptMode: String? = null,
    override var merchant: Int? = null,
    override var application: String? = null,
    override var pos: POS = POS(),
) : CommonRequestProperties
