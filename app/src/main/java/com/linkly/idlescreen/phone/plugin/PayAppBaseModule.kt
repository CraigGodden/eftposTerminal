package com.linkly.idlescreen.phone.plugin

/**
 * Convenience base class for PayApp modules that are also engine plugins.
 */
abstract class PayAppBaseModule : BaseModule(), PayAppInterface {

    override val enginePlugin: BaseModule
        get() = this

}
