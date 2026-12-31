package com.rotaros.rui.components

import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalDensity
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.ScrollbarVisibility
import kotlinx.coroutines.launch

/**
 * The [ScrollArea] for a `LazyColumn` in [content], which gets the same [state]. Rows out of view are not measured, so
 * with rows of very different heights the thumb is an estimate.
 */
@Composable
public fun ScrollArea(
    state: LazyListState,
    modifier: Modifier = Modifier,
    label: String? = null,
    fade: Boolean = true,
    scrollbar: ScrollbarVisibility = RuiTheme.scrollbars,
    content: @Composable BoxScope.() -> Unit,
) {
    val scope = rememberCoroutineScope()
    val step = with(LocalDensity.current) { step() }
    val position = remember(state) { state.position() }
    ScrollFrame(modifier, label, scrollbar, onKey = { event ->
        val distance =
            when (event.key) {
                Key.DirectionDown -> step
                Key.DirectionUp -> -step
                Key.PageDown -> position.viewportSize
                Key.PageUp -> -position.viewportSize
                else -> 0
            }
        val used = event.type == KeyEventType.KeyDown && distance != 0 && position.maxValue > 0
        if (used) scope.launch { position.scrollTo(position.value + distance) }
        used
    }) { shown ->
        val faded =
            if (!fade) {
                Modifier
            } else {
                Modifier.edgeFade(
                    Orientation.Vertical,
                    before = { if (state.reversed) state.canScrollForward else state.canScrollBackward },
                    after = { if (state.reversed) state.canScrollBackward else state.canScrollForward },
                )
            }
        Box(faded, propagateMinConstraints = true, content = content)
        Scrollbar(position, Orientation.Vertical, shown.right, Modifier.matchParentSize())
    }
}

private val LazyListState.reversed: Boolean get() = layoutInfo.reverseLayout

/** A lazy list for a scrollbar. The size of the rows out of view is taken to be that of those in view. */
internal fun LazyListState.position(): ScrollPosition {
    val list = this
    return object : ScrollPosition {
        private val row: Float
            get() {
                val shown = list.layoutInfo.visibleItemsInfo
                if (shown.isEmpty()) return 0f
                return shown.sumOf { it.size }.toFloat() / shown.size + list.layoutInfo.mainAxisItemSpacing
            }
        override val viewportSize: Int get() = list.layoutInfo.viewportSize.height
        override val maxValue: Int
            get() {
                if (!list.canScrollForward && !list.canScrollBackward) return 0
                val info = list.layoutInfo
                val padding = info.beforeContentPadding + info.afterContentPadding - info.mainAxisItemSpacing
                return (row * info.totalItemsCount + padding - viewportSize).toInt().coerceAtLeast(1)
            }

        // From the start of the list, which a reversed one has at the bottom.
        private val travelled: Int
            get() {
                if (!list.canScrollForward) return maxValue
                val at = (list.firstVisibleItemIndex * row + list.firstVisibleItemScrollOffset).toInt()
                return at.coerceIn(0, maxValue)
            }
        override val value: Int get() = if (list.reversed) maxValue - travelled else travelled

        override suspend fun scrollTo(value: Int) {
            val distance = (value - this.value).toFloat()
            list.scrollBy(if (list.reversed) -distance else distance)
        }
    }
}
