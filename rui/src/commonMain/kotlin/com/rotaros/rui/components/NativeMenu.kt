package com.rotaros.rui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.semantics.clearAndSetSemantics
import com.rotaros.rui.theme.rem

private class NativeItem {
    var entry by mutableStateOf(NativeMenuEntry(""))
    var onClick: () -> Unit = {}
}

/** Takes down what the items of a [Menu] are, in the order they are composed. */
internal class NativeMenuItems {
    private val items = mutableStateListOf<NativeItem>()
    private var section = 0
    private var heading: String? = null
    private var sections = 0

    val entries: List<NativeMenuEntry> get() = items.map { it.entry }

    fun pick(index: Int) {
        items.getOrNull(index)?.onClick?.invoke()
    }

    /** Starts the numbering again, before the items compose. */
    fun begin() {
        section = 0
        heading = null
        sections = 0
    }

    @Composable
    fun Item(
        entry: NativeMenuEntry,
        onClick: () -> Unit,
    ) {
        val item = remember { NativeItem() }
        val placed = entry.copy(section = section, heading = heading)
        SideEffect {
            item.entry = placed
            item.onClick = onClick
        }
        DisposableEffect(item) {
            items.add(item)
            onDispose { items.remove(item) }
        }
    }

    @Composable
    fun Section(
        label: String?,
        content: @Composable () -> Unit,
    ) {
        section = ++sections
        heading = label
        content()
        section = ++sections
        heading = null
    }

    fun divider() {
        section = ++sections
    }
}

/** The system's menu for the items in [content]. */
@Composable
internal fun NativeMenu(
    state: OpenState,
    modifier: Modifier,
    content: @Composable MenuScope.() -> Unit,
) {
    val items = remember { NativeMenuItems() }
    val scope = remember(state) { MenuScope(state, items) }
    // Composed only so that the items tell what they are; none of them draws.
    Box(Modifier.size(rem(0f)).clipToBounds().clearAndSetSemantics {}) {
        items.begin()
        scope.content()
    }
    NativeMenuAnchor(items.entries, items::pick, null, modifier)
}
