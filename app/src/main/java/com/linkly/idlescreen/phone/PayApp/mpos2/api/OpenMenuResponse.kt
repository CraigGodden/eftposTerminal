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
@SerialName(OPEN_MENU_TYPE)
data class OpenMenuResponse(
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
    // override var responseType: String = OPEN_MENU_TYPE,
) : CommonResponseProperties {
    companion object {
        // Generate busy response
        fun busyOpenMenuResponse(
            request: OpenMenuRequest,
            originator: POS.Originator,
        ): OpenMenuResponse =
            OpenMenuResponse(
                sessionId = request.sessionId,
                linklyId = request.linklyId,
                cloudToken = request.cloudToken,
                apiVersion = "2.0",
                success = false,
                txnInfo =
                    TransactionInformation(
                        responseCode = "BY",
                        responseText = "Terminal Busy",
                    ),
                originator = originator,
            )
    }
}
