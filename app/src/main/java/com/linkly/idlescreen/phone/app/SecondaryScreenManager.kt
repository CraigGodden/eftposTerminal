package com.linkly.idlescreen.phone.app

import android.util.Log
import androidx.compose.runtime.MutableState

/**
 * Sealed content types for secondary screen.
 * Currently only Grid is supported, but this allows future expansion.
 */
sealed class SecondaryScreenContent {
    data class Grid(val widgets: List<WidgetPayload>) : SecondaryScreenContent()
}

/**
 * Represents a single secondary screen entry pushed by a module.
 * Always carries a RenderNode (do not change this back to sealed content).
 */
data class SecondaryScreenEntry(
    val ownerId: String,
    val screenName: String?,
    val node: RenderNode,
    val widgetWidth: Int = -1,
    val removeOnExit: Boolean
)



/**
 * Stack-based controller for managing secondary screens.
 * The top-most entry is considered the active secondary screen.
 */
class SecondaryScreenController(private val entriesState: MutableState<List<SecondaryScreenEntry>>) {
    private var entries: List<SecondaryScreenEntry>
        get() = entriesState.value
        set(value) { entriesState.value = value }

    private fun log(msg: String) {
        Log.d("SecondaryScreen", "${msg}; stackSize=${entries.size}; topOwner=${entries.lastOrNull()?.ownerId}")
    }

    /** Push a new secondary screen RenderNode for the given owner. */
    fun addSecondaryScreen(ownerId: String, node: RenderNode, removeOnExit: Boolean = true,
                           screenName: String? = null, width:Int =-1) {


        // TODO... update if already exists?
//        if (entries.any { it.ownerId == ownerId && it.screenName == screenName }) {
//            updateSecondaryScreen(ownerId, node, screenName)
//            return
//        }
            entries = entries + SecondaryScreenEntry(
                ownerId = ownerId,
                screenName = screenName,
                node = node,
                removeOnExit = removeOnExit,
                widgetWidth = width
            )
            log("add(node owner=$ownerId, removeOnExit=$removeOnExit)")
    }

    /** Update the stored RenderNode for all entries owned by [ownerId]. */
    fun updateSecondaryScreen(ownerId: String, node: RenderNode, screenName: String? = null) {
        val before = entries
        entries = entries.map { entry ->
            if (entry.ownerId == ownerId && (screenName == null || entry.screenName == screenName) ) {
                entry.copy(node = node)
            } else entry
        }
        if (before != entries) log("update(node owner=$ownerId)")
    }

    /**
     * Remove all secondary screens for [ownerId] that are marked removeOnExit.
     * Call this when a module exits/disables.
     */
    fun removeOnExit(ownerId: String) {
        val before = entries
        entries = entries.filterNot { it.ownerId == ownerId && it.removeOnExit }
        if (before != entries) log("removeOnExit(owner=$ownerId)")
    }

    /** Remove the most-recent secondary screen owned by [ownerId]. */
    fun removeSecondaryScreen(ownerId: String, screenName: String? = null) {
        val current = entries
        val idx = current.indexOfLast {
            it.ownerId == ownerId && (screenName == null || it.screenName == screenName)
        }
        if (idx >= 0) {
            entries = current.toMutableList().also { it.removeAt(idx) }
            log("remove(owner=$ownerId)")
        } else {
            log("remove(owner=$ownerId) - no-op (not found)")
        }
    }

    fun removeOnExitScreens() {
        entries = entries.filterNot { it.removeOnExit }
        log("removeOnExitScreens()")
    }

    /** Clear all secondary screens. */
    fun clearAll() {
        if (entries.isNotEmpty()) {
            entries = emptyList()
            log("clearAll()")
        }
    }

    /**
     * Build a single-item WidgetGrid list for the current active secondary screen.
     * Returns null when there is no active secondary screen.
     */
    fun buildWidgetGrid(
        showLastOnly: Boolean,
        section: WidgetSection = WidgetSection.SECONDARY_SCREEN,
        spanColumns: Int = -1,
    ): List<WidgetPayload> {
        val list = if (showLastOnly) {
            activeEntry?.let { listOf(it) }.orEmpty()
        } else {
            // Insertion order: first pushed -> last pushed
            entries
        }

        return list.mapIndexed { index, entry ->
            // Stable unique id per entry (not tied to index, so removals don't cause collisions).
            val widgetId = widgetIdFor(entry)
            WidgetPayload(
                appId = widgetId,
                render = entry.node,
                onClick = null,
                spanColumns = entry.widgetWidth.takeIf { it > 0 } ?: spanColumns,
                section = section,
                pinToTop = index == 0,
                pinToBottom = index == list.lastIndex,
                backgroundColor = null,
                showBorder = null,
            )
        }
    }

    /** The top-most active secondary screen entry, or null if none. */
    val activeEntry: SecondaryScreenEntry?
        get() = entries.lastOrNull()

    /**
     * Convenience: active secondary screen as WidgetGrid content (single widget).
     * This is what the secondary display should render.
     */
    fun buildGridContent(showLastOnly: Boolean): SecondaryScreenContent.Grid? {
        val widgets = buildWidgetGrid(showLastOnly = showLastOnly)
        return if (widgets.isEmpty()) null else SecondaryScreenContent.Grid(widgets)
    }

    /** Convenience: active node if present. */
    val activeNode: RenderNode?
        get() = activeEntry?.node

    private fun widgetIdFor(entry: SecondaryScreenEntry): String {
        // Stable id per pushed entry (as stable as ownerId + screenName + identity hash of the node instance).
        // This avoids WidgetGrid collisions when multiple secondary-screens exist and allows clean removal.
        val name = entry.screenName?.takeIf { it.isNotBlank() } ?: "default"
        val ident = System.identityHashCode(entry.node)
        return "__secondary_screen__:${entry.ownerId}:$name:$ident"
    }
}
