package com.linkly.companion.api.common

import android.annotation.SuppressLint
import kotlinx.serialization.Serializable

/**
 * Indicates the tokens that this terminal accepts (cloud mode only).
 *
 * @property linklyId ID of the terminal.
 * @property pairingMode True if terminal is paired to one or more POS systems, false if waiting for a POS to connect.
 * @property tokens List of tokens that this terminal accepts. Each token is of the format "XX-token".
 */
@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class TokenObject(
    // val linklyId: String,
    val pairingMode: Boolean,
    val tokens: List<String>,
)
