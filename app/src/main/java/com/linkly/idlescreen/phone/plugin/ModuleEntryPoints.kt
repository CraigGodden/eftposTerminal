package com.linkly.idlescreen.phone.plugin

import androidx.annotation.Keep

/**
 * Enum class representing the various entry points for plugins in the system.
 */
@Keep
enum class ModuleEntryPoints {

    //------------- Payment app Entry Points --------------
    /** Called after initialisation of the payment app but before going to idle. */
    OnPowerUp,

    OnSystemReady,

    OnNewConfiguration,  /* every module gets this when new config from TMS  */
    OnAfterNewConfiguration,


    /** Called when the system is idle. */
  //  OnIdle,


    // --------------- Transaction Entry Points ---------------
    // The terminal has accepted the "transaction" and is processing it.
    /** Called when a transaction is started but before anything has been checked. */
    OnTxn,
    /** Called at the start of a transaction after initial initialisation/prechecks. */
    OnTxnStart,


    OnGetCard,
    OnCardRead,
    OnFinancialCardRead,
    OnAccountSelect,
    OnAccountSelected,
    OnPinEntry,
    OnPinEntered,
    OnHostMessageSend,
    OnHostMessageResponse,
    OnProcessing,
    OnPrint,
    OnPrinted,
    /** Called before the transaction is send to external payment */
    //OnTxnResponse,
    /** Called when a transaction is completed but before going to idle. (Still displaying screen) */


    // Modules get the request in TransRec format
    OnPosResponse,

    // Modules get the final Mpos2 format
    OnMpos2Response,

    OnCancelled,
    OnTxnComplete,

    OnTxnRatingEnd,
    OnAppReturn,
    OnIdleCardRead,

    //-------------- Comms Events
    OnClientConnect,
    OnClientDisconnect,

    OnGetTokenList,
    OnBasketData,

    OnLaunchedScreen,
    //OnAmountChanged,
    // --------------- POS Comms Entry Points ---------------
    // The terminal COULD be busy or not.
    /** Called when a POS message is received inbound. */
   // OnPosMessageRequest,



    // --------------- Health Server Points ---------------
    OnHealthMessageBuild,
    OnHealthMessageResponse,

    OnActionClicked

}