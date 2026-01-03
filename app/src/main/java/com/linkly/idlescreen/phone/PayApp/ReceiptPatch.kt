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

    // ----- LID section (MID/TID/LID block) -----
    private val _beforeLidSection = mutableListOf<ReceiptLine>()
    private var _removeLidSection: Boolean = false
    private val _afterLidSection = mutableListOf<ReceiptLine>()

    // ----- Body -----
    private var _hideBody: Boolean = false
    private var _replaceBody: List<ReceiptLine>? = null

    private var _replaceCardData: List<ReceiptLine>? = null
    private var _replaceAmounts: List<ReceiptLine>? = null
    private var _replaceResult: List<ReceiptLine>? = null

    // New before/after hooks for card and result sections
    private val _beforeCardSection = mutableListOf<ReceiptLine>()
    private val _afterCardSection = mutableListOf<ReceiptLine>()

    private val _beforeResultSection = mutableListOf<ReceiptLine>()
    private val _afterResultSection = mutableListOf<ReceiptLine>()

    // ----- Footer -----
    private val _beforeFooter = mutableListOf<ReceiptLine>()
    private var _removeFooter: Boolean = false
    private val _afterFooter = mutableListOf<ReceiptLine>()

    /**
     * Reset this patch back to its default empty state, equivalent to a
     * freshly-constructed ReceiptPatch.
     */
    fun reset() {
        _beforeHeaderMerchant.clear()
        _removeHeaderMerchantLines = false
        _afterHeaderMerchant.clear()

        _beforeLidSection.clear()
        _removeLidSection = false
        _afterLidSection.clear()

        _hideBody = false
        _replaceBody = null

        _replaceCardData = null
        _replaceAmounts = null
        _replaceResult = null

        _beforeCardSection.clear()
        _afterCardSection.clear()

        _beforeResultSection.clear()
        _afterResultSection.clear()

        _beforeFooter.clear()
        _removeFooter = false
        _afterFooter.clear()
    }

    // =========================
    // Fluent “write” API
    // =========================

    // Header
    fun addBeforeHeaderMerchant(vararg lines: ReceiptLine) = apply { _beforeHeaderMerchant.addAll(lines) }
    fun addBeforeHeaderMerchant(lines: List<ReceiptLine>) = apply { _beforeHeaderMerchant.addAll(lines) }

    fun removeHeaderMerchantLines() = apply { _removeHeaderMerchantLines = true }

    fun addAfterHeaderMerchant(vararg lines: ReceiptLine) = apply { _afterHeaderMerchant.addAll(lines) }
    fun addAfterHeaderMerchant(lines: List<ReceiptLine>) = apply { _afterHeaderMerchant.addAll(lines) }

    // LID section
    fun addBeforeLidSection(vararg lines: ReceiptLine) = apply { _beforeLidSection.addAll(lines) }
    fun addBeforeLidSection(lines: List<ReceiptLine>) = apply { _beforeLidSection.addAll(lines) }

    fun removeLidSection() = apply { _removeLidSection = true }

    fun addAfterLidSection(vararg lines: ReceiptLine) = apply { _afterLidSection.addAll(lines) }
    fun addAfterLidSection(lines: List<ReceiptLine>) = apply { _afterLidSection.addAll(lines) }

    // Body
    fun hideBody() = apply { _hideBody = true }

    fun replaceBody(lines: List<ReceiptLine>) = apply {
        _hideBody = false
        _replaceBody = lines
    }

    fun replaceCardData(lines: List<ReceiptLine>) = apply { _replaceCardData = lines }
    fun replaceAmounts(lines: List<ReceiptLine>) = apply { _replaceAmounts = lines }
    fun replaceResult(lines: List<ReceiptLine>) = apply { _replaceResult = lines }

    // New before/after card/result APIs
    fun addBeforeCardSection(vararg lines: ReceiptLine) = apply { _beforeCardSection.addAll(lines) }
    fun addBeforeCardSection(lines: List<ReceiptLine>) = apply { _beforeCardSection.addAll(lines) }

    fun addAfterCardSection(vararg lines: ReceiptLine) = apply { _afterCardSection.addAll(lines) }
    fun addAfterCardSection(lines: List<ReceiptLine>) = apply { _afterCardSection.addAll(lines) }

    fun addBeforeResultSection(vararg lines: ReceiptLine) = apply { _beforeResultSection.addAll(lines) }
    fun addBeforeResultSection(lines: List<ReceiptLine>) = apply { _beforeResultSection.addAll(lines) }

    fun addAfterResultSection(vararg lines: ReceiptLine) = apply { _afterResultSection.addAll(lines) }
    fun addAfterResultSection(lines: List<ReceiptLine>) = apply { _afterResultSection.addAll(lines) }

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

    // LID section queries
    fun beforeLidSection(): List<ReceiptLine> = _beforeLidSection
    fun shouldRemoveLidSection(): Boolean = _removeLidSection
    fun afterLidSection(): List<ReceiptLine> = _afterLidSection

    // Body queries
    fun shouldHideBody(): Boolean = _hideBody
    fun replaceBodyOrNull(): List<ReceiptLine>? = _replaceBody

    fun replaceCardDataOrNull(): List<ReceiptLine>? = _replaceCardData
    fun replaceAmountsOrNull(): List<ReceiptLine>? = _replaceAmounts
    fun replaceResultOrNull(): List<ReceiptLine>? = _replaceResult

    fun beforeCardSection(): List<ReceiptLine> = _beforeCardSection
    fun afterCardSection(): List<ReceiptLine> = _afterCardSection

    fun beforeResultSection(): List<ReceiptLine> = _beforeResultSection
    fun afterResultSection(): List<ReceiptLine> = _afterResultSection

    // Footer queries
    fun beforeFooter(): List<ReceiptLine> = _beforeFooter
    fun shouldRemoveFooter(): Boolean = _removeFooter
    fun afterFooter(): List<ReceiptLine> = _afterFooter

    // Convenience
    fun hasAnyChanges(): Boolean =
        _beforeHeaderMerchant.isNotEmpty() ||
                _removeHeaderMerchantLines ||
                _afterHeaderMerchant.isNotEmpty() ||
                _beforeLidSection.isNotEmpty() ||
                _removeLidSection ||
                _afterLidSection.isNotEmpty() ||
                _hideBody ||
                _replaceBody != null ||
                _replaceCardData != null ||
                _replaceAmounts != null ||
                _replaceResult != null ||
                _beforeCardSection.isNotEmpty() ||
                _afterCardSection.isNotEmpty() ||
                _beforeResultSection.isNotEmpty() ||
                _afterResultSection.isNotEmpty() ||
                _beforeFooter.isNotEmpty() ||
                _removeFooter ||
                _afterFooter.isNotEmpty()
}