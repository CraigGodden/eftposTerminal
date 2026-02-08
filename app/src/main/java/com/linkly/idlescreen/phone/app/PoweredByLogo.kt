package com.linkly.idlescreen.phone.app

import android.util.Log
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
import androidx.compose.ui.unit.Dp
import coil.compose.AsyncImage
import com.linkly.idlescreen.phone.components.toColor
import com.linkly.idlescreen.phone.components.toCompose
import com.linkly.idlescreen.phone.components.resolveThemeColor

@Composable
fun PoweredByLogo(theme: IdleScreenLayout, asset: (String?) -> String?) {

    val linkly = theme.style.linkly
    val poweredBy = linkly?.poweredBy
    val poweredByImage = poweredBy?.imageName
    val poweredByHeight = (poweredBy?.imageSizeDp ?: 16).dp

    val poweredByPosition = poweredBy?.position ?: "BOTTOM_CENTER"


    val boxAlignment = when (poweredByPosition.uppercase()) {
        "LEFT"  -> Alignment.CenterStart
        "RIGHT" -> Alignment.CenterEnd
        else    -> Alignment.Center
    }
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = boxAlignment
    )
    {
        AsyncImage(
            model = asset(poweredByImage),
            contentDescription = null,
            modifier = Modifier.height(poweredByHeight),
            contentScale = ContentScale.Fit
        )
    }
}

