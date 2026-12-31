package com.rotaros.rui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.constrainHeight

/** Tabs of one width, except that a long label takes what the short ones can spare. */
@Composable
internal fun TabRow(
    space: Dp,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Layout(content, modifier) { measurables, constraints ->
        val gap = space.roundToPx()
        val room = constraints.maxWidth - gap * (measurables.size - 1).coerceAtLeast(0)
        val wanted = measurables.map { it.maxIntrinsicWidth(constraints.maxHeight) }
        val widths = tabWidths(wanted, room.coerceAtLeast(0))
        val tabs = measurables.mapIndexed { i, tab -> tab.measure(Constraints.fixedWidth(widths[i])) }
        val height = constraints.constrainHeight(tabs.maxOfOrNull { it.height } ?: 0)
        layout(constraints.maxWidth, height) {
            var x = 0
            for (tab in tabs) {
                tab.placeRelative(x, 0)
                x += tab.width + gap
            }
        }
    }
}

/** Shares [room] equally; a tab that [wanted] more than its share gets that, as far as the others leave it. */
internal fun tabWidths(
    wanted: List<Int>,
    room: Int,
): List<Int> {
    val widths = IntArray(wanted.size)
    var left = room
    var count = wanted.size
    // The widest first, so that what one takes lowers the share of those after it.
    for (i in wanted.indices.sortedByDescending { wanted[it] }) {
        val share = left / count
        widths[i] = maxOf(wanted[i], share).coerceAtMost(left)
        left -= widths[i]
        count--
    }
    return widths.toList()
}
