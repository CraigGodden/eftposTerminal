package com.linkly.idlescreen.phone.components

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.linkly.idlescreen.phone.app.Action
import com.linkly.idlescreen.phone.app.BadgeDot
import com.linkly.idlescreen.phone.app.LauncherItem
import com.linkly.idlescreen.phone.app.SimpleIconOrEmoji

/**
 * Standalone App Launcher overlay composable, extracted from IdleRenderer.
 *
 * It renders a full-screen dimmed background, a centered card listing all
 * launch bar items, and delegates actions/clicks via callbacks instead of
 * touching IdleScreen state directly.
 */
@Composable
fun AppLauncher(
    //launchBar: LaunchBarPayload,
    launchBar: List<LauncherItem>,
    asset: (String?) -> String?,
    onDismiss: () -> Unit,
    onLaunch: (LauncherItem?) -> Unit
) {

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.7f))
            .clickable { onDismiss() },
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0xFF121212))
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Exclude any item whose label is exactly "Apps" (case-insensitive)

            launchBar
                .filter { item -> !item.label.equals("Apps", ignoreCase = true) }
                .forEach { item ->{
                }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                            .clickable {
                                onDismiss()
                                onLaunch(item)
                            },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val iconValue: String? =
                            if (item.icon.contains('/') || item.icon.contains('.')) {
                                val str = item.icon.trim()
                                asset(str) ?: str
                            } else {
                                item.icon
                            }
                        SimpleIconOrEmoji(iconValue = iconValue, size = 32.dp)
                        Spacer(Modifier.width(12.dp))
                        Text(
                            item.label ?: item.id,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White
                        )
                        Spacer(Modifier.weight(1f))
                    }


            }


//            launchBar.items
//                .filter { item -> item.label?.equals("Apps", ignoreCase = true) != true }
//                .forEach { item ->
//
//                    Log.d("AppLauncher", "Processing item: ${item}")
//
//                    Row(
//                        modifier = Modifier
//                            .fillMaxWidth()
//                            .padding(vertical = 8.dp)
//                            .clickable {
//                                onDismiss()
//                                onLaunch(item.onClick)
//                            },
//                        verticalAlignment = Alignment.CenterVertically
//                    ) {
//                        val iconValue: String? =
//                            if (item.icon.contains('/') || item.icon.contains('.')) {
//                                val str = item.icon.trim()
//                                asset(str) ?: str
//                            } else {
//                                item.icon
//                            }
//                        SimpleIconOrEmoji(iconValue = iconValue, size = 32.dp)
//                        Spacer(Modifier.width(12.dp))
//                        Text(
//                            item.label ?: item.id,
//                            fontSize = 16.sp,
//                            fontWeight = FontWeight.Medium,
//                            color = Color.White
//                        )
//                        Spacer(Modifier.weight(1f))
//                        item.badge?.let { BadgeDot(it.toString()) }
//                    }
//                }
        }
    }
}
