package com.linkly.idlescreen.phone.PayApp

import android.annotation.SuppressLint
import androidx.room.Ignore
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import kotlinx.serialization.json.Json

@SuppressLint("UnsafeOptInUsageError")
@Serializable
class TAmounts() {

    var amount: Long = 0
    var preAuthedAmount: Long = 0
    var topupAmount: Long = 0
    var cashbackAmount: Long = 0
    var tip: Long = 0
    var surcharge: Long = 0
    var amountUserEntered: String? = null
    var currency: String? = null
    var tipEntered: Boolean = false
    var discountedAmount: Long = 0
    var voucherCode: String = ""

    // New mpos 2 capability values, stateless.
    // Room should ignore these, and JSON should ignore them too.
    @Ignore
    @Transient
    var amountTippable: Long = 0

    @Ignore
    @Transient
    var amountSurchargable: Long = 0

//    constructor(payCfg: PayCfg?) : this() {
//        if (payCfg != null) {
//            currency = String.format(Locale.getDefault(), "%03d", payCfg.currencyNum)
//
//            val overrideAmount = CoreOverrides.get().overrideAmount
//            if (overrideAmount > 0) {
//                amount = overrideAmount
//                amountUserEntered = String.format(Locale.getDefault(), "%d", amount)
//            }
//        }
//    }

    fun getTotalAmount(): Long {
        // special case for topup completions
        if (topupAmount > 0) return topupAmount
        return amount + cashbackAmount + tip + surcharge
    }

    fun getTotalAmountWithoutTip(): Long {
        if (topupAmount > 0) return topupAmount
        return amount + cashbackAmount + surcharge
    }

    fun getBaseAmount(): Long {
        if (topupAmount > 0) return topupAmount
        return amount
    }

    fun getTotalAmountWithoutCashback(): Long {
        if (topupAmount > 0) return topupAmount
        return amount + tip + surcharge
    }

    fun getTotalAmountWithoutSurcharge(): Long {
        if (topupAmount > 0) return topupAmount
        return amount + tip + cashbackAmount
    }

    fun getSurchargeableAmount(): Long {
        // Use case where a pos has defined the surchargable amount rather than calculating it locally.
        if (amountSurchargable > 0) return amountSurchargable
        // surcharge should be calculated on base amount and tip amt only (not cash or existing surcharge)
        return amount + tip
    }

    companion object {
        private val json = Json {
            ignoreUnknownKeys = true
            encodeDefaults = true
            explicitNulls = false
        }

        /**
         * Deep copy using Kotlinx serialization (JSON round-trip)
         */
        fun copy(copyFrom: TAmounts): TAmounts {
            val s = json.encodeToString(serializer(), copyFrom)
            return json.decodeFromString(serializer(), s)
        }

//        fun getAmountCurExMul(currencyNum: Int): Int {
//            val decimals = ISOCountryCodes.getInstance().getDecimalsFrom3Num(currencyNum.toString())
//            return 10.0.pow(decimals.toDouble()).toInt()
//        }
    }
}