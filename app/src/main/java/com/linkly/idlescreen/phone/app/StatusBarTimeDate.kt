package com.linkly.idlescreen.phone.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.unit.sp
import com.linkly.idlescreen.phone.components.resolveThemeColor
import com.linkly.idlescreen.phone.components.toColor
import com.linkly.idlescreen.phone.components.toCompose
import kotlinx.coroutines.delay

@Composable
fun TimeDateBlock(
    theme: IdleScreenLayout,
    systemLine: SystemLine,
) {
    val timeLineStyle = theme.style.timeLine
    val dateLineStyle = theme.style.dateLine
    val systemLineStyle = theme.style.systemLine

    val sysAlign = systemLineStyle?.alignment ?: timeLineStyle.alignment

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = when (sysAlign) {
            IdleAlignment.START  -> Alignment.Start
            IdleAlignment.CENTER -> Alignment.CenterHorizontally
            IdleAlignment.END    -> Alignment.End
        }
    ) {
        val timeRow: @Composable () -> Unit = {
            systemLine.time?.takeIf { it.show }?.let {
                val ts = theme.resolveTextStyle(timeLineStyle.textStyleRef) ?: getDefaultTextStyle()
                var currentTime by remember { mutableStateOf("") }

                LaunchedEffect(Unit) {
                    val fmtPattern = timeLineStyle.timeFormat
                    val formatter = java.text.SimpleDateFormat(fmtPattern, java.util.Locale.getDefault())
                    while (true) {
                        currentTime = formatter.format(java.util.Date())
                        delay(1000L)
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    val (timeMain, timeSuffix) = remember(currentTime) {
                        val trimmed = currentTime.trim()
                        val lastSpace = trimmed.lastIndexOf(' ')
                        if (lastSpace > 0 && lastSpace < trimmed.lastIndex) {
                            val head = trimmed.substring(0, lastSpace)
                            val tail = trimmed.substring(lastSpace + 1)
                            if (tail.length in 1..3) head to tail else trimmed to ""
                        } else trimmed to ""
                    }

                    val annotated = remember(timeMain, timeSuffix, ts.fontSize, ts.color, ts.alpha, ts.fontWeight) {
                        // parse main style font size from Material-style string (e.g. "64sp")
                        val mainSizeSp = parseSpToInt(ts.fontSize, 32).toFloat()
                        val suffixSizeSp = mainSizeSp * 0.5f
                        AnnotatedString.Builder().apply {
                            append(timeMain)
                            if (timeSuffix.isNotEmpty()) {
                                append(" ")
                                pushStyle(
                                    SpanStyle(
                                        fontSize = suffixSizeSp.sp,
                                        fontWeight = ts.fontWeight.toCompose(),
                                        color = (theme.resolveThemeColor(ts.color) ?: ts.color.toColor())
                                            .copy(alpha = ts.alpha.toFloat())
                                    )
                                )
                                append(timeSuffix)
                                pop()
                            }
                        }.toAnnotatedString()
                    }

                    Text(
                        text = annotated,
                        fontSize = parseSpToInt(ts.fontSize, 32).sp,
                        fontWeight = ts.fontWeight.toCompose(),
                        color = (theme.resolveThemeColor(ts.color) ?: ts.color.toColor())
                            .copy(alpha = ts.alpha.toFloat())
                    )
                }
            }
        }

        val dateRow: @Composable () -> Unit = {
            systemLine.date?.takeIf { it.show }?.let {
                val ts = theme.resolveTextStyle(dateLineStyle.textStyleRef)
                    ?: getDefaultTextStyle()
                val formatter = remember {
                    java.text.SimpleDateFormat(
                        dateLineStyle.dateFormat,
                        java.util.Locale.getDefault()
                    )
                }
                val currentDate = remember { formatter.format(java.util.Date()) }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = when (dateLineStyle.alignment) {
                        IdleAlignment.START  -> Arrangement.Start
                        IdleAlignment.CENTER -> Arrangement.Center
                        IdleAlignment.END    -> Arrangement.End
                    }
                ) {
                    Text(
                        text = currentDate,
                        fontSize = parseSpToInt(ts.fontSize, 14).sp,
                        fontWeight = ts.fontWeight.toCompose(),
                        color = (theme.resolveThemeColor(ts.color) ?: ts.color.toColor())
                            .copy(alpha = ts.alpha.toFloat())
                    )
                }
            }
        }

        if (dateLineStyle.aboveTime == true) {
            dateRow()
            timeRow()
        } else {
            timeRow()
            if (dateLineStyle.aboveTime == false)
                dateRow()
        }
    }
}
