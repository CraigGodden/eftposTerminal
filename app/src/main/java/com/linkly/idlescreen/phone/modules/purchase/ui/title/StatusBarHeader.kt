@file:Suppress("FunctionName")

package com.linkly.idlescreen.phone.modules.purchase.ui.title

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.linkly.idlescreen.phone.modules.purchase.ui.IconOnSurface

@Composable
fun StatusBarHeader(
    title: String,
    modifier: Modifier = Modifier,
    onBackClick: (Boolean) -> Unit,
    rightIcon: @Composable () -> Unit = {
        IconOnSurface(
            iconImage = Icons.Default.Close,
            contentDescription = "Menu",
            surfaceColor = MaterialTheme.colorScheme.surface,
            iconColor = MaterialTheme.colorScheme.primary,
            onClick = { onBackClick(true) },
        )
    },
) {
    val focusManager = LocalFocusManager.current
    Surface(
        modifier =
            modifier
                .fillMaxWidth()
                .onPreviewKeyEvent { event ->
                    if (event.type == KeyEventType.KeyUp && event.key == Key.Enter) {
                        focusManager.clearFocus()
                        true
                    } else {
                        false
                    }
                },
        color = MaterialTheme.colorScheme.primary,
        shape = RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp),
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconOnSurface(
                iconImage = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                surfaceColor = MaterialTheme.colorScheme.surface,
                iconColor = MaterialTheme.colorScheme.primary,
                onClick = { onBackClick(false) },
            )

            // added weight as we want to make sure the text takes upt he left space
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onPrimary,
                modifier =
                    Modifier
                        .padding(start = 16.dp)
                        .weight(1f),
            )
            // right icon if available
            rightIcon()
        }
    }
}

@Preview(showBackground = true)
@Composable
fun StatusBarHeaderPreview() {
    MaterialTheme {
        StatusBarHeader(
            title = "Settings",
            onBackClick = { },
        )
    }
}

@Preview(showBackground = true)
@Composable
fun StatusBarHeaderWithRightIconPreview() {
    MaterialTheme {
        StatusBarHeader(
            title = "Settings",
            onBackClick = { },
            rightIcon = {
                IconOnSurface(
                    iconImage = Icons.Default.Settings,
                    contentDescription = "Menu",
                    surfaceColor = MaterialTheme.colorScheme.surface,
                    iconColor = MaterialTheme.colorScheme.primary,
                    onClick = { },
                )
            },
        )
    }
}
