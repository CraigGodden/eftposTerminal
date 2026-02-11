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

/**
 * Response to a PrintStoredTransactions request.
 *
 * @inheritDoc
 * @property responseType The transaction type of the requested transaction. Must be "PrintStoredTransactions".
 * @property idProcessor ID of the processor.
 * @property eovCount Count of EOV transactions.
 * @property eovTotal Total of EOV transactions.
 * @property ctlsCount Count of CTLS transactions.
 * @property ctlsTotal Total of CTLS transactions.
 * @property contactCount Count of insert transactions.
 * @property contactTotal Total of insert transactions.
 * @property currencyCode Currency code.
 * @property countryCode Code of country.
 */
@Serializable
@SerialName(PRINT_STORED_TRANSACTIONS_TYPE)
data class PrintStoredTransactionsResponse(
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
    // override var responseType: String = PRINT_STORED_TRANSACTIONS_TYPE,
    var idProcessor: UInt,
    var eovCount: UInt,
    var eovTotal: UInt,
    var ctlsCount: UInt,
    var ctlsTotal: UInt,
    var contactCount: UInt,
    var contactTotal: UInt,
    var currencyCode: UInt,
    var countryCode: UInt,
) : CommonResponseProperties
