package com.rotaros.rui.components

import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalClipboard
import com.rotaros.rui.foundation.focusRing
import com.rotaros.rui.foundation.setText
import com.rotaros.rui.terminal.BufferedLine
import com.rotaros.rui.theme.Radius
import kotlinx.coroutines.launch

/** The lines chosen with the arrow keys, for who does not select with a mouse. */
@Stable
internal class LineCursor {
    var lines: List<BufferedLine> = emptyList()
    private var anchor by mutableStateOf<Long?>(null)
    private var head by mutableStateOf<Long?>(null)

    val chosen: LongRange
        get() {
            val from = anchor ?: return LongRange.EMPTY
            val to = head ?: from
            return minOf(from, to)..maxOf(from, to)
        }

    val text: String get() = lines.filter { it.id in chosen }.joinToString("\n") { it.plain }

    /** Moves a line up or down, keeping the start when [extend]. Gives the index moved to. */
    fun move(
        step: Int,
        extend: Boolean,
    ): Int? {
        if (lines.isEmpty()) return null
        val at = lines.indexOfFirst { it.id == head }
        val next = if (at < 0) lines.lastIndex else (at + step).coerceIn(0, lines.lastIndex)
        head = lines[next].id
        if (!extend || anchor == null) anchor = head
        return next
    }

    fun clear() {
        anchor = null
        head = null
    }
}

/** Focus, the arrow keys and Ctrl+C for the lines of a log. */
@Composable
internal fun Modifier.lineKeys(
    cursor: LineCursor,
    list: LazyListState,
    source: MutableInteractionSource,
): Modifier {
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()
    val shown = remember(list) { { index: Int -> list.layoutInfo.visibleItemsInfo.any { it.index == index } } }
    return onKeyEvent { event ->
        if (event.type != KeyEventType.KeyDown) return@onKeyEvent false
        val command = event.isCtrlPressed || event.isMetaPressed
        when {
            event.key == Key.DirectionUp || event.key == Key.DirectionDown -> {
                val step = if (event.key == Key.DirectionUp) -1 else 1
                val index = cursor.move(step, event.isShiftPressed) ?: return@onKeyEvent false
                if (!shown(index)) scope.launch { list.scrollToItem(index) }
            }
            command && event.key == Key.C && !cursor.chosen.isEmpty() ->
                scope.launch { clipboard.setText(cursor.text) }
            event.key == Key.Escape && !cursor.chosen.isEmpty() -> cursor.clear()
            else -> return@onKeyEvent false
        }
        true
    }.focusRing(source, Radius.sm, inset = true).focusable(interactionSource = source)
}
