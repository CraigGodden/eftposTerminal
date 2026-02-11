package com.linkly.companion.api.common

import android.annotation.SuppressLint
import kotlinx.serialization.Serializable

/**
 * Defines the POS doing the sale.
 *
 * @property accreditationId A POS identifier issued by Linkly when the POS is accredited.
 * @property vendorName Name of the POS vendor.
 * @property version Version of the POS.
 * @property storeName Name of store this sale originates in.
 * @property laneId ID of lane.
 * @property location Location of this POS within the store. Eg "Cafe".
 * @property osType 0 = Android, 1 = Windows, 2 = Linux, 3 = iOS, 4 = proprietary.
 * @property osName Eg "Windows 11", "iOS 17".
 * @property operatorName Name of the operator doing the sale.
 * @property operatorId ID of the operator doing the sale.
 * @property originator Object added by the terminal to identify the origin of the request.
 */
@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class POS(
    val accreditationId: String = "",
    val vendorName: String = "",
    val version: String = "",
    val storeName: String? = null,
    val laneId: Int? = null,
    val location: String? = null,
    val osType: Int? = null,
    val osName: String? = null,
    val operatorName: String? = null,
    val operatorId: Int? = null,
    var originator: Originator? = null,
) {
    /**
     * Identifies the origin of the request.
     *
     * This is an internal object that is added by the companaion library. Will never be populated by the pos.
     *
     * @property comms Communication method. @see [CommsType] for possible values.
     * @property interfaceType Interface type. @see [InterfaceType] for possible values.
     * @property offDevice True if the request is from an off-device POS (e.g. a mobile POS).
     */
    @Serializable
    data class Originator(
        val comms: String = "",
        val interfaceType: String = "",
        val offDevice: Boolean = false,
    )
}

object InterfaceType {
    const val TCP_POS = "tcp_pos"
    const val SERIAL_POS = "serial_pos"
    const val MPOS1 = "mpos1"
    const val MPOS2 = "mpos2"
}

object CommsType {
    const val ANDROID = "android"
    const val TCP_SOCKET = "tcp_socket"
    const val TCP_SERVER = "tcp_server"
    const val REST = "rest"
    const val WEBSOCKET = "web_socket"
    const val WEBSOCKET_CLIENT = "web_socket_client"
}
