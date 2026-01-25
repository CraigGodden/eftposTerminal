package com.linkly.idlescreen.phone.app

import android.annotation.SuppressLint
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.linkly.idlescreen.phone.components.resolveThemeColor
import com.linkly.idlescreen.phone.components.toColor
import com.linkly.idlescreen.phone.components.toCompose
import com.linkly.idlescreen.phone.plugin.CardLogo
import kotlinx.coroutines.delay
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.BoxWithConstraints


@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StatusBar(
    theme: IdleScreenLayout,
    statusBar: StatusBarPayload,
    asset: (String?) -> String?,
    dispatch: (Action?) -> Unit,
) {
    val sb = theme.style.statusBar
    val qlBarStyle = theme.style.quickLaunchBar
    val badgeBarStyle = theme.style.badgeBar
    val cardLogoBarStyle = theme.style.cardLogoBar
    val bgColor = theme.resolveThemeColor(theme.style.statusBar.background)
        ?: theme.style.statusBar.background.toColor()

    // Base icon size for generic system icons and other non-card-logo icons.
    // Card logo size is controlled separately in CardLogoBar.kt by cardLogoBar.iconSizeDp.
    val baseIconSize = 24.dp

    val padding = sb.paddingDp.dp
    val rowGap = sb.rowGapDp.dp

    // If per-edge radii are provided, use them; otherwise fall back to uniform cornerRadiusDp
    val topRadius = (sb.topCornerRadiusDp ?: sb.cornerRadiusDp).dp
    val bottomRadius = (sb.bottomCornerRadiusDp ?: sb.cornerRadiusDp).dp
    val shape = RoundedCornerShape(
        topStart = topRadius,
        topEnd = topRadius,
        bottomStart = bottomRadius,
        bottomEnd = bottomRadius
    )

    val borderColor = sb.borderColor?.toColor()
    val borderWidth = sb.borderWidthDp.dp

    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .let { base ->
                if (borderColor != null && borderWidth > 0.dp) {
                    base.border(borderWidth, borderColor, shape)
                } else base
            }
            .background(bgColor)
            .padding(padding)
    ) {

        // --- First line: system icons only ---
        if (statusBar.systemLine?.systemIcons?.isNotEmpty() ?: false == true ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                statusBar.systemLine?.systemIcons?.forEachIndexed { idx, icon ->
                    SimpleSquareImage(asset(icon.icon), baseIconSize)
                    if (idx != statusBar.systemLine.systemIcons?.lastIndex) {
                        Spacer(Modifier.width(10.dp))
                    }
                }
            }

            Spacer(Modifier.height(4.dp))
        }


        // BEFORE_BANNER slot
        CardLogoSection(theme = theme, statusBar = statusBar, asset = asset, position = CardLogoPosition.BEFORE_BANNER, padding = padding)

        // Optional configurable top banner, if provided in the payload
        statusBar.topBanner?.let { banner ->
            StatusBarBanner(
                theme = theme,
                banner = banner,
                asset = asset,
                dispatch = dispatch,
            )

            Spacer(Modifier.height(sb.afterBannerPaddingDp.dp))
        }

        // AFTER_BANNER slot
        CardLogoSection(theme = theme, statusBar = statusBar, asset = asset, position = CardLogoPosition.AFTER_BANNER, padding = padding)

        statusBar.systemLine?.let { sys ->
            StatusBarSystemLine(
                theme = theme,
                systemLine = sys,
                baseIconSize = baseIconSize,
                asset = asset,
                dispatch = dispatch,
            )
        }

        // AFTER_DATE slot
        CardLogoSection(theme = theme, statusBar = statusBar, asset = asset, position = CardLogoPosition.AFTER_DATE, padding = padding)

        Spacer(Modifier.height(rowGap))

        // --- Badges (from appLine), now delegated to BadgeBarSection ---
        BadgeBarSection(theme = theme, statusBar = statusBar, asset = asset, dispatch = dispatch)

        // AFTER_BADGES slot
        CardLogoSection(theme = theme, statusBar = statusBar, asset = asset, position = CardLogoPosition.AFTER_BADGES, padding = padding)
        QuickLaunchSection(theme = theme, statusBar = statusBar, asset = asset, dispatch = dispatch)

        CardLogoSection(theme = theme, statusBar = statusBar, asset = asset, position = CardLogoPosition.END_OF_STATUS_BAR, padding = padding)

    }
}
