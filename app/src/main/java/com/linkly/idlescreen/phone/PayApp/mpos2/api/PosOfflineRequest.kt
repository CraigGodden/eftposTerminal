@file:Keep

package com.linkly.companion.api

import androidx.annotation.Keep
import com.linkly.companion.api.common.POS
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

const val POS_OFFLINE_REQUEST_TYPE = "PosOffline"

@Serializable
@SerialName(POS_OFFLINE_REQUEST_TYPE)
data class PosOfflineRequest(
    override var requestType: String = POS_OFFLINE_REQUEST_TYPE,
    override var linklyId: String,
    override var cloudToken: String,
    override var sessionId: String,
    override var asyncMode: Boolean?,
    override var printAsEvent: Boolean?,
    override var receiptMode: String?,
    override var merchant: Int?,
    override var application: String?,
    override var pos: POS,
) : CommonRequestProperties
