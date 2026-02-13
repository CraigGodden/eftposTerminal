package com.linkly.idlescreen.phone.modules.purchase.ui.purchase.tapecalculator

import java.math.BigDecimal

sealed interface Entry

data class MoneyTerm(
    val cents: Long,
    val qty: BigDecimal,
) : Entry

data class PercentAdj(
    val percent: BigDecimal,
) : Entry

enum class PendingSign { PLUS, MINUS }

sealed class Tok {
    data class NUMBER(
        val lexeme: String,
    ) : Tok() // digits with optional '.'

    object STAR : Tok() // *

    object PCT : Tok() // %
}

class LexException(
    msg: String,
) : RuntimeException(msg)
