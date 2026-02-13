package com.linkly.idlescreen.phone.modules.purchase.ui.purchase.tapecalculator

import com.linkly.idlescreen.phone.modules.purchase.ui.utils.LimitException
import com.linkly.idlescreen.phone.modules.purchase.ui.utils.MAX_CENTS
import com.linkly.idlescreen.phone.modules.purchase.ui.utils.parseCentsWithLimit
import java.math.BigDecimal

class ParseException(
    msg: String,
) : RuntimeException(msg)

/**
 * A strict parser for calculator entries.
 *
 * This parser consumes a token list produced by [lexEntry] and produces
 * a validated [Entry] that can be evaluated against the running total.
 *
 * It differs from the tolerant draft parser in that:
 * - It does not allow incomplete inputs (e.g., "2500*" or "%").
 * - It throws [ParseException] if the syntax is invalid or incomplete.
 *
 * Grammar (simplified):
 *
 * ```
 * Entry       ::= MoneyTerm | PercentAdj
 * MoneyTerm   ::= NUMBER [ "*" NUMBER ]   // amount in cents, optional quantity
 * PercentAdj  ::= "%" NUMBER | NUMBER "%" // percent adjustment
 * ```
 *
 * Examples:
 * - `"2500"` → `MoneyTerm(2500, 1)` (=$25.00 * 1)
 * - `"2500*3"` → `MoneyTerm(2500, 3)` (=$25.00 * 3)
 * - `"%10"` → `PercentAdj(10)` (10% adjustment)
 * - `"10%"` → `PercentAdj(10)` (10% adjustment)
 *
 * @param toks the list of tokens to parse. Typically produced by [lexEntry].
 */
class EntryParser(
    private val toks: List<Tok>,
) {
    /** Current position in the token list. */
    private var i = 0

    /** Lookahead: returns the current token without consuming it, or null if at end. */
    private fun la() = toks.getOrNull(i)

    /** Consume and return the current token. */
    private fun eat(): Tok = toks[i++]

    /**
     * Parses the token list into a validated [Entry].
     *
     * @throws ParseException if the tokens do not match a valid entry pattern.
     * @return the parsed [Entry], either [MoneyTerm] or [PercentAdj].
     */
    fun parseEntry(amountLimit: Long = MAX_CENTS): Entry {
        // Try MoneyTerm first: NUMBER [ "*" NUMBER ]
        if (la() is Tok.NUMBER) {
            val amountTok = eat() as Tok.NUMBER

            val cents =
                try {
                    parseCentsWithLimit(amountTok.lexeme, amountLimit)
                } catch (e: LimitException) {
                    throw ParseException(e.message ?: "Amount out of range")
                }

            if (la() is Tok.STAR) {
                // Found '*', expect a quantity after it
                eat()
                val qtyTok =
                    la() as? Tok.NUMBER
                        ?: throw ParseException("Expected quantity after '*'")
                eat()

                val qty =
                    qtyTok.lexeme.toBigDecimalOrNull()
                        ?: throw ParseException("Invalid quantity")
                return MoneyTerm(cents, qty)
            } else {
                // No '*' → treat as quantity 1
                return MoneyTerm(cents, BigDecimal.ONE)
            }
        }

        // Otherwise, try PercentAdj
        return when (la()) {
            is Tok.PCT -> {
                // Prefix form: %N
                eat()
                val num =
                    (la() as? Tok.NUMBER)?.also { eat() }
                        ?: throw ParseException("Expected number after %")
                val bd =
                    num.lexeme.toBigDecimalOrNull()
                        ?: throw ParseException("Invalid percent")
                PercentAdj(bd)
            }
            is Tok.NUMBER -> {
                // Suffix form: N%
                val num = eat() as Tok.NUMBER
                if (la() !is Tok.PCT) throw ParseException("Expected '%' after number")
                eat()
                val bd =
                    num.lexeme.toBigDecimalOrNull()
                        ?: throw ParseException("Invalid percent")
                PercentAdj(bd)
            }
            else -> {
                throw ParseException("Enter amount or percent")
            }
        }
    }
}
