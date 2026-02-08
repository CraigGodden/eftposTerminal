package com.linkly.idlescreen.phone.app

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage

@Composable
fun PoweredByLogo(theme: IdleScreenLayout, asset: (String?) -> String?) {

    val poweredBy = theme.style.linkly?.poweredBy
    val poweredByImage = poweredBy?.imageName
    val poweredByHeight = (poweredBy?.imageSizeDp ?: 16).dp
    val poweredByPosition = poweredBy?.position ?: PoweredByPosition.BOTTOM_CENTER
    if (poweredByPosition == PoweredByPosition.NONE || poweredByImage == null) return

    val boxAlignment = when (poweredByPosition) {
        PoweredByPosition.LEFT.name  -> Alignment.CenterStart
        PoweredByPosition.RIGHT.name -> Alignment.CenterEnd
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

