package com.rotaros.rui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch

private const val LINGER = 800L
internal const val SCROLLBAR_SHOWN: String = "scrollbar"
internal const val SCROLLBAR_HIDDEN: String = "scrollbar-hidden"

/**
 * The thumb over the content of a [ScrollArea]; nothing when everything fits. It shows when [wanted], and for a moment
 * after the content moved.
 */
@Composable
internal fun Scrollbar(
    state: ScrollState,
    orientation: Orientation,
    wanted: Boolean,
    modifier: Modifier,
) {
    Scrollbar(remember(state) { state.position() }, orientation, wanted, modifier)
}

/** Where a scrolling thing is, in pixels, as a [Scrollbar] needs it. */
internal interface ScrollPosition {
    val value: Int
    val maxValue: Int
    val viewportSize: Int

    suspend fun scrollTo(value: Int)
}

private fun thumbLength(
    state: ScrollPosition,
    track: Float,
    shortest: Float,
): Float {
    val shown = state.viewportSize.toFloat() / (state.maxValue + state.viewportSize)
    return (track * shown).coerceAtLeast(shortest.coerceAtMost(track))
}

private fun ScrollState.position(): ScrollPosition {
    val state = this
    return object : ScrollPosition {
        override val value get() = state.value
        override val maxValue get() = state.maxValue
        override val viewportSize get() = state.viewportSize

        override suspend fun scrollTo(value: Int) {
            state.scrollTo(value)
        }
    }
}

@Composable
internal fun Scrollbar(
    state: ScrollPosition,
    orientation: Orientation,
    wanted: Boolean,
    modifier: Modifier,
) {
    if (state.maxValue == 0 || state.maxValue == Int.MAX_VALUE) return
    val upright = orientation == Orientation.Vertical
    val color = RuiTheme.colors.borderStrong
    val scope = rememberCoroutineScope()
    var moving by remember { mutableStateOf(false) }
    var dragging by remember { mutableStateOf(false) }
    LaunchedEffect(state) {
        snapshotFlow { state.value }.drop(1).collectLatest {
            moving = true
            delay(LINGER)
            moving = false
        }
    }
    val shown = wanted || moving || dragging
    val alpha by animateFloatAsState(if (shown) 1f else 0f, RuiTheme.motion.spec(), label = "scrollbar")
    val thickness = rem(0.75f)
    // So that the thumb of a very long list can still be seen and taken.
    val shortest = rem(2f)
    Box(modifier) {
        val track =
            if (upright) {
                Modifier.align(Alignment.CenterEnd).width(thickness).fillMaxHeight()
            } else {
                Modifier.align(Alignment.BottomCenter).height(thickness).fillMaxWidth()
            }
        // Hidden, it lets clicks through to what lies under it.
        val drag =
            if (!shown) {
                Modifier
            } else {
                Modifier.pointerInput(state, upright) {
                    detectDragGestures(
                        onDragStart = { dragging = true },
                        onDragEnd = { dragging = false },
                        onDragCancel = { dragging = false },
                    ) { change, drag ->
                        change.consume()
                        val length = if (upright) size.height else size.width
                        val distance = (if (upright) drag.y else drag.x)
                        val room = length - thumbLength(state, length.toFloat(), shortest.toPx())
                        val ratio = state.maxValue / room.coerceAtLeast(1f)
                        scope.launch { state.scrollTo((state.value + distance * ratio).toInt()) }
                    }
                }
            }
        Box(
            track
                .testTag(if (shown) SCROLLBAR_SHOWN else SCROLLBAR_HIDDEN)
                .alpha(alpha)
                .drawBehind {
                    val length = if (upright) size.height else size.width
                    val thumb = thumbLength(state, length, shortest.toPx())
                    val start = (length - thumb) * state.value / state.maxValue
                    val across = (if (upright) size.width else size.height) / 2
                    drawRoundRect(
                        color,
                        topLeft = if (upright) Offset(across / 2, start) else Offset(start, across / 2),
                        size = if (upright) Size(across, thumb) else Size(thumb, across),
                        cornerRadius = CornerRadius(across),
                    )
                }.then(drag),
        )
    }
}
