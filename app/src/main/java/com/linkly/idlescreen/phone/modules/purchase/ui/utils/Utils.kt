package com.linkly.idlescreen.phone.modules.purchase.ui.utils

import androidx.compose.ui.graphics.Color
import java.math.BigDecimal
import java.math.RoundingMode
import java.security.MessageDigest
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.experimental.and
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement

/**
 * Generates a random alphanumeric string of the specified [length].
 *
 * The generated string is composed of:
 * - Uppercase English letters (`A-Z`)
 * - Lowercase English letters (`a-z`)
 * - Digits (`0-9`)
 *
 * @param length The desired length of the generated string. Must be non-negative.
 * @return A randomly generated string of [length] characters.
 *
 * Example usage:
 * ```
 * val randomId = getRandomString(8)
 * println(randomId) // e.g., "aZ3kLm8P"
 * ```
 *
 * Note: This method uses Kotlin's [random] extension on [Iterable], which
 * is not cryptographically secure. For secure random strings, use `SecureRandom`.
 */
fun getRandomString(length: Int): String {
    val charPool: List<Char> = ('A'..'Z') + ('a'..'z') + ('0'..'9')
    return (1..length)
        .map { charPool.random() }
        .joinToString("")
}

inline fun waitOrThrow(
    exceptionToThrow: Exception = IllegalStateException("Messenger connection timeout"),
    block: () -> Boolean,
) {
    if (!block()) throw exceptionToThrow
}

fun parseHexColorFlexible(hex: String): Color? =
    runCatching {
        val raw = hex.trim().removePrefix("#")
        val argb: Int =
            when (raw.length) {
                6 -> {
                    // RRGGBB -> AARRGGBB (opaque)
                    val r = raw.substring(0, 2).toInt(16)
                    val g = raw.substring(2, 4).toInt(16)
                    val b = raw.substring(4, 6).toInt(16)
                    (0xFF shl 24) or (r shl 16) or (g shl 8) or b
                }
                8 -> {
                    // RRGGBBAA (your overlay/scrim) -> AARRGGBB
                    val r = raw.substring(0, 2).toInt(16)
                    val g = raw.substring(2, 4).toInt(16)
                    val b = raw.substring(4, 6).toInt(16)
                    val a = raw.substring(6, 8).toInt(16)
                    (a shl 24) or (r shl 16) or (g shl 8) or b
                }
                else -> error("Unsupported hex length: ${raw.length}")
            }
        Color(argb) // <-- ARGB Int constructor
    }.getOrNull()

fun String?.asColorOr(default: Color): Color = this?.let(::parseHexColorFlexible) ?: default

/** Canonicalize JSON so insignificant whitespace/key order differences don't change the checksum. */
fun canonicalizeJson(
    json: Json,
    raw: String,
): String =
    runCatching {
        val element: JsonElement = json.parseToJsonElement(raw)
        // Re-encode with stable settings (no pretty print)
        json.encodeToString(JsonElement.serializer(), element)
    }.getOrElse { raw } // fallback: use raw if parsing fails

fun canonicalizeUsingJsonObject(
    json: Json,
    element: JsonElement,
): String = json.encodeToString(JsonElement.serializer(), element)

/** SHA-256 checksum as lowercase hex. */
fun sha256Hex(bytes: ByteArray): String {
    val md = MessageDigest.getInstance("SHA-256")
    val digest = md.digest(bytes)
    val sb = StringBuilder(digest.size * 2)
    for (b in digest) {
        val i = (b and 0xFF.toByte()).toInt()
        if (i < 0x10) sb.append('0')
        sb.append(i.toString(16))
    }
    return sb.toString()
}


/**
 * Returns a debounced, navigation-aware Back click handler for custom back buttons.
 *
 * What it does:
 * - Prevents double-tap/back-spam by ignoring clicks while a previous back
 *   navigation is "in flight". The guard automatically resets when the
 *   destination actually changes (via OnDestinationChangedListener).
 * - Performs a safe back action: attempts a single `popBackStack()`, and if
 *   there is nothing to pop (at the effective root), navigates to Home using
 *   `navigateToHomeScreen()` to avoid leaving the NavHost blank.
 *
 * Why use this:
 * - Users may double-tap custom back button. Without a guard, you might
 *   pop twice and see a white screen at the root screen.
 * - This handler coalesces rapid taps based on *real navigation completion*,
 *   not a fixed time delay.
 *
 * @param navController The [NavController] that drives your NavHost.
 * @return A lambda suitable for `onClick` of your custom back button.
 *
 * Usage:
 * ```
 * val onSafeBack = rememberSafeBackClick(navController)
 * IconButton(onClick = onSafeBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) }
 * ```
 *
 * Notes:
 * - Requires a `navigateToHomeScreen()` helper that returns to your Home
 *   destination without clearing the graph start (singleTop + popUpTo(start, inclusive=false)).
 * - State is saved with `rememberSaveable`, so the "in-flight" guard survives
 *   configuration changes.
 */

/*@Composable
fun rememberSafeBackClick(navController: NavController): () -> Unit {
    var inFlight by rememberSaveable { mutableStateOf(false) }

    // When the destination changes, allow clicks again
    DisposableEffect(navController) {
        val listener =
            NavController.OnDestinationChangedListener { _, _, _ ->
                inFlight = false
            }
        navController.addOnDestinationChangedListener(listener)
        onDispose { navController.removeOnDestinationChangedListener(listener) }
    }

    return onBack@{
        if (inFlight) return@onBack // exits the lambda early
        inFlight = true

        val popped = navController.popBackStack()
        if (!popped) navController.navigateToHomeScreen()
    }
}*/

