package com.linkly.idlescreen.phone.plugin

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.linkly.idlescreen.phone.PayApp.TransRec

/**
 * Base interface for modules that participate in the PayApp transaction flow.
 */
interface PayAppInterface {

    /** Optional engine-level plugin backing this module, if any. */
    val enginePlugin: BaseModule?
        get() = null

}

