package com.linkly.idlescreen.phone.app

import androidx.compose.runtime.Composable

/**
 * Abstraction for rendering the app launcher UI from IdleScreen.
 * Idle depends on this interface instead of a concrete implementation
 * so different launcher UIs or fakes can be plugged in.
 */
interface LauncherHost {
    @Composable
    fun LauncherSurface(
        launcherEntries: Map<String, LauncherEntry>,
        launchBarState: LaunchBarPayload?,
        asset: (String?) -> String?,
        onDismiss: () -> Unit,
        dispatch: (Action?) -> Unit
    )
}
