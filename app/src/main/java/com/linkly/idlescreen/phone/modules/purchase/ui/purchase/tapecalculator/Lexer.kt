package com.linkly.idlescreen.phone.modules.purchase.ui.purchase.tapecalculator

import kotlin.collections.plusAssign

/**
 * Lexical analyzer for calculator entry strings.
 *
 * Converts a raw input string (as typed by the user) into a sequence of [Tok] tokens.
 *
 * Supported tokens:
 * - [Tok.NUMBER] for integers or decimals (e.g. `"2500"`, `"25.50"`).
 * - [Tok.STAR] for multiplication (`*`).
 * - [Tok.PCT] for percentage (`%`).
 *
 * Tolerated characters (ignored for convenience / UX):
 * - Whitespace (`' '`, `'\t'`).
 * - Currency or formatting symbols (`$`, `,`).
 *
 * Any unexpected character will throw a [LexException].
 *
 * @param input the raw string entered by the user.
 * @return a list of tokens representing the parsed input.
 * @throws LexException if an invalid character or malformed number is found.
 *
 * ### Examples
 * ```
 * lexEntry("2500*3")   // [NUMBER("2500"), STAR, NUMBER("3")]
 * lexEntry("$25.00")   // [NUMBER("25.00")]   ('$' ignored)
 * lexEntry("10%")      // [NUMBER("10"), PCT]
 * ```
 */
fun lexEntry(input: String): List<Tok> {
    val out = mutableListOf<Tok>() // output token list
    var i = 0 // current character index

    fun isDigit(c: Char) = c in '0'..'9'

    while (i < input.length) {
        when (val c = input[i]) {
            // Ignore whitespace
            ' ', '\t' -> i++

            // Ignore UX/formatting characters
            '$', ',' -> i++

            // Multiplication operator
            '*' -> {
                out += Tok.STAR
                i++
            }

            // Percent operator
            '%' -> {
                out  += Tok.PCT
                i++
            }

            else -> {
                if (isDigit(c)) {
                    // Parse a number literal
                    val start = i
                    while (i < input.length && input[i].isDigit()) i++

                    // Optional fractional part
                    if (i < input.length && input[i] == '.') {
                        val dot = i++
                        var any = false
                        while (i < input.length && input[i].isDigit()) {
                            any = true
                            i++
                        }
                        if (!any) throw LexException("Expected digits after '.' at pos $dot")
                    }

                    // Slice substring for number
                    out += Tok.NUMBER(input.substring(start, i))
                } else {
                    throw LexException("Unexpected char '$c' at pos $i")
                }
            }
        }
    }
    return out
}
