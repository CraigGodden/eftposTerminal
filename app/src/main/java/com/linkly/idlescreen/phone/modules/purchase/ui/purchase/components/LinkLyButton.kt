package com.linkly.idlescreen.phone.modules.purchase.ui.purchase.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp

@Composable
fun LinklyPrimaryActionButton(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    buttonLabel: String,
    labelTextStyle: TextStyle =
        MaterialTheme.typography.titleLarge.copy(
            color = MaterialTheme.colorScheme.onPrimary,
        ),
) {
    Button(
        modifier =
            modifier.height(50.dp),
        onClick = onClick,
        colors =
            ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
        shape = RoundedCornerShape(15),
    ) {
        Text(
            text = buttonLabel,
            style = labelTextStyle,
        )
    }
}

@Composable
fun LinklySecondaryActionButton(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    buttonLabel: String,
    labelTextStyle: TextStyle =
        MaterialTheme.typography.titleLarge.copy(
            color = MaterialTheme.colorScheme.primary,
        ),
) {
    OutlinedButton(
        modifier =
            modifier
                .height(50.dp),
        onClick = onClick,
        colors =
            ButtonDefaults.outlinedButtonColors(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface,
            ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface),
        shape = RoundedCornerShape(15),
    ) {
        Text(
            text = buttonLabel,
            style = labelTextStyle,
        )
    }
}

@Composable
fun LinklyTertiaryActionButton(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    buttonLabel: String,
    labelTextStyle: TextStyle =
        MaterialTheme.typography.titleLarge.copy(
            color = MaterialTheme.colorScheme.onPrimary,
        ),
    ) {
    Button(
        modifier =
            modifier.height(50.dp),
        onClick = onClick,
        colors =
            ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.tertiary,
                contentColor = MaterialTheme.colorScheme.onTertiary,
            ),
        shape = RoundedCornerShape(15),
    ) {
        Text(
            text = buttonLabel,
            style = labelTextStyle,
        )
    }
}
