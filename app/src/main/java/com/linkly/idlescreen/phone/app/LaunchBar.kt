package com.linkly.idlescreen.phone.app

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Text
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import com.linkly.idlescreen.phone.components.toColor
import com.linkly.idlescreen.phone.components.toCompose
import com.linkly.idlescreen.phone.components.resolveThemeColor

@Composable
fun LaunchBar(
    theme: IdleScreenLayout,
    launchBar: LaunchBarPayload,
    asset: (String?) -> String?,
    dispatch: (Action?) -> Unit
) {
    val lb = theme.style.launchBar

    // Resolve background via the theme’s palette first, then fall back to treating
    // the string as a literal color. This allows launchBarBackground to be a key
    // in modes.*.colors while preserving older literal-based themes.
    val bg = theme.resolveThemeColor(lb.background) ?: lb.background.toColor()

    val iconSize = lb.iconSizeDp.dp

    // Height comes from style.launchBar.heightDp; if it's not set or not positive,
    // fall back to 3x the icon size.
    val rawHeightDp: Int = if (lb.heightDp > 0) lb.heightDp else lb.iconSizeDp * 3
    val height = rawHeightDp.dp

    val padding = 12.dp

    val topRadius = (lb.topCornerRadiusDp ?: lb.cornerRadiusDp).dp
    val bottomRadius = (lb.bottomCornerRadiusDp ?: lb.cornerRadiusDp).dp
    val shape = RoundedCornerShape(
        topStart = topRadius,
        topEnd = topRadius,
        bottomStart = bottomRadius,
        bottomEnd = bottomRadius
    )

    // Resolve border color through the palette as well, falling back to literal.
    val borderColor = lb.borderColor
        ?.let { raw -> theme.resolveThemeColor(raw) ?: raw.toColor() }
    val borderWidth = lb.borderWidthDp.dp

    // Read powered-by settings from the theme's linkly section
    val linkly = theme.style.linkly
    val poweredBy = linkly?.poweredBy
    val poweredByImage = poweredBy?.imageName
    val poweredByHeight = (poweredBy?.imageSizeDp ?: 20).dp


    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .clip(shape)
            .let { base ->
                if (borderColor != null && borderWidth > 0.dp) {
                    base.border(borderWidth, borderColor, shape)
                } else base
            }
            .background(bg)
            .padding(horizontal = padding, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top: existing launch bar items laid out horizontally, taking most of the height
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = true),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Resolve label text style once per bar using the theme’s mapping.
           // val labelTextStyle = theme.resolveTextStyle(lb.labelTextStyleRef) ?: theme.style.textStyles.body
            val labelTextStyle = theme.resolveTextStyle(lb.labelTextStyleRef) ?: getDefaultTextStyle()


            launchBar.items.forEachIndexed { idx, item ->
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { dispatch(item.onClick) }
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box {
                            SimpleSquareImage(asset(item.icon), iconSize)
                            item.badge?.let { BadgeDot(it.toString()) }
                        }
                        item.label?.let {
                            val ts = labelTextStyle

                            val labelColor = (theme.resolveThemeColor(ts.color) ?: ts.color.toColor())
                                .copy(alpha = ts.alpha.toFloat())
                            Text(
                                text = item.label ?: "",
                                fontSize = parseSpToInt(ts.fontSize, 14).sp,
                                fontWeight = ts.fontWeight.toCompose(),
                                color = labelColor
                            )
                        }
                    }
                }
                if (idx != launchBar.items.lastIndex) Spacer(Modifier.width(6.dp))
            }
        }

        // Bottom: powered-by Linkly image centered at the bottom of the bar, themed via style.linkly
        if (poweredByImage != null) {
            AsyncImage(
                model = asset(poweredByImage),
                contentDescription = null,
                modifier = Modifier.height(poweredByHeight),
                contentScale = ContentScale.Fit
            )
        }
    }
}
