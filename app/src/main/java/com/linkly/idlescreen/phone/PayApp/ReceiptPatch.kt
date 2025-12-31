package com.linkly.idlescreen.phone.PayApp

enum class ReceiptFontSize { SMALL, MEDIUM, LARGE }
enum class ReceiptAlign { LEFT, CENTER, RIGHT }

sealed class ReceiptContent {
    data class Text(val value: String) : ReceiptContent()
    data class File(val path: String) : ReceiptContent()
}

data class ReceiptLine(
    val content: ReceiptContent,
    val fontSize: ReceiptFontSize = ReceiptFontSize.MEDIUM,
    val bold: Boolean = false,
    val align: ReceiptAlign = ReceiptAlign.LEFT,
    val invert: Boolean = false,
    val underline: Boolean = false,
    val lineSpacingAfter: Int = 0
)

/*
---- Helpers to create ReceiptLine instances ----
Example:
 val newFooter = listOf(
            blankReceiptLink(),
            ReceiptLine(ReceiptContent.Text("LINE1"), fontSize = ReceiptFontSize.SMALL)
            )
* */
fun rText(
    text: String,
    fontSize: ReceiptFontSize = ReceiptFontSize.MEDIUM,
    bold: Boolean = false,
    align: ReceiptAlign = ReceiptAlign.LEFT
) = ReceiptLine(ReceiptContent.Text(text), fontSize, bold, align)

fun rFile(path: String, align: ReceiptAlign = ReceiptAlign.CENTER) =
    ReceiptLine(ReceiptContent.File(path), align = align)

// Convenience blank-line helper
fun blankReceiptLink(): ReceiptLine = ReceiptLine(ReceiptContent.Text(""))

/**
 * Single patch instance used by the print routine.
 * The print routine just checks:
 * - "should I remove/hide?"
 * - "do I have replacement lines?"
 * - "do I have additive lines to print before/after?"
 */
class ReceiptPatch {

    // ----- Header -----
    private val _beforeHeaderMerchant = mutableListOf<ReceiptLine>()
    private var _removeHeaderMerchantLines: Boolean = false
    private val _afterHeaderMerchant = mutableListOf<ReceiptLine>()

    // ----- Body -----
    private var _hideBody: Boolean = false
    private var _replaceBody: List<ReceiptLine>? = null

    private var _replaceCardData: List<ReceiptLine>? = null
    private var _replaceAmounts: List<ReceiptLine>? = null
    private var _replaceResult: List<ReceiptLine>? = null

    // ----- Footer -----
    private val _beforeFooter = mutableListOf<ReceiptLine>()
    private var _removeFooter: Boolean = false
    private val _afterFooter = mutableListOf<ReceiptLine>()

    // =========================
    // Fluent “write” API
    // =========================

    // Header
    fun addBeforeHeaderMerchant(vararg lines: ReceiptLine) = apply { _beforeHeaderMerchant.addAll(lines) }
    fun addBeforeHeaderMerchant(lines: List<ReceiptLine>) = apply { _beforeHeaderMerchant.addAll(lines) }

    fun removeHeaderMerchantLines() = apply { _removeHeaderMerchantLines = true }

    fun addAfterHeaderMerchant(vararg lines: ReceiptLine) = apply { _afterHeaderMerchant.addAll(lines) }
    fun addAfterHeaderMerchant(lines: List<ReceiptLine>) = apply { _afterHeaderMerchant.addAll(lines) }

    // Body
    fun hideBody() = apply { _hideBody = true }

    fun replaceBody(lines: List<ReceiptLine>) = apply {
        _hideBody = false
        _replaceBody = lines
    }

    fun replaceCardData(lines: List<ReceiptLine>) = apply { _replaceCardData = lines }
    fun replaceAmounts(lines: List<ReceiptLine>) = apply { _replaceAmounts = lines }
    fun replaceResult(lines: List<ReceiptLine>) = apply { _replaceResult = lines }

    // Footer
    fun addBeforeFooter(vararg lines: ReceiptLine) = apply { _beforeFooter.addAll(lines) }
    fun addBeforeFooter(lines: List<ReceiptLine>) = apply { _beforeFooter.addAll(lines) }

    fun removeFooter() = apply { _removeFooter = true }

    fun addAfterFooter(vararg lines: ReceiptLine) = apply { _afterFooter.addAll(lines) }
    fun addAfterFooter(lines: List<ReceiptLine>) = apply { _afterFooter.addAll(lines) }

    // =========================
    // “Read” API (what printer calls)
    // =========================

    // Header queries
    fun beforeHeaderMerchant(): List<ReceiptLine> = _beforeHeaderMerchant
    fun shouldRemoveHeaderMerchantLines(): Boolean = _removeHeaderMerchantLines
    fun afterHeaderMerchant(): List<ReceiptLine> = _afterHeaderMerchant

    // Body queries
    fun shouldHideBody(): Boolean = _hideBody
    fun replaceBodyOrNull(): List<ReceiptLine>? = _replaceBody

    fun replaceCardDataOrNull(): List<ReceiptLine>? = _replaceCardData
    fun replaceAmountsOrNull(): List<ReceiptLine>? = _replaceAmounts
    fun replaceResultOrNull(): List<ReceiptLine>? = _replaceResult

    // Footer queries
    fun beforeFooter(): List<ReceiptLine> = _beforeFooter
    fun shouldRemoveFooter(): Boolean = _removeFooter
    fun afterFooter(): List<ReceiptLine> = _afterFooter

    // Convenience
    fun hasAnyChanges(): Boolean =
        _beforeHeaderMerchant.isNotEmpty() ||
                _removeHeaderMerchantLines ||
                _afterHeaderMerchant.isNotEmpty() ||
                _hideBody ||
                _replaceBody != null ||
                _replaceCardData != null ||
                _replaceAmounts != null ||
                _replaceResult != null ||
                _beforeFooter.isNotEmpty() ||
                _removeFooter ||
                _afterFooter.isNotEmpty()
}