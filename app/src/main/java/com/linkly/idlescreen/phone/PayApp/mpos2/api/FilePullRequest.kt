@file:Keep

package com.linkly.companion.api

import androidx.annotation.Keep
import com.linkly.companion.api.common.POS
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

const val FILE_PULL_TYPE = "FilePull"

@SerialName(FILE_PULL_TYPE)
@Serializable
data class FilePullRequest(
    override var requestType: String = FILE_PULL_TYPE,
    override var linklyId: String,
    override var cloudToken: String,
    override var sessionId: String,
    override var asyncMode: Boolean? = null,
    override var printAsEvent: Boolean? = null,
    override var receiptMode: String? = null,
    override var merchant: Int? = null,
    override var application: String? = null,
    override var pos: POS = POS(),
    var fileName: String,
) : CommonRequestProperties
