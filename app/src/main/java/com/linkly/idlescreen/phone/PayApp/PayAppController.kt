package com.linkly.idlescreen.phone.PayApp

import android.util.Log
import androidx.compose.runtime.Composable
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

sealed class PayUiRequest {
    object None : PayUiRequest()
    data class Show(val reason: String? = null) : PayUiRequest()   // simplest first step
}

class PayAppController( private val appScope: CoroutineScope) {
    private val _uiRequest = MutableStateFlow<PayUiRequest>(PayUiRequest.None)
    val uiRequest: StateFlow<PayUiRequest> = _uiRequest

    private val _transRec = MutableStateFlow<TransRec?>(null)
    val transRec: StateFlow<TransRec?> = _transRec

    private var tickerJob = appScope.launch {
        while (isActive) {
            delay(5_000)
            Log.d("PayAppController", "Tick")
        }
    }


    fun startPowerUp(transRec: TransRec) {
        _transRec.value = transRec
        _uiRequest.value = PayUiRequest.Show("POWER_UP")
    }

    fun startSale(transRec: TransRec, reason: String? = null) {
        _transRec.value = transRec
        _uiRequest.value = PayUiRequest.Show(reason)
    }

    fun finish() {
        _uiRequest.value = PayUiRequest.None
        _transRec.value = null
    }

    fun cancel() {
        finish()
    }
}

