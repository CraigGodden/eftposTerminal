package com.linkly.idlescreen.phone.PayApp

public class TransRec {

    var currentState: PayState = PayState.START

    // Optional hint from plugins: if non-null after an event, PayAppScreen may
    // choose to transition to this state instead of the default next state.
    var requestedNextState: PayState? = null

    // New: record which card type was selected on the GetCard screen
    var cardType: String? = null

    var approved: Boolean = false
        private set
    var cancelled: Boolean = false
        private set
    var declined: Boolean = false
        private set

    // Core amount holder for the transaction.
    // TAmounts.amount is the single source of truth for the base sale amount.
    val tamounts: TAmounts = TAmounts()

    var currentEngine: String = ""
    val posOriginator = ""

    var receiptPatch: ReceiptPatch = ReceiptPatch()


    // Basic sale fields (can be extended later as needed)

    var cardPanMasked: String? = null
    var accountType: String? = null
    var authCode: String? = null

    fun markApproved(authCode: String? = null) {
        approved = true
        cancelled = false
        declined = false
        this.authCode = authCode
    }

    fun markCancelled() {
        approved = false
        cancelled = true
        declined = false
    }

    fun markDeclined() {
        approved = false
        cancelled = false
        declined = true
    }

}