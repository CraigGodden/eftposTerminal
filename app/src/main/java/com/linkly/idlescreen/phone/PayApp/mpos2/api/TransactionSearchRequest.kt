package com.linkly.companion.api

import com.linkly.companion.api.common.POS
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

const val TRANSACTION_SEARCH_TYPE = "TransactionSearch"

@Serializable
@SerialName(TRANSACTION_SEARCH_TYPE)
data class TransactionSearchRequest(
    override var requestType: String = TRANSACTION_SEARCH_TYPE,
    override var linklyId: String,
    override var cloudToken: String,
    override var sessionId: String,
    override var asyncMode: Boolean?,
    override var printAsEvent: Boolean?,
    override var receiptMode: String?,
    override var application: String?,
    override var pos: POS = POS(),
    var tid: String? = null,
    var mid: String? = null,
    override var merchant: Int? = null,
    var txnType: String? = null,
    var rrn: String? = null,
    var authCode: String? = null,
    var dateTimeStart: String? = null,
    var dateTimeEnd: String? = null,
    var stan: String? = null,
    var last4Digits: String? = null,
    var transactionSessionId: String? = null,
    var exAmount: Boolean? = null,
    var amount: Long? = null,
    var settlementDate: String? = null,
    var approvedOnly: Boolean? = null,
    var limit: Int? = null,
) : CommonRequestProperties
