package com.linkly.idlescreen.phone.app

import androidx.compose.runtime.MutableState

/**
 * Represents a single secondary screen entry pushed by a module.
 */
data class SecondaryScreenEntry(
    val ownerId: String,
    val node: RenderNode,
    val removeOnExit: Boolean
)

/**
 * Simple stack-based controller for managing secondary screens.
 * The top-most entry is considered the active secondary screen.
 */
class SecondaryScreenController(private val entriesState: MutableState<List<SecondaryScreenEntry>>) {
    private var entries: List<SecondaryScreenEntry>
        get() = entriesState.value
        set(value) { entriesState.value = value }

    /** Push a new secondary screen for the given owner. */
    fun addSecondaryScreen(ownerId: String, node: RenderNode, removeOnExit: Boolean = true) {
        entries = entries + SecondaryScreenEntry(ownerId = ownerId, node = node, removeOnExit = removeOnExit)
    }

    /**
     * Update the stored RenderNode for all entries owned by [ownerId] without
     * changing which entry is currently active. This lets a module prepare
     * its next view while another module’s secondary screen is in front.
     */
    fun updateSecondaryScreen(ownerId: String, node: RenderNode) {
        entries = entries.map { entry ->
            if (entry.ownerId == ownerId) entry.copy(node = node) else entry
        }
    }

    /** Remove the most-recent secondary screen owned by [ownerId]. */
    fun removeSecondaryScreen(ownerId: String) {
        val current = entries
        val idx = current.indexOfLast { it.ownerId == ownerId }
        if (idx >= 0) {
            entries = current.toMutableList().also { it.removeAt(idx) }
        }
    }

    /** Remove all secondary screens for [ownerId] that are marked [removeOnExit]. */
    fun removeOnExit(ownerId: String) {
        entries = entries.filterNot { it.ownerId == ownerId && it.removeOnExit }
    }

    /** Clear all secondary screens. */
    fun clearAll() {
        entries = emptyList()
    }

    /** The top-most active secondary screen, or null if none. */
    val activeEntry: SecondaryScreenEntry?
        get() = entries.lastOrNull()
}
