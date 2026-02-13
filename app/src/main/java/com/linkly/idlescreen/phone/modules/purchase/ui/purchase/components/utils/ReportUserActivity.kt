package com.linkly.idlescreen.phone.modules.purchase.ui.purchase.components.utils

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.changedToUp
import androidx.compose.ui.input.pointer.pointerInput

fun Modifier.reportUserActivity(onActivity: () -> Unit): Modifier =
    composed {
        val activity by rememberUpdatedState(onActivity)

        this
            .pointerInput(Unit) {
                awaitEachGesture {
                    activity()
                    while (true) {
                        val e = awaitPointerEvent()
                        activity()
                        if (e.changes.all { it.changedToUp() || !it.pressed }) break
                    }
                }
            }.onKeyEvent {
                activity()
                false
            }.nestedScroll(
                object : NestedScrollConnection {
                    override fun onPreScroll(
                        available: Offset,
                        source: NestedScrollSource,
                    ): Offset {
                        if (available != Offset.Zero) activity()
                        return Offset.Zero
                    }

                    override fun onPostScroll(
                        consumed: Offset,
                        available: Offset,
                        source: NestedScrollSource,
                    ): Offset {
                        if (consumed != Offset.Zero || available != Offset.Zero) activity()
                        return Offset.Zero
                    }
                },
            )
    }
