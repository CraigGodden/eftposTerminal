package com.linkly.idlescreen.phone.app

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.linkly.idlescreen.phone.components.resolveThemeColor
import com.linkly.idlescreen.phone.components.toColor
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import com.linkly.idlescreen.phone.plugin.BaseModule.Companion.LocalTheme


@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StatusBar(
   // theme: IdleScreenLayout,
    statusBar: StatusBarPayload,
) {
    val theme = LocalTheme.current
    val sb = theme.style.statusBar
    val bgColor = theme.resolveThemeColor(theme.style.statusBar.background)
        ?: theme.style.statusBar.background.toColor()

    val paddingH = sb.heightPaddingDp.dp
    val paddingW = sb.widthPaddingDp.dp
    //val rowGap = sb.rowGapDp.dp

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
            .padding(horizontal = paddingW, vertical = paddingH)
    ) {

        // --- First line: system icons only ---
       if (statusBar.systemLine?.systemIcons?.isNotEmpty() ?: false) {
           StatusBarSystemLine(
               systemLine = statusBar.systemLine,
           )
       }

        // BEFORE_BANNER slot
        CardLogoSection(theme = theme, statusBar = statusBar, position = CardLogoPosition.BEFORE_BANNER, padding = paddingW)

        if (theme.style.banner?.bannerName?.isNotBlank() == true)
        {
            StatusBarBanner()
            Spacer(Modifier.height(sb.afterBannerPaddingDp.dp))
        }

        // AFTER_BANNER slot
        CardLogoSection(theme = theme, statusBar = statusBar, position = CardLogoPosition.AFTER_BANNER, padding = paddingW)

        statusBar.systemLine?.let { sys ->
            StatusBarTimeLine(
                systemLine = sys
            )
        }

        // AFTER_DATE slot
        CardLogoSection(theme = theme, statusBar = statusBar,  position = CardLogoPosition.AFTER_DATE, padding = paddingW)

    //    Spacer(Modifier.height(rowGap))

        // --- Badges (from appLine), now delegated to BadgeBarSection ---
        BadgeBarSection(theme = theme, statusBar = statusBar)

        // AFTER_BADGES slot
        CardLogoSection(theme = theme, statusBar = statusBar, position = CardLogoPosition.AFTER_BADGES, padding = paddingW)


        CardLogoSection(theme = theme, statusBar = statusBar, position = CardLogoPosition.END_OF_STATUS_BAR, padding = paddingW)

    }
}
