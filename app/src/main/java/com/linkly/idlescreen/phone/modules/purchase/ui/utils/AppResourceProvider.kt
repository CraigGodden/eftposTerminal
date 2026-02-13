package com.linkly.idlescreen.phone.modules.purchase.ui.utils

import androidx.annotation.PluralsRes
import androidx.annotation.StringRes

interface AppResourceProvider {
    fun getString(
        @StringRes resId: Int,
    ): String

    fun getString(
        @StringRes resId: Int,
        vararg formatArgs: Any,
    ): String

    fun getQuantityString(
        @PluralsRes resId: Int,
        quantity: Int,
    ): String
}
