package com.linkly.idlescreen.phone.PayApp.plugin

import androidx.annotation.Keep

/**
 * Enum class representing the various entry points for plugins in the system.
 */
@Keep
enum class PluginEntryPoints {

    //------------- Payment app Entry Points --------------
    /** Called after initialisation of the payment app but before going to idle. */
    OnPowerUp,
    OnNewConfiguration,  /* every module gets this when new config from TMS  */
    /** Called when the system is idle. */
    OnIdle,

    OnInternationalCardRead,
    OnCardRead,
    // --------------- Transaction Entry Points ---------------
    // The terminal has accepted the "transaction" and is processing it.
    /** Called when a transaction is started but before anything has been checked. */
    OnTxn,
    /** Called at the start of a transaction after initial initialisation/prechecks. */
    OnTxnStart,
    /** Called before the transaction is send to external payment */
    OnTxnResponse,
    /** Called when a transaction is completed but before going to idle. (Still displaying screen) */
    OnTxnComplete,

    OnGetCard,
    OnSelectAccount,
    OnPinEntry,
    OnProcessing,
    OnPrePrint,
    OnAfterPrint,
    // --------------- TMS Entry Points ---------------
    // Apart of the "acquirer level" irrelevant of the current transaction state.
    /** Called when TMS logon completes. */
    OnTmsLogonResponse,




    // --------------- POS Comms Entry Points ---------------
    // The terminal COULD be busy or not.
    /** Called when a POS message is received inbound. */
    OnPosMessageRequest,
    /** Called when a POS message is sent outbound. */
    OnPosMessageResponse,

    OnCloudV1Disconnect,
    OnEftClientDisconnect,

    // --------------- Health Server Points ---------------
    OnHealthMessageBuild,
    OnHealthMessageResponse
}