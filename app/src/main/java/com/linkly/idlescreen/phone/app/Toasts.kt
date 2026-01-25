package com.linkly.idlescreen.phone.app

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.linkly.idlescreen.phone.components.resolveThemeColor
import com.linkly.idlescreen.phone.components.toColor
import com.linkly.idlescreen.phone.components.toCompose
import com.linkly.idlescreen.phone.plugin.IdleToast
import kotlinx.coroutines.delay

/**
 * Toast card UI extracted from IdleRenderer to keep that file smaller.
 */
@Composable
fun ToastCard(
    toast: IdleToast,
    asset: (String?) -> String?,
    onClicked: (id: String, dismissOnly: Boolean) -> Unit,
    theme: IdleScreenLayout? = null,
) {
    val id = toast.id

    // Auto-dismiss after timeoutMs if > 0
    LaunchedEffect(id, toast.timeoutMs) {
        if (toast.timeoutMs > 0) {
            delay(toast.timeoutMs)
            onClicked(id, true)
        }
    }

    val toastStyle = theme?.style?.toast
    val cornerRadius = (toastStyle?.cornerRadiusDp ?: 12).dp
    val elevation = (toastStyle?.elevationDp ?: 6).dp
    val paddingH = (toastStyle?.paddingHorizontalDp ?: 12).dp
    val paddingV = (toastStyle?.paddingVerticalDp ?: 10).dp
    val iconSize = (toastStyle?.iconSizeDp ?: 20).dp

    // Resolve text style: use textStyleRef if provided, otherwise MaterialTheme.bodySmall
    val textStyle = toastStyle?.textStyleRef?.let { refName ->
        val styles = theme?.style?.textStyles
        styles?.run {
            when (refName) {
                "default"        -> default
                "timeText"       -> timeText
                "dateText"       -> dateText
                "statusValue"    -> statusValue
                "muted"          -> muted
                "errorText"      -> errorText
                "launchBarLabel" -> launchBarLabel
                "header"         -> header
                else              -> null
            }
        }
    }

    val textFontSize = textStyle?.fontSizeSp?.sp ?: MaterialTheme.typography.bodySmall.fontSize
    val textFontWeight = textStyle?.fontWeight?.toCompose() ?: MaterialTheme.typography.bodySmall.fontWeight
    val textColor = textStyle?.color?.toColor()?.copy(alpha = (textStyle.alpha).toFloat())
        ?: Color.White

    val bgColor = toastStyle?.background
        ?.let { raw -> theme?.resolveThemeColor(raw) ?: raw.let { Color(android.graphics.Color.parseColor(it)) } }
        ?: Color(0xEE222222)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(elevation, RoundedCornerShape(cornerRadius))
            .clip(RoundedCornerShape(cornerRadius))
            // Main card click should run the action + dismiss
            .clickable { onClicked(id, false) },
        colors = CardDefaults.cardColors(containerColor = bgColor)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = paddingH, vertical = paddingV),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Optional icon on the left
            toast.icon?.let { iconPath ->
                SimpleSquareImage(
                    path = asset(iconPath),
                    size = iconSize
                )
                Spacer(Modifier.width(8.dp))
            }

            // Text in the middle, takes remaining space
            Text(
                text = toast.text,
                fontSize = textFontSize,
                fontWeight = textFontWeight,
                color = textColor,
                modifier = Modifier.weight(1f)
            )

            Spacer(Modifier.width(8.dp))

            // Dismiss icon: use themed asset if provided, else fallback to "×" text
            val dismissIconPath = toastStyle?.dismissIcon
            if (dismissIconPath != null) {
                SimpleSquareImage(
                    path = asset(dismissIconPath),
                    size = iconSize,
                )
                Spacer(Modifier.width(4.dp))
                Box(
                    modifier = Modifier
                        .size(iconSize)
                        .clickable { onClicked(id, true) }
                ) {}
            } else {
                Text(
                    text = "\u2715",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.8f),
                    modifier = Modifier.clickable { onClicked(id, true) }
                )
            }
        }
    }
}
