package com.linkly.idlescreen.phone.app

import android.app.Presentation
import android.content.Context
import android.os.Bundle
import android.view.Display
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.MutableState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.linkly.idlescreen.phone.plugin.BaseModule.Companion.LocalDispatch
import com.linkly.idlescreen.phone.plugin.BaseModule.Companion.LocalTheme
import com.linkly.idlescreen.phone.plugin.PluginManager

/**
 * Secondary-display Presentation that renders the active secondary-screen RenderNode.
 *
 * This is the "real" implementation of the secondary screen for devices that expose
 * a Presentation display (DISPLAY_CATEGORY_PRESENTATION).
 */
class SecondaryDisplayPresentation(
    context: Context,
    display: Display,
    private val idleTheme: IdleScreenLayout,
    private val activeContentState: MutableState<SecondaryScreenContent?>,
    private val dispatch: (Action?) -> Unit,
) : Presentation(context, display) {

    /**
     * Compose on a Presentation doesn't automatically get the Activity's ViewTreeLifecycleOwner.
     * We provide a minimal Lifecycle + SavedState owner so Compose can create a lifecycle-aware recomposer.
     */
    private val viewTreeOwner = object : LifecycleOwner, SavedStateRegistryOwner {
        private val lifecycleRegistry = LifecycleRegistry(this)
        private val savedStateController = SavedStateRegistryController.create(this)

        override val lifecycle: Lifecycle get() = lifecycleRegistry
        override val savedStateRegistry: SavedStateRegistry get() = savedStateController.savedStateRegistry

        fun performCreate(savedInstanceState: Bundle?) {
            savedStateController.performRestore(savedInstanceState)
            lifecycleRegistry.currentState = Lifecycle.State.CREATED
        }

        fun performStart() {
            lifecycleRegistry.currentState = Lifecycle.State.STARTED
        }

        fun performResume() {
            lifecycleRegistry.currentState = Lifecycle.State.RESUMED
        }

        fun performStop() {
            lifecycleRegistry.currentState = Lifecycle.State.CREATED
        }

        fun performDestroy() {
            lifecycleRegistry.currentState = Lifecycle.State.DESTROYED
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewTreeOwner.performCreate(savedInstanceState)

        val composeView = ComposeView(context).apply {
            // Important: tie composition to the window lifecycle of this Presentation.
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)

            // Attach required owners so Compose can find them via ViewTree* lookups.
            setViewTreeLifecycleOwner(viewTreeOwner)
            setViewTreeSavedStateRegistryOwner(viewTreeOwner)

            setContent {
                val widgets: List<WidgetPayload> =
                    (activeContentState.value as? SecondaryScreenContent.Grid)?.widgets.orEmpty()

                SecondaryDisplayContent(
                    theme = idleTheme,
                    widgets = widgets,
                    dispatch = dispatch,
                )
            }
        }

        setContentView(composeView)
    }

    override fun onStart() {
        super.onStart()
        viewTreeOwner.performStart()
    }

    override fun onStop() {
        viewTreeOwner.performStop()
        super.onStop()
    }

    override fun onDetachedFromWindow() {
        viewTreeOwner.performDestroy()
        super.onDetachedFromWindow()
    }
}

@Composable
private fun SecondaryDisplayContent(
    theme: IdleScreenLayout,
    widgets: List<WidgetPayload>,
    dispatch: (Action?) -> Unit,
) {
    val colorScheme = theme.toMaterialColorScheme()
    val typography = theme.toMaterialTypography()

    MaterialTheme(colorScheme = colorScheme, typography = typography) {
        Surface {
            CompositionLocalProvider(
                LocalTheme provides theme,
                LocalDispatch provides dispatch,
            ) {
                if (widgets.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize())
                } else {
                    WidgetGrid(
                        theme = theme,
                        widgets = widgets,
                        useSecondaryScreen = true
                    )
                }
            }
        }
    }
}

/** Public wrapper so non-WidgetGrid callers (like the secondary display) can render a RenderNode. */
@Composable
fun RenderNodeOnSecondaryDisplay(
    node: RenderNode,
    theme: IdleScreenLayout,
    asset: (String?) -> String?,
    dispatch: (Action?) -> Unit,
) {
    // Delegate to the existing render pipeline.
    // This function lives in this file so it can be imported from anywhere.
    com.linkly.idlescreen.phone.app.WidgetGridRenderNodeViewBridge(node, theme, asset, dispatch)
}
