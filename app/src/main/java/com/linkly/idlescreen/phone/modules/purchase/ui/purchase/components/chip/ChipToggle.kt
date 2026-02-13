package com.linkly.idlescreen.phone.modules.purchase.ui.purchase.components.chip

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ChipToggle(
    modifier: Modifier = Modifier,
    label: String,
    isChecked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    checkedColor: Color = MaterialTheme.colorScheme.primary,
    uncheckedColor: Color = Color.White,
    labelColor: Color = Color.White,
    iconColor: Color = Color.White,
    backgroundColorChecked: Color = MaterialTheme.colorScheme.secondary,
    backgroundColorUnchecked: Color = MaterialTheme.colorScheme.secondary,
) {
    val borderColor = if (isChecked) checkedColor else uncheckedColor
    val backgroundColor = if (isChecked) backgroundColorChecked else backgroundColorUnchecked

    Row(
        modifier =
            modifier
                .clip(RoundedCornerShape(8.dp))
                .background(backgroundColor)
                .clickable(
                    onClick = { onCheckedChange(isChecked.not()) },
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(),
                ).padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            color = labelColor,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f),
        )

        Box(
            modifier =
                Modifier
                    .size(24.dp)
                    .border(
                        width = 2.dp,
                        color = borderColor,
                        shape = CircleShape,
                    ).background(
                        color = if (isChecked) checkedColor else uncheckedColor,
                        shape = CircleShape,
                    ),
            contentAlignment = Alignment.Center,
        ) {
            if (isChecked) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Selected",
                    tint = iconColor,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CashOutChipToggleCustomPreview() {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Custom unchecked:")
        ChipToggle(
            label = "Cash Out",
            isChecked = false,
            onCheckedChange = {},
            checkedColor = Color(0xFF004B23),
            uncheckedColor = Color(0xFF888888),
            labelColor = Color(0xFF0A0A0A),
            backgroundColorUnchecked = Color(0xFFE0F7FA),
        )

        Text("Custom checked:")
        ChipToggle(
            label = "Cash Out",
            isChecked = true,
            onCheckedChange = {},
            checkedColor = Color(0xFF004B23),
            uncheckedColor = Color(0xFF888888),
            labelColor = Color.White,
            backgroundColorChecked = Color(0xFF004B23).copy(alpha = 0.2f),
            iconColor = Color.White,
        )
    }
}
