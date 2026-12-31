package com.rotaros.rui.foundation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * One Tab stop for a row or column of items, with the arrow keys moving between them, as radios, tabs and menus
 * work. Items are told by their index.
 */
public class Roving internal constructor(
    private val scope: CoroutineScope,
) {
    private val requesters = mutableMapOf<Int, FocusRequester>()
    private var moved by mutableStateOf<Int?>(null)
    internal var count: Int = 0
    internal var tabStop: Int = 0
    internal var enabled: (Int) -> Boolean = { true }
    internal var onMove: (Int) -> Unit = {}

    internal fun requester(index: Int): FocusRequester = requesters.getOrPut(index) { FocusRequester() }

    internal fun stop(): Int = moved ?: tabStop

    internal fun forget() {
        moved = null
    }

    /** Moves focus to [index], after the frame that lets it take focus. */
    public fun focus(index: Int) {
        moved = index
        onMove(index)
        scope.launch {
            withFrameNanos {}
            requester(index).requestFocus()
        }
    }

    internal fun step(
        from: Int,
        by: Int,
    ) {
        var index = from
        repeat(count) {
            index = (index + by).mod(count)
            if (enabled(index)) return focus(index)
        }
    }
}

@Composable
public fun rememberRoving(
    count: Int,
    tabStop: Int,
    enabled: (Int) -> Boolean = { true },
    onMove: (Int) -> Unit = {},
): Roving {
    val scope = rememberCoroutineScope()
    val roving = remember { Roving(scope) }
    if (roving.tabStop != tabStop) roving.forget()
    roving.count = count
    roving.tabStop =
        if (tabStop in 0 until count && enabled(tabStop)) tabStop else (0 until count).firstOrNull(enabled) ?: 0
    roving.enabled = enabled
    roving.onMove = onMove
    return roving
}

/** One item of a [Roving] group. Put it before the `clickable` of the item. */
@Composable
public fun Modifier.rovingItem(
    roving: Roving,
    index: Int,
    horizontal: Boolean = true,
    vertical: Boolean = true,
): Modifier {
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    return onPreviewKeyEvent {
        if (it.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
        val forward = if (rtl) Key.DirectionLeft else Key.DirectionRight
        val back = if (rtl) Key.DirectionRight else Key.DirectionLeft
        when {
            horizontal && it.key == forward || vertical && it.key == Key.DirectionDown -> roving.step(index, 1)
            horizontal && it.key == back || vertical && it.key == Key.DirectionUp -> roving.step(index, -1)
            it.key == Key.MoveHome -> roving.step(roving.count - 1, 1)
            it.key == Key.MoveEnd -> roving.step(0, -1)
            else -> return@onPreviewKeyEvent false
        }
        true
    }.focusRequester(roving.requester(index))
        .focusProperties { canFocus = roving.stop() == index }
}
