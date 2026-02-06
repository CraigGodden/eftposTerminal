package com.linkly.idlescreen.phone.plugin

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.linkly.idlescreen.phone.PayApp.TransRec

/**
 * Convenience base class for PayApp modules that are also engine plugins.
 */
abstract class PayAppBaseModule : BaseModule(), PayAppInterface {

    override val enginePlugin: BaseModule
        get() = this

}
