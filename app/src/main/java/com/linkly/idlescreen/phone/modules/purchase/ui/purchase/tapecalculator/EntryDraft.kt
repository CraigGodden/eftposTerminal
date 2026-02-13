package com.linkly.idlescreen.phone.modules.purchase.ui.purchase.tapecalculator

import com.linkly.idlescreen.phone.modules.purchase.ui.utils.toCurrencyFromCentsGrouped
import com.linkly.idlescreen.phone.modules.purchase.ui.utils.toCurrencyGrouped
import java.math.BigDecimal

/**
 * Represents the "draft" state of a calculator entry while the user is typing.
 *
 * This differs from the strict parser:
 * - It tolerates incomplete inputs like "2500*", "%", or "10" (waiting for %).
 * - It preserves partially typed quantities (e.g. "2500*1") without collapsing.
 * - It provides specific variants so the UI can render something meaningful
 *   even before the input is strictly valid.
 */
sealed interface EntryDraft {
    object Empty : EntryDraft

    data class AmountOnly(
        val cents: Long,
    ) : EntryDraft // "2500"

    data class TermAwaitQty(
        val cents: Long,
    ) : EntryDraft // "2500*"

    data class TermPartialQty(
        val cents: Long,
        val qtyText: String,
    ) : EntryDraft // "2500*1" (maybe more coming)

    data class TermComplete(
        val cents: Long,
        val qty: BigDecimal,
    ) : EntryDraft // "2500*12"

    data class PercentAwaitNumber(
        val prefixStyle: Boolean,
    ) : EntryDraft // "%"

    data class PercentPartial(
        val numberText: String,
        val prefixStyle: Boolean,
    ) : EntryDraft // "%1" or "10"

    data class PercentComplete(
        val percent: BigDecimal,
    ) : EntryDraft // "%10" or "10%"

    data class DraftError(
        val message: String,
    ) : EntryDraft
}

/**
 * Parses a raw string into a tolerant [EntryDraft].
 *
 * Unlike the strict parser:
 * - It never throws on incomplete input.
 * - Returns specific "await" or "partial" states so the UI
 *   can provide immediate feedback as the user types.
 *
 * @param raw The raw entry string typed by the user.
 * @return An [EntryDraft] representing the best-effort parse of the input.
 */

fun parseEntryDraft(raw: String): EntryDraft {
    if (raw.isBlank()) return EntryDraft.Empty
    val toks =
        try {
            lexEntry(raw)
        } catch (e: Exception) {
            return EntryDraft.DraftError(e.message ?: "Invalid input")
        }
    var i = 0

    fun la() = toks.getOrNull(i)

    fun eat(): Tok = toks[i++]

    // Try term: Amount [* Quantity?]
    if (la() is Tok.NUMBER) {
        val amountTok = eat() as Tok.NUMBER
        val cents =
            amountTok.lexeme.toLongOrNull()
                ?: return EntryDraft.DraftError("Amount must be integer cents")
        return when (la()) {
            is Tok.STAR -> {
                eat()
                when (val t = la()) {
                    null -> EntryDraft.TermAwaitQty(cents) // "2500*"
                    is Tok.NUMBER -> {
                        val qtyTxt = t.lexeme
                        i++
                        val qty = qtyTxt.toBigDecimalOrNull()
                        if (qty != null) {
                            EntryDraft.TermComplete(cents, qty)
                        } else {
                            EntryDraft.TermPartialQty(cents, qtyTxt)
                        }
                    }
                    else -> EntryDraft.TermAwaitQty(cents)
                }
            }
            else -> EntryDraft.AmountOnly(cents) // "2500"
        }
    }

    // Percent: %N  or  N%
    return when (la()) {
        is Tok.PCT -> {
            eat()
            when (val t = la()) {
                null -> EntryDraft.PercentAwaitNumber(prefixStyle = true)
                is Tok.NUMBER -> {
                    val txt = t.lexeme
                    i++
                    val bd = txt.toBigDecimalOrNull()
                    if (bd != null) EntryDraft.PercentComplete(bd) else EntryDraft.PercentPartial(txt, true)
                }
                else -> EntryDraft.PercentAwaitNumber(prefixStyle = true)
            }
        }
        is Tok.NUMBER -> {
            val txt = (eat() as Tok.NUMBER).lexeme
            when (la()) {
                null -> EntryDraft.PercentPartial(txt, prefixStyle = false) // "10" (waiting for %)
                is Tok.PCT -> {
                    eat()
                    val bd = txt.toBigDecimalOrNull()
                    if (bd != null) EntryDraft.PercentComplete(bd) else EntryDraft.PercentPartial(txt, false)
                }
                else -> EntryDraft.DraftError("Unexpected token after number")
            }
        }
        else -> EntryDraft.DraftError("Enter amount, amount*qty, or percent")
    }
}

/**
 * Formats a tolerant [EntryDraft] into a user-friendly string for live display.
 *
 * - Always renders amounts as dollars with 2 decimal places.
 * - Shows `*` if the user has typed it, even if no quantity yet.
 * - Shows partial quantities as-is, without validation.
 * - Shows percent either as "%", "%1", "10", or "10%" depending on what’s typed.
 * - Does not collapse "$25.00 * 1" back to "$25.00" – keeps exactly what user typed.
 *
 * @param d The draft entry to render.
 * @return A formatted string suitable for showing in the calculator display.
 */

fun formatEntryLiveDraft(d: EntryDraft): String =
    when (d) {
        EntryDraft.Empty -> BigDecimal.ZERO.toCurrencyFromCentsGrouped()

        is EntryDraft.AmountOnly ->
            (BigDecimal.valueOf(d.cents, 2)).toCurrencyGrouped()

        is EntryDraft.TermAwaitQty ->
            (BigDecimal.valueOf(d.cents, 2)).toCurrencyGrouped() + " * "

        is EntryDraft.TermPartialQty ->
            (BigDecimal.valueOf(d.cents, 2)).toCurrencyGrouped() + " * " + d.qtyText

        is EntryDraft.TermComplete ->
            (BigDecimal.valueOf(d.cents, 2)).toCurrencyGrouped() + " * " +
                d.qty.stripTrailingZeros().toPlainString()

        is EntryDraft.PercentAwaitNumber -> "%"
        is EntryDraft.PercentPartial -> if (d.prefixStyle) (d.numberText + "%") else d.numberText
        is EntryDraft.PercentComplete -> d.percent.stripTrailingZeros().toPlainString() + "%"
        is EntryDraft.DraftError -> ""
    }