// Evaluate leniently on commit: treat trailing '*' as '*1' just for parsing
fun normalizeForCommit(raw: String): String =
    if (raw.isNotBlank() && raw.last() == '*' && raw.dropLast(1).all(Char::isDigit)) raw + "1" else raw

fun BigDecimal.toCurrencyFromCents(): String =
    CURRENCY_SYMBOL +
        this
            .movePointLeft(2) // shift 2 places left
            .setScale(2, RoundingMode.HALF_UP) // keep 2 decimals
            .toPlainString()

/** Dollars → "$1,234.56" (rounds to 2dp, grouping on). */
fun BigDecimal.toCurrencyGrouped(): String =
    CURRENCY_SYMBOL + GROUPED_MONEY.format(this.setScale(2, RoundingMode.HALF_UP))

private val moneySymbols = DecimalFormatSymbols.getInstance(Locale.getDefault())
private val GROUPED_MONEY =
    DecimalFormat("#,##0.00", moneySymbols).apply {
        isGroupingUsed = true
    }

// ---- CENTS-IN formatters (value represents cents) ----
fun BigDecimal.toCurrencyFromCentsGrouped(): String =
    CURRENCY_SYMBOL +
        GROUPED_MONEY.format(
            this.movePointLeft(2).setScale(2, RoundingMode.HALF_UP),
        )

/**
 * Checks whether a given numeric string representing cents exceeds allowed limits.
 *
 * This is used to prevent the user from entering unrealistically large monetary amounts
 * during typing or parsing. By default, the maximum length is limited by [MAX_CENTS_DIGITS],
 * which corresponds to 9 digits → up to $9,999,999.99.
 *
 * @param centsStr The raw string of digits representing an amount in **cents** (e.g. "2500").
 * @param digitLimit The maximum number of allowed digits. Defaults to [MAX_CENTS_DIGITS].
 * @return `true` if:
 *   - The string is empty, or
 *   - Contains non-digit characters, or
 *   - Exceeds the maximum number of digits, or
 *   - Converts to a `Long` outside of [MIN_CENTS]..[MAX_CENTS].
 *   Otherwise returns `false`.
 *
 * ### Example
 * ```
 * exceedsAmountLimit("123456789")   // false  ($9,999,999.99)
 * exceedsAmountLimit("1234567890")  // true   (too large)
 * exceedsAmountLimit("abc")         // true   (not numeric)
 * ```
 */
fun exceedsAmountLimit(
    centsStr: String,
    digitLimit: Int = MAX_CENTS_DIGITS,
    amountLimit: Long = MAX_CENTS,
): Boolean {
    if (centsStr.isEmpty() || centsStr.length > digitLimit) return true
    val v = centsStr.toLongOrNull() ?: return true
    return v < MIN_CENTS || v >= amountLimit
}

/**
 * Exception type thrown when a numeric value exceeds a configured domain limit.
 *
 * Typically used when the user enters a value larger than what the app allows,
 * such as an amount exceeding [MAX_CENTS_DIGITS].
 *
 * @param msg A human-readable error message explaining the violated constraint.
 */
class LimitException(
    msg: String,
) : RuntimeException(msg)

/**
 * Parses and validates a cents-based numeric string against the configured limits.
 *
 * If the value is out of range or malformed, a [LimitException] is thrown.
 * Otherwise, the string is safely converted to a `Long` representing **cents**.
 *
 * @param centsLexeme The string representing an amount in cents (e.g. "2500" = $25.00).
 * @return The parsed amount as a `Long` number of cents.
 * @throws LimitException if the value is not numeric or exceeds the maximum allowed digits.
 *
 * ### Example
 * ```
 * parseCentsWithLimit("2500")       // returns 2500
 * parseCentsWithLimit("1234567890") // throws LimitException("Amount out of range (max 9 digits)")
 * ```
 */
fun parseCentsWithLimit(
    centsLexeme: String,
    amountLimit: Long = MAX_CENTS,
): Long {
    if (exceedsAmountLimit(centsStr = centsLexeme, amountLimit = amountLimit)) {
        throw LimitException("Amount out of range (max 9 digits)")
    }
    return centsLexeme.toLong()
}

/**
 * Determines the next potential "amount" string (in cents) if a new digit is appended,
 * but only when the cursor is positioned in the **amount segment** (left of '*').
 *
 * This is used to pre-check whether typing another digit would exceed the amount limit.
 *
 * @param currentEntryRaw The current raw calculator entry, e.g. "2500*3" or "2500".
 * @param digit The numeric digit (0–9) the user is attempting to add.
 * @return The concatenated amount string (e.g. "25005") if the digit is being
 *         appended to the amount segment, or `null` if the cursor is in another
 *         part of the entry (e.g. quantity or percent).
 *
 * ### Example
 * ```
 * nextAmountCentsAfterDigit("2500", 5)    // "25005"
 * nextAmountCentsAfterDigit("2500*3", 5)  // null (we’re after '*')
 * nextAmountCentsAfterDigit("%10", 5)     // null (percent entry)
 * ```
 */
fun nextAmountCentsAfterDigit(
    currentEntryRaw: String,
    digit: Int,
): String? {
    // Ignore percent entries — limit check doesn’t apply there
    if (currentEntryRaw.contains('%')) return null

    // Split expression into [amount, quantity] parts
    val parts = currentEntryRaw.split('*', limit = 2)
    val left = parts[0]

    // Only allow if we are on the amount side and it’s purely digits
    if (left.isEmpty() || left.all(Char::isDigit)) {
        return left + digit
    }

    return null
}
