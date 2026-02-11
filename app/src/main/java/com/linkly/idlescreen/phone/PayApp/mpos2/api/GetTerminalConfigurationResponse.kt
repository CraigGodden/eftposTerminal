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
import kotlinx.serialization.json.JsonObject

/**
 * Response to a TerminalConfiguration request.
 *
 * @inheritDoc
 * @property responseType The transaction type of the requested transaction. Must be "GetTerminalConfiguration".
 * @property terminalConfiguration Terminal configuration details.
 * @property enginePrimaryConfiguration Primary engine configuration.
 * @property schemes List of supported schemes.
 * @property status Terminal status.
 * @property features Features for future use.
 * @property hardware Hardware information, including firmware details.
 * @property frontEndVariables Front-end variables for 3rd party apps to use, if any.
 * @property legacyPosConnected Indicates if a legacy POS is connected to the terminal. Required as pos connection flag is only apart of async event.
 */
@Serializable
@SerialName(GET_TERMINAL_CONFIGURATION_TYPE)
data class GetTerminalConfigurationResponse(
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
    // override var responseType: String = GET_TERMINAL_CONFIGURATION_TYPE,
    var terminalConfiguration: TerminalConfiguration,
    var enginePrimaryConfiguration: EnginePrimaryConfiguration,
    var schemes: List<Scheme>,
    var status: TerminalStatus,
    var features: JsonObject? = null,
    var hardware: Hardware,
    var frontEndVariables: JsonObject? = null,
    var legacyPosConnected: Boolean = false,
) : CommonResponseProperties {
    /**
     * Terminal configuration details.
     *
     * @property autoSettlementTime Auto settlement time.
     * @property supportsAccountVerification Indicates if account verification is supported.
     * @property supportsActivation Indicates if activation is supported.
     * @property supportsAdvice Indicates if advice is supported.
     * @property supportsBalanceInquiry Indicates if balance inquiry is supported.
     * @property supportsCashout Indicates if cashout is supported.
     * @property supportsCompletion Indicates if completion is supported.
     * @property supportsDcc Indicates if DCC is supported.
     * @property supportsDeferredAuth Indicates if deferred auth is supported.
     * @property supportsDeposit Indicates if deposit is supported.
     * @property supportsEmvFallback Indicates if EMV fallback is supported.
     * @property supportsFundTransfer Indicates if fund transfer is supported.
     * @property supportsMailOrder Indicates if mail order is supported.
     * @property supportsPinChange Indicates if PIN change is supported.
     * @property supportsPreAuth Indicates if pre-auth is supported.
     * @property supportsPreAuthCancellation Indicates if pre-auth cancellation is supported.
     * @property supportsPreAuthExtension Indicates if pre-auth extension is supported.
     * @property supportsPreAuthPartialCancellation Indicates if pre-auth partial cancellation is supported.
     * @property supportsPreAuthQuery Indicates if pre-auth query is supported.
     * @property supportsPreAuthQueryOpen Indicates if pre-auth query open is supported.
     * @property supportsPreAuthReduction Indicates if pre-auth reduction is supported.
     * @property supportsPreAuthTopup Indicates if pre-auth topup is supported.
     * @property supportsPurchase Indicates if purchase is supported.
     * @property supportsPurchaseWithCashback Indicates if purchase with cashback is supported.
     * @property supportsQuasiCash Indicates if quasi cash is supported.
     * @property supportsRefund Indicates if refund is supported.
     * @property supportsRefundMatched Indicates if matched refund is supported.
     * @property supportsSignature Indicates if signature is supported.
     * @property supportsTelephoneOrder Indicates if telephone order is supported.
     * @property supportsTip Indicates if tip is supported.
     * @property supportsTipAdjustment Indicates if tip adjustment is supported.
     * @property supportsVoid Indicates if void is supported.
     * @property supportsVoucher Indicates if voucher is supported.
     * @property supportsWithdrawal Indicates if withdrawal is supported.
     * @property maxSafCount Maximum number of offline sales the terminal can handle.
     */
    @Serializable
    data class TerminalConfiguration(
        val autoSettlementTime: String,
        val supportsAccountVerification: Boolean = false,
        val supportsActivation: Boolean = false,
        val supportsAdvice: Boolean = false,
        val supportsBalanceInquiry: Boolean = false,
        val supportsCashout: Boolean = false,
        val supportsCompletion: Boolean = false,
        val supportsDcc: Boolean = false,
        val supportsDeferredAuth: Boolean = false,
        val supportsDeposit: Boolean = false,
        val supportsEmvFallback: Boolean = false,
        val supportsFundTransfer: Boolean = false,
        val supportsMailOrder: Boolean = false,
        val supportsPinChange: Boolean = false,
        val supportsPreAuth: Boolean = false,
        val supportsPreAuthCancellation: Boolean = false,
        val supportsPreAuthExtension: Boolean = false,
        val supportsPreAuthPartialCancellation: Boolean = false,
        val supportsPreAuthQuery: Boolean = false,
        val supportsPreAuthQueryOpen: Boolean = false,
        val supportsPreAuthReduction: Boolean = false,
        val supportsPreAuthTopup: Boolean = false,
        val supportsPurchase: Boolean = false,
        val supportsPurchaseWithCashback: Boolean = false,
        val supportsQuasiCash: Boolean = false,
        val supportsRefund: Boolean = false,
        val supportsRefundMatched: Boolean = false,
        val supportsSignature: Boolean = false,
        val supportsTelephoneOrder: Boolean = false,
        val supportsTip: Boolean? = null,
        val supportsTipAdjustment: Boolean = false,
        val supportsVoid: Boolean = false,
        val supportsVoucher: Boolean = false,
        val supportsWithdrawal: Boolean = false,
        val maxSafCount: Int = 0,
        val supportsPartialCompletion: Boolean = false,
    )

    /**
     * Primary engine configuration.
     *
     * @property tid Terminal ID.
     * @property mid Merchant ID.
     * @property acquirerName Acquirer name.
     * @property acquirerCode Acquirer code.
     */
    @Serializable
    data class EnginePrimaryConfiguration(
        val tid: String,
        val mid: String,
        val acquirerName: String,
        val acquirerCode: String,
    )

    /**
     * Card scheme information.
     */
    @Serializable
    data class Scheme(
        val id: String,
        val name: String,
        val enabled: Boolean,
    )

    /**
     * Terminal status information.
     *
     * @property safCount Number of offline sales the terminal can handle.
     * @property commsMode Communication mode the terminal is currently using.
     * @property linklyTcpIpInterface Indicates if the terminal is using Linkly TCP/IP interface.
     * @property linklyIntegrated Indicates if the terminal is integrated with Linkly.
     * @property linklyIntegratedAsTcp Indicates if the terminal is integrated with Linkly as TCP.
     * @property linklyIntegratedAsComPort Indicates if the terminal is integrated with Linkly as COM port/Serial.
     * @property mposListenPort Port number for MPOS listening. (0 = not listening)
     * @property mposListenWebSocket Indicates if MPOS is listening & accepts WebSocket.
     * @property mposListenRest Indicates if MPOS is listening & accepts REST.
     */
    @Serializable
    data class TerminalStatus(
        val safCount: Int,
        val commsMode: String,
        val linklyTcpIpInterface: Boolean = false,
        val linklyIntegrated: Boolean = false,
        val linklyIntegratedAsTcp: Boolean = false,
        val linklyIntegratedAsComPort: Boolean = false,
        val mposListenPort: Int,
        val mposListenWebSocket: Boolean = false,
        val mposListenRest: Boolean = false,
        val mposCloudEnabled: Boolean = false,
        val mposCloudConnected: Boolean = false,
        val mposCloudPairingMode: Boolean = false,
        val mposCloudPosPairedCount: Int,
        val usingRNDIS: Boolean = false,
        val usingSerialVPN: Boolean = false,
        val usingWifi: Boolean? = null,
        val usingEthernet: Boolean? = null,
        val retailerName: String,
        val retailerAddress: String,
        val maxCashout: Int? = null,
        val maxRefund: Int? = null,
        val maxSaleCents: Int? = null,
        val cpatVersion: String? = null,
        val offlineMax: Int? = null,
        val offlineDebitMax: Int? = null,
        val offlineCreditMax: Int? = null,
        val standaloneEnabled: Boolean = false,
        val bricked: Boolean = false,
    )

    /**
     * Hardware information.
     *
     * @property physicalKeypad Indicates if device has physical keypad.
     * @property manufacturer Device manufacturer.
     * @property model Device model.
     * @property serialNumber Device serial number.
     * @property payAppVersion Pay app version.
     * @property secAppVersion Security app version.
     * @property posAppVersion POS app version.
     * @property otherApps CSV list of other applications and their versions.
     * @property printer Indicates if device has built-in printer.
     * @property ethernet Indicates if device has ethernet.
     * @property wifi Indicates if device has wifi.
     * @property barcodeScanner Indicates if device has barcode scanner.
     * @property osType OS type. Possible values: 'android', 'legacy'.
     * @property osVersion OS version.
     * @property firmwareBuildDate OS/firmware build date.
     * @property firmwareVersion OS/firmware version.
     */
    @Serializable
    data class Hardware(
        val physicalKeypad: Boolean = false,
        val manufacturer: String,
        val model: String,
        val serialNumber: String,
        val payAppVersion: String,
        val secAppVersion: String,
        val posAppVersion: String,
        val otherApps: String? = null,
        val printer: Boolean = false,
        val ethernet: Boolean? = null,
        val wifi: Boolean? = null,
        val barcodeScanner: Boolean? = null,
        val osType: String,
        val osVersion: String,
        val firmwareBuildDate: String,
        val firmwareVersion: String,
    )
}
