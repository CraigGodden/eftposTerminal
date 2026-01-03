package com.linkly.idlescreen.phone.PayApp.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.linkly.idlescreen.phone.PayApp.NextStateResult
import com.linkly.idlescreen.phone.PayApp.PayState
import com.linkly.idlescreen.phone.PayApp.ReceiptAlign
import com.linkly.idlescreen.phone.PayApp.ReceiptContent
import com.linkly.idlescreen.phone.PayApp.ReceiptFontSize
import com.linkly.idlescreen.phone.PayApp.ReceiptLine
import com.linkly.idlescreen.phone.PayApp.TransRec
import com.linkly.idlescreen.phone.PayApp.ReceiptPatch
import com.linkly.idlescreen.phone.plugin.PayAppInterface

@Composable
fun printingScreen(
    transRec: TransRec,
    modifier: Modifier = Modifier,
    receiptLines: List<ReceiptLine> = defaultReceiptLines(transRec)
): Pair<NextStateResult?, PayState?> {
    val fired = remember { mutableStateOf(false) }
    val amountText = "Amount: $" + "%.2f".format(transRec.tamounts.amount / 100.0)

    Column(
        modifier = modifier.padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Approved or Declined",
            style = MaterialTheme.typography.headlineSmall,
            color = Color.White
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = amountText,
            style = MaterialTheme.typography.bodyLarge,
            color = Color.White
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Printing receipt...",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White
        )
        Spacer(Modifier.height(16.dp))

        // "Edit box" style receipt area
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(480.dp),
            shape = RoundedCornerShape(8.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFF101010)
            ),
            border = BorderStroke(1.dp, Color.LightGray)
        ) {
            Box(
                modifier = Modifier
                    .padding(8.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Column {
                    receiptLines.forEach { line ->
                        ReceiptLineView(line)
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        Button(onClick = { fired.value = true }) {
            Text("OK")
        }
    }

    return if (fired.value) NextStateResult.NEXT to null else null to null
}

@Composable
private fun ReceiptLineView(line: ReceiptLine) {
    val text = when (val content = line.content) {
        is ReceiptContent.Text -> content.value
        is ReceiptContent.File -> "[IMAGE: ${content.path}]" // simple placeholder for now
    }

    val fontSize = when (line.fontSize) {
        ReceiptFontSize.SMALL -> 10.sp
        ReceiptFontSize.MEDIUM -> 12.sp
        ReceiptFontSize.LARGE -> 16.sp
    }

    val weight = if (line.bold) FontWeight.Bold else FontWeight.Normal

    val align = when (line.align) {
        ReceiptAlign.LEFT -> TextAlign.Left
        ReceiptAlign.CENTER -> TextAlign.Center
        ReceiptAlign.RIGHT -> TextAlign.Right
    }

    // We ignore invert/underline/lineSpacingAfter for now, but they are here for future use

    Text(
        text = text,
        fontSize = fontSize,
        fontWeight = weight,
        textAlign = align,
        style = MaterialTheme.typography.bodySmall,
        color = Color.White,
        fontFamily = FontFamily.Monospace,
        modifier = Modifier.fillMaxWidth()
    )
}

private fun defaultReceiptLines(transRec: TransRec): List<ReceiptLine> {
    val amount = "%.2f".format(transRec.tamounts.amount / 100.0)

    // Build the base logical sections that match ReceiptPatch’s idea of header/body/footer.

    // Border line used at very top and bottom.
    val receiptBorder = listOf(
        ReceiptLine(ReceiptContent.Text("-------------------------")),
    )

    // ----- Header: merchant name/address + IDs (the part ReceiptPatch can prepend/strip/append) -----
    val headerMerchant = listOf(
        ReceiptLine(
            ReceiptContent.Text("LINKLY DEMO STORE"),
            fontSize = ReceiptFontSize.LARGE,
            bold = true,
            align = ReceiptAlign.CENTER
        ),
        ReceiptLine(
            ReceiptContent.Text("123 DEMO STREET"),
            fontSize = ReceiptFontSize.SMALL,
            align = ReceiptAlign.CENTER
        ),
        ReceiptLine(
            ReceiptContent.Text("SYDNEY NSW 2000"),
            fontSize = ReceiptFontSize.SMALL,
            align = ReceiptAlign.CENTER
        ),
        ReceiptLine(
            ReceiptContent.Text("ABN: 12 345 678 901"),
            fontSize = ReceiptFontSize.SMALL,
            align = ReceiptAlign.CENTER
        )
    )

    // New LID / merchant IDs section (after merchant header)
    val lidSection = listOf(
        ReceiptLine(ReceiptContent.Text("")),
        ReceiptLine(ReceiptContent.Text("MID: 12345678"), fontSize = ReceiptFontSize.SMALL),
        ReceiptLine(ReceiptContent.Text("TID: 87654321"), fontSize = ReceiptFontSize.SMALL),
        ReceiptLine(ReceiptContent.Text("LID: AU87654321"), fontSize = ReceiptFontSize.SMALL)
    )

    // ----- Body subsections that map to ReceiptPatch replace* groups -----

    // STAN / RRN etc = card-data-ish section
    val stanSection = listOf(
        ReceiptLine(ReceiptContent.Text("STAN: 000123  RRN: 123456"), fontSize = ReceiptFontSize.SMALL),
        ReceiptLine(ReceiptContent.Text("TRACE: 000001"), fontSize = ReceiptFontSize.SMALL),
        ReceiptLine(ReceiptContent.Text("")),
    )

    val cardSection = listOf(
        ReceiptLine(
            ReceiptContent.Text("CARD: VISA CREDIT"),
            fontSize = ReceiptFontSize.MEDIUM,
            bold = true
        ),
        ReceiptLine(ReceiptContent.Text("PAN: ....1234"), fontSize = ReceiptFontSize.SMALL),
    )
    val amountSection = listOf(
        ReceiptLine(
            ReceiptContent.Text("PURCHASE"),
            fontSize = ReceiptFontSize.MEDIUM,
            bold = true
        ),
        ReceiptLine(
            ReceiptContent.Text("AMOUNT: $$amount"),
            fontSize = ReceiptFontSize.MEDIUM,
            bold = true
        ),
        ReceiptLine(ReceiptContent.Text("CASH OUT: $0.00"), fontSize = ReceiptFontSize.SMALL),
        ReceiptLine(ReceiptContent.Text("TIP: $0.00"), fontSize = ReceiptFontSize.SMALL),
        ReceiptLine(
            ReceiptContent.Text("TOTAL: $$amount"),
            fontSize = ReceiptFontSize.MEDIUM,
            bold = true
        ),
        ReceiptLine(ReceiptContent.Text(""))
    )

    val resultSection = listOf(
        ReceiptLine(
            ReceiptContent.Text("APPROVAL: 123456"),
            fontSize = ReceiptFontSize.MEDIUM,
            bold = true
        )
    )

    val dateTimeSection = listOf(
        ReceiptLine(ReceiptContent.Text("DATE: 23/12/2025"), fontSize = ReceiptFontSize.SMALL),
        ReceiptLine(ReceiptContent.Text("TIME: 09:30:22"), fontSize = ReceiptFontSize.SMALL)
    )

    // ===== Apply ReceiptPatch from transRec if present =====
    val patch: ReceiptPatch? = transRec.receiptPatch

    // Header: before / remove / after merchant block
    val effectiveHeaderMerchant: List<ReceiptLine> = buildList {
        if (patch != null) {
            addAll(patch.beforeHeaderMerchant())
            if (!patch.shouldRemoveHeaderMerchantLines()) {
                addAll(headerMerchant)
            }
            addAll(patch.afterHeaderMerchant())
        } else {
            addAll(headerMerchant)
        }
    }

    // LID section: before / remove / after LID block
    val effectiveLidSection: List<ReceiptLine> = buildList {
        if (patch != null) {
            addAll(patch.beforeLidSection())
            if (!patch.shouldRemoveLidSection()) {
                addAll(lidSection)
            }
            addAll(patch.afterLidSection())
        } else {
            addAll(lidSection)
        }
    }

    // Body: either fully replaced or composed from individual replace* sections.
    val effectiveBody: List<ReceiptLine> = if (patch?.shouldHideBody() == true) {
        emptyList()
    } else {
        patch?.replaceBodyOrNull() ?: buildList {
            // insert STAN immediately after LID, before card-specific content
            addAll(stanSection)

            // card data group (card-only) with before/after hooks
            val effectiveCardData = buildList {
                addAll(patch?.beforeCardSection() ?: emptyList())
                addAll(patch?.replaceCardDataOrNull() ?: cardSection)
                addAll(patch?.afterCardSection() ?: emptyList())
            }
            addAll(effectiveCardData)

            // amounts group
            addAll(patch?.replaceAmountsOrNull() ?: amountSection)

            // result group (result + date/time) with before/after hooks
            val resultAndDate = resultSection + dateTimeSection
            val effectiveResult = buildList {
                addAll(patch?.beforeResultSection() ?: emptyList())
                addAll(patch?.replaceResultOrNull() ?: resultAndDate)
                addAll(patch?.afterResultSection() ?: emptyList())
            }
            addAll(effectiveResult)
        }
    }

    // Footer: before / remove / after footer
    val baseFooter = listOf(
        ReceiptLine(ReceiptContent.Text("")),
        ReceiptLine(
            ReceiptContent.Text("CARDHOLDER COPY"),
            fontSize = ReceiptFontSize.MEDIUM,
            bold = true,
            align = ReceiptAlign.CENTER
        ),
        ReceiptLine(ReceiptContent.Text("STOCK FOOTER LINE1"), fontSize = ReceiptFontSize.SMALL),
        ReceiptLine(ReceiptContent.Text("STOCK FOOTER LINE2"), fontSize = ReceiptFontSize.SMALL),

        )

    val effectiveFooter: List<ReceiptLine> = buildList {
        if (patch != null) {
            addAll(patch.beforeFooter())
            if (!patch.shouldRemoveFooter()) {
                addAll(baseFooter)
            }
            addAll(patch.afterFooter())
        } else {
            addAll(baseFooter)
        }
    }

    // Final: border + header + lid + body + footer + border
    return receiptBorder + effectiveHeaderMerchant + effectiveLidSection + effectiveBody + effectiveFooter + receiptBorder
}
