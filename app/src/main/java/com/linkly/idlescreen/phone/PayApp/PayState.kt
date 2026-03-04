package com.linkly.idlescreen.phone.PayApp

// Shared PayApp state machine enums so they can be referenced across files.

enum class PayState {
  //  POWER_UP,
    START,
    GET_CARD,
    AFTER_CARD_READ,
    GET_ACCOUNT,
    GET_PIN,
    PROCESSING,
    PRINTING,
    AFTER_PRINT,
    POS_RESPONSE,
    CANCELLED,
    END
}

enum class NextStateResult {
    NEXT,
    STATE
}
