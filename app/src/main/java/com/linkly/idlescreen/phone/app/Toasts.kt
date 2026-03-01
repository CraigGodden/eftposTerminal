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
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.linkly.idlescreen.phone.components.resolveThemeColor
import com.linkly.idlescreen.phone.plugin.BaseModule.Companion.LocalDispatch
import com.linkly.idlescreen.phone.plugin.BaseModule.Companion.LocalTheme
import com.linkly.idlescreen.phone.plugin.PluginManager

import kotlinx.coroutines.delay
import java.util.UUID

// Simple toast model usable by modules
data class IdleToast(
    val id: String = UUID.randomUUID().toString(),
    val ownerModuleId: String? = null,
    val icon: String? = null,
    val text: String,
    val onClick: Action? = null,
    /** Timeout in ms; 0 means persist until clicked */
    val timeoutMs: Long = 3000L
)
/**
 * Toast card UI extracted from IdleRenderer to keep that file smaller.
 */
@Composable
fun ToastCard(
    toast: IdleToast,
    onClicked: (id: String, dismissOnly: Boolean) -> Unit,
) {
    val theme = LocalTheme.current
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

    // Resolve text style: use textStyleRef via theme mapping if provided, otherwise MaterialTheme.bodySmall
    val idleTextStyle: TextStyle? = toastStyle?.textStyleRef
        ?.let { refName -> theme.resolveTextStyle(refName) ?: getDefaultTextStyle() }

    val bgColor = toastStyle?.background
        ?.let { raw -> theme.resolveThemeColor(raw) ?: raw.let { Color(android.graphics.Color.parseColor(it)) } }
        ?: Color(0xEE222222)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(elevation, RoundedCornerShape(cornerRadius))
            .clip(RoundedCornerShape(cornerRadius)),
        colors = CardDefaults.cardColors(containerColor = bgColor)
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = paddingH, vertical = paddingV),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Body content is clickable (fires the toast action)
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onClicked(id, false) },
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Optional icon on the left
                toast.icon?.let { iconPath ->
                    SimpleIconOrEmoji(
                        iconValue = iconPath,
                        size = iconSize,
                    )
                    Spacer(Modifier.width(8.dp))
                }

                // Text in the middle, takes remaining space
                if (idleTextStyle != null) {
                    ThemedText(
                        text = toast.text,
                        style = idleTextStyle,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            Spacer(Modifier.width(8.dp))

            // Dismiss icon: its click should ONLY dismiss.
            val dismissIconPath = toastStyle?.dismissIcon
            Box(
                modifier = Modifier
                    .size(iconSize)
                    .clickable { onClicked(id, true) },
                contentAlignment = Alignment.Center
            ) {
                if (dismissIconPath != null) {
                    SimpleIconOrEmoji(
                        iconValue = dismissIconPath,
                        size = iconSize,
                    )
                } else {
                    if (idleTextStyle != null) {
                        ThemedText(
                            text = "\u2715",
                            style = idleTextStyle,
                        )
                    } else {
                        Text(
                            text = "\u2715",
                            fontSize = 14.sp,
                            color = Color.White,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DrawToasts(
    toastsState: List<IdleToast>,
    onClearToast: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (toastsState.isEmpty()) return
    val dispatch = LocalDispatch.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 8.dp, start = 8.dp, end = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        toastsState.forEach { toast ->
            key(toast.id) {
                ToastCard(
                    toast = toast,
                    onClicked = { clickedId, dismissOnly ->
                        if (!dismissOnly) {
                            toast.onClick?.let(dispatch)
                        }
                        onClearToast(clickedId)
                    },
                )
            }
        }
    }
}


