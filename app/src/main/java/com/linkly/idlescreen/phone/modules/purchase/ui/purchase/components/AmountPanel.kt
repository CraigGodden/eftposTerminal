package com.linkly.idlescreen.phone.modules.purchase.ui.purchase.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.linkly.idlescreen.phone.modules.purchase.ui.purchase.Size

@Composable
fun AmountPanel(
    amount: String,
    label: String,
    modifier: Modifier = Modifier,
    currencySymbol: String = "$",
    labelStyle: TextStyle =
        MaterialTheme.typography.titleLarge.copy(
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.SemiBold,
        ),
    amountStyle: TextStyle =
        TextStyle(
            fontSize = 36.sp,
            fontWeight = FontWeight.Black,
            textAlign = TextAlign.End,
            color = MaterialTheme.colorScheme.onSurface,
        ),
) {
    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .background(Color.White, RoundedCornerShape(Size.small))
                .padding(Size.normal)
                // keep a comfortable height so the amount won’t jump when digits change
                .sizeIn(minHeight = 72.dp),
        contentAlignment = Alignment.BottomEnd, // default for children w/o explicit align
    ) {
        // Top-left label
        Text(
            text = "$label Amount",
            style = labelStyle,
            modifier = Modifier.align(Alignment.TopEnd),
        )

        // Bottom-right amount
        Text(
            text = amount,
            style = amountStyle,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Clip,
            lineHeight = amountStyle.fontSize,
        )
    }
}

@Preview
@Composable
fun AmountPanelPreview() {
    MaterialTheme {
        AmountPanel(amount = "$50.00", label = "Purchase")
    }
}
