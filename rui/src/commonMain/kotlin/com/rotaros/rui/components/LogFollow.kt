package com.rotaros.rui.components

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import com.rotaros.rui.terminal.BufferedLine

/**
 * Keeps [list] at the end while following, and gives the number of lines that came while it is not. Scrolling away
 * from the end stops following; scrolling back starts it again.
 */
@Composable
internal fun rememberUnseen(
    list: LazyListState,
    lines: List<BufferedLine>,
    follow: Boolean,
    onFollowChange: (Boolean) -> Unit,
    /** Whether the end of what is shown is the end of the log, so that reaching it follows again. */
    atLastPage: Boolean = true,
    /** Whether something follows the lines, which is then the end. */
    tail: Boolean = false,
): Int {
    val last = lines.lastOrNull()?.id ?: -1
    var seen by remember { mutableStateOf(last) }
    if (follow) seen = last
    val change by rememberUpdatedState(onFollowChange)
    val lastPage by rememberUpdatedState(atLastPage)

    LaunchedEffect(follow, last, lines.size) {
        val end = if (tail) lines.size else lines.lastIndex
        if (follow && end >= 0) list.scrollToItem(end)
    }
    LaunchedEffect(list) {
        var index = 0
        var offset = 0
        snapshotFlow {
            Triple(list.firstVisibleItemIndex, list.firstVisibleItemScrollOffset, list.canScrollForward)
        }.collect { (nextIndex, nextOffset, more) ->
            // Only a move up by hand is someone leaving; lines that are added or dropped are not.
            val up = nextIndex < index || nextIndex == index && nextOffset < offset
            if (!more) {
                if (lastPage) change(true)
            } else if (up && list.isScrollInProgress) {
                change(false)
            }
            index = nextIndex
            offset = nextOffset
        }
    }
    return if (follow) 0 else lines.count { it.id > seen }
}
