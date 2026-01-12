package com.linkly.idlescreen.phone.app

import androidx.compose.runtime.Composable
import com.linkly.idlescreen.phone.components.AppLauncher
import com.linkly.idlescreen.phone.idle.Action
import com.linkly.idlescreen.phone.idle.LaunchBarItem
import com.linkly.idlescreen.phone.idle.LaunchBarPayload

public data class LauncherEntry(val label: String, val icon: String?)

/**
 * Default launcher implementation that preserves the existing behaviour
 * using the AppLauncher composable.
 */
object DefaultLauncherHost : LauncherHost {
    @Composable
    override fun LauncherSurface(
        launcherEntries: Map<String, LauncherEntry>,
        launchBarState: LaunchBarPayload?,
        asset: (String?) -> String?,
        onDismiss: () -> Unit,
        dispatch: (Action?) -> Unit
    ) {
        val entriesList = launcherEntries.values.toList()
        if (entriesList.isNotEmpty()) {
            val items = entriesList.map { entry ->
                LaunchBarItem(
                    id = entry.label,
                    appId = entry.label,
                    icon = entry.icon ?: "icons/apps.png",
                    label = entry.label,
                    badge = null,
                    onClick = Action(type = com.linkly.idlescreen.phone.idle.ActionType.LAUNCH_APP, appId = entry.label)
                )
            }
            AppLauncher(
                launchBar = LaunchBarPayload(items = items),
                asset = asset,
                onDismiss = onDismiss,
                onLaunch = { action ->
                    onDismiss()
                    dispatch(action)
                }
            )
        } else {
            launchBarState?.let { lb ->
                AppLauncher(
                    launchBar = lb,
                    asset = asset,
                    onDismiss = onDismiss,
                    onLaunch = { action ->
                        onDismiss()
                        dispatch(action)
                    }
                )
            }
        }
    }
}
