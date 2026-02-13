package com.linkly.idlescreen.phone.modules.purchase.ui.purchase.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import com.linkly.idlescreen.phone.modules.purchase.ui.purchase.Size

@Composable
fun AmountPanelDualAmounts(
    modifier: Modifier = Modifier,
    amountPrevious: String,
    amount: String,
    amountPreviousLabel: String,
    amountLabel: String? = null,
    amountPreviousStyle: TextStyle =
        TextStyle(
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.End,
        ),
    labelPreviousStyle: TextStyle =
        MaterialTheme.typography.titleMedium.copy(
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
    labelStyle: TextStyle =
        MaterialTheme.typography.titleLarge.copy(
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.SemiBold,
        ),
    onPreviousLineDescriptionClicked: () -> Unit = {},
) {
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .background(
                    Color.White,
                    RoundedCornerShape(Size.small),
                ).padding(top = Size.small, bottom = Size.small),
    ) {
        AmountLine(
            amountPreviousLabel,
            labelPreviousStyle,
            amountPrevious,
            amountPreviousStyle,
            Modifier.padding(horizontal = Size.large, vertical = Size.small),
            onDescriptionTextClicked = onPreviousLineDescriptionClicked,
        )

        HorizontalDivider(modifier = Modifier.fillMaxWidth().padding(horizontal = Size.large))

        AmountLine(
            amountLabel,
            labelStyle,
            amount = amount,
            amountStyle,
            Modifier.padding(horizontal = Size.large, vertical = Size.small),
        )
    }
}

@Composable
private fun AmountLine(
    descriptionText: String?,
    descriptionTextStyle: TextStyle,
    amount: String,
    textStyle: TextStyle,
    modifier: Modifier = Modifier,
    onDescriptionTextClicked: () -> Unit = {},
) {
    descriptionText?.let {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = descriptionText,
                style = descriptionTextStyle,
                modifier = modifier.clickable { onDescriptionTextClicked() },
            )
            Text(
                text = amount,
                style = textStyle,
                modifier = modifier,
            )
        }
    }
        ?: Box(modifier = Modifier.fillMaxWidth()) {
            Text(
                modifier = modifier.align(Alignment.CenterEnd),
                text = amount,
                style = textStyle,
            )
        }
}

@Preview
@Composable
fun AmountPanelDualAmountsPreview() {
    MaterialTheme {
        AmountPanelDualAmounts(
            amount = "50.00",
            amountPrevious = "20.00",
            amountPreviousLabel = "Purchase",
            amountLabel = "Cash out",
        )
    }
}
