package com.rotaros.rui.components

import androidx.compose.runtime.compositionLocalOf

/** What the items of a sidebar get from the shell around them. */
internal class SidebarContext(
    val state: SidebarState,
    /** Only icons show; never so in the drawer. */
    val collapsed: Boolean,
    val inDrawer: Boolean,
    val place: ItemPlace = ItemPlace.Side,
    val count: TabCount? = null,
) {
    /** A page was chosen, which closes the drawer or sheet. */
    fun chosen() {
        state.open = false
    }
}

internal val LocalSidebar = compositionLocalOf<SidebarContext> { error("Put this in an AppShell") }

/** Counts the groups of one list, to draw a line between them. */
internal class GroupCounter {
    var count = 0
}

internal val LocalGroups = compositionLocalOf { GroupCounter() }
