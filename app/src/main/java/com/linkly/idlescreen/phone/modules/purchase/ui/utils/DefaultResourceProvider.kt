package com.linkly.idlescreen.phone.modules.purchase.ui.utils

import android.content.Context
import androidx.annotation.PluralsRes
import androidx.annotation.StringRes

class DefaultResourceProvider(
    private val context: Context,
) : AppResourceProvider {
    override fun getString(
        @StringRes resId: Int,
    ): String = context.getString(resId)

    override fun getString(
        resId: Int,
        vararg formatArgs: Any,
    ): String = context.getString(resId, *formatArgs)

    override fun getQuantityString(
        @PluralsRes resId: Int,
        quantity: Int,
    ): String = context.resources.getQuantityString(resId, quantity)
}
