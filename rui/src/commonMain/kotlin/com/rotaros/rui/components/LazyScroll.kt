package com.rotaros.rui.components

import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.lazy.LazyListState

/** A lazy list for a scrollbar. The size of the rows out of view is taken to be that of those in view. */
internal fun LazyListState.position(): ScrollPosition {
    val list = this
    return object : ScrollPosition {
        private val row: Float
            get() {
                val shown = list.layoutInfo.visibleItemsInfo
                return if (shown.isEmpty()) 0f else shown.sumOf { it.size }.toFloat() / shown.size
            }
        override val viewportSize: Int get() = list.layoutInfo.viewportSize.height
        override val maxValue: Int
            get() = (row * list.layoutInfo.totalItemsCount - viewportSize).toInt().coerceAtLeast(0)
        override val value: Int
            get() {
                if (!list.canScrollForward) return maxValue
                val at = (list.firstVisibleItemIndex * row + list.firstVisibleItemScrollOffset).toInt()
                return at.coerceIn(0, maxValue)
            }

        override suspend fun scrollTo(value: Int) {
            list.scrollBy((value - this.value).toFloat())
        }
    }
}
