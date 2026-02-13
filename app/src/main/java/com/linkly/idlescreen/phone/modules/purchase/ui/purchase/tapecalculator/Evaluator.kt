package com.linkly.idlescreen.phone.modules.purchase.ui.purchase.tapecalculator

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

/**
 * Global math context used for calculations.
 *
 * - Precision: 34 digits (high precision, similar to DECIMAL128).
 * - Rounding: HALF_UP (schoolbook rounding).
 */
private val MC = MathContext(34, RoundingMode.HALF_UP)

/**
 * Applies a parsed [Entry] (either a [MoneyTerm] or [PercentAdj]) to the current [total].
 *
 * This is the final evaluation step of one calculator line:
 * - For [MoneyTerm]: converts the cents to a [BigDecimal] in dollars, multiplies by the quantity,
 *   and adds/subtracts that value to/from the total.
 * - For [PercentAdj]: calculates the adjustment as (total * percent/100), then adds/subtracts
 *   that adjustment to/from the total.
 *
 * @param total the current running total before applying this entry.
 * @param sign whether to apply this entry as a `+` or a `-`.
 * @param entry the parsed [Entry] (either a [MoneyTerm] or a [PercentAdj]).
 * @return the new total after applying this entry with the specified sign.
 *
 * @throws ArithmeticException if arithmetic overflows given the [MC] settings.
 *
 * ### Examples
 * ```
 * // Total = $0.00
 * applyEntryToTotal(0, PLUS, MoneyTerm(2500, 3)) = $75.00   // $25.00 * 3
 * applyEntryToTotal(75, MINUS, PercentAdj(10)) = $67.50     // subtract 10% of 75
 * ```
 */
fun applyEntryToTotal(
    total: BigDecimal,
    sign: PendingSign,
    entry: Entry,
): BigDecimal =
    when (entry) {
        is MoneyTerm -> {
            // Convert cents to BigDecimal, multiply by quantity
            val value: BigDecimal = BigDecimal(entry.cents).multiply(entry.qty, MC)
            if (sign == PendingSign.PLUS) total.plus(value) else total.minus(value)
        }
        is PercentAdj -> {
            // Calculate adjustment: total * (percent / 100)
            val adjCents = (total.multiply(entry.percent, MC).divide(BigDecimal(100), 0, RoundingMode.HALF_UP))
            if (sign == PendingSign.PLUS) total + adjCents else total - adjCents
        }
    }
