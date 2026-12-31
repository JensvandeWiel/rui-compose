package com.rotaros.rui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.clearAndSetSemantics
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem

/** One row as a system's own list takes it, under the heading of its group. */
internal class NativeRow(
    val label: String,
    val icon: ImageVector,
    val group: String?,
) {
    var current = false
    var onClick: () -> Unit = {}
}

internal val LocalNativeRows = compositionLocalOf<MutableList<NativeRow>?> { null }

internal val LocalNativeGroup = compositionLocalOf<String?> { null }

/** The system's own sheet with a list, shown for as long as this is composed. */
@Composable
internal expect fun NativeSheet(
    title: String,
    rows: List<NativeRow>,
    onClose: () -> Unit,
)

/** Adds a row to the system's sheet for as long as the caller is shown. */
@Composable
internal fun NativeRowEntry(
    label: String,
    icon: ImageVector,
    current: Boolean,
    onClick: () -> Unit,
) {
    val rows = LocalNativeRows.current ?: return
    val group = LocalNativeGroup.current
    val row = remember(label, icon, group) { NativeRow(label, icon, group) }
    SideEffect {
        row.current = current
        row.onClick = onClick
    }
    DisposableEffect(rows, row) {
        rows.add(row)
        onDispose { rows.remove(row) }
    }
}

/** What has no tab, in the system's sheet. Only items get there; other things in the sidebar do not. */
@Composable
internal fun NativeMore(
    slots: ShellSlots,
    state: SidebarState,
    count: TabCount,
) {
    if (!state.open) return
    val rows = remember { mutableStateListOf<NativeRow>() }
    val context = SidebarContext(state, collapsed = false, inDrawer = true, ItemPlace.Native, count)
    // Composed only so that the items tell what they are; none of them draws here.
    Box(Modifier.size(rem(0f)).clipToBounds().clearAndSetSemantics {}) {
        CompositionLocalProvider(LocalSidebar provides context, LocalNativeRows provides rows) {
            slots.sidebar?.invoke()
            slots.footer?.invoke()
        }
    }
    NativeSheet(RuiTheme.labels.more, rows) { state.open = false }
}
