package com.linkly.idlescreen.phone.app

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.linkly.idlescreen.phone.components.resolveThemeColor
import com.linkly.idlescreen.phone.components.toColor
import androidx.compose.foundation.layout.ExperimentalLayoutApi


@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StatusBar(
    theme: IdleScreenLayout,
    statusBar: StatusBarPayload,
    asset: (String?) -> String?,
    dispatch: (Action?) -> Unit,
) {
    val sb = theme.style.statusBar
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
//        if (statusBar.systemLine?.systemIcons?.isNotEmpty() ?: false == true ) {
//            Row(
//                modifier = Modifier.fillMaxWidth(),
//                horizontalArrangement = Arrangement.Start,
//                verticalAlignment = Alignment.CenterVertically
//            ) {
//                statusBar.systemLine?.systemIcons?.forEachIndexed { idx, icon ->
//                    SimpleSquareImage(asset(icon.icon), baseIconSize)
//                    if (idx != statusBar.systemLine.systemIcons?.lastIndex) {
//                        Spacer(Modifier.width(10.dp))
//                    }
//                }
//            }
//
//       //     Spacer(Modifier.height(4.dp))
//        }


        // BEFORE_BANNER slot
        CardLogoSection(theme = theme, statusBar = statusBar, asset = asset, position = CardLogoPosition.BEFORE_BANNER, padding = padding, dispatch = dispatch)

        // Optional configurable top banner, if provided in the payload
//        statusBar.topBanner?.let { banner ->
//            StatusBarBanner(
//                theme = theme,
//                banner = banner,
//                asset = asset,
//                dispatch = dispatch,
//            )
//            Spacer(Modifier.height(sb.afterBannerPaddingDp.dp))
//        }

        if (theme.style.banner?.bannerName?.isNotBlank() == true)
        {
            StatusBarBanner(
                theme = theme,
              //  banner = banner,
                asset = asset,
                dispatch = dispatch,
            )
            Spacer(Modifier.height(sb.afterBannerPaddingDp.dp))
        }

        // AFTER_BANNER slot
        CardLogoSection(theme = theme, statusBar = statusBar, asset = asset, position = CardLogoPosition.AFTER_BANNER, padding = padding, dispatch = dispatch)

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
        CardLogoSection(theme = theme, statusBar = statusBar, asset = asset, position = CardLogoPosition.AFTER_DATE, padding = padding, dispatch = dispatch)

    //    Spacer(Modifier.height(rowGap))

        // --- Badges (from appLine), now delegated to BadgeBarSection ---
        BadgeBarSection(theme = theme, statusBar = statusBar, asset = asset, dispatch = dispatch)

        // AFTER_BADGES slot
        CardLogoSection(theme = theme, statusBar = statusBar, asset = asset, position = CardLogoPosition.AFTER_BADGES, padding = padding, dispatch = dispatch)


        CardLogoSection(theme = theme, statusBar = statusBar, asset = asset, position = CardLogoPosition.END_OF_STATUS_BAR, padding = padding, dispatch = dispatch)

    }
}
