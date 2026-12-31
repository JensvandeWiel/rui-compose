package com.rotaros.rui.components

import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import kotlin.math.round

private const val PAGE = 10
private const val PRECISION = 1e9

internal class SliderRange(
    val min: Double,
    val max: Double,
    val step: Double,
) {
    val steps: Int get() = (((max - min) / step).toInt() - 1).coerceAtLeast(0)

    fun fraction(value: Double): Float = if (max > min) ((value - min) / (max - min)).toFloat().coerceIn(0f, 1f) else 0f

    fun at(fraction: Float): Double = if (fraction >= 1f) max else snap(min + fraction.coerceAtLeast(0f) * (max - min))

    // Rounded, so that steps of 0.1 do not show as 0.30000000000000004.
    fun snap(value: Double): Double {
        val stepped = min + round((value - min) / step) * step
        return (round(stepped * PRECISION) / PRECISION).coerceIn(min, max)
    }
}

/** A tap or a sideways drag picks the value under the pointer. A swipe up or down still scrolls the page. */
@Composable
internal fun Modifier.sliderPointer(
    range: SliderRange,
    thumb: Dp,
    mirrored: Boolean,
    focus: FocusRequester,
    set: (Double) -> Unit,
    finished: () -> Unit,
): Modifier {
    val scale by rememberUpdatedState(range)
    val change by rememberUpdatedState(set)
    val done by rememberUpdatedState(finished)

    fun pick(
        x: Float,
        width: Int,
        half: Float,
    ) {
        val along = (x - half) / (width - 2 * half)
        focus.requestFocus()
        change(scale.at(if (mirrored) 1 - along else along))
    }
    return pointerHoverIcon(PointerIcon.Hand)
        .pointerInput(mirrored) {
            detectTapGestures {
                pick(it.x, size.width, thumb.toPx() / 2)
                done()
            }
        }.pointerInput(mirrored) {
            detectHorizontalDragGestures(
                onDragStart = { pick(it.x, size.width, thumb.toPx() / 2) },
                onDragEnd = { done() },
                onDragCancel = { done() },
            ) { pointer, _ ->
                pointer.consume()
                pick(pointer.position.x, size.width, thumb.toPx() / 2)
            }
        }
}

@Composable
internal fun Modifier.sliderKeys(
    value: Double,
    range: SliderRange,
    mirrored: Boolean,
    set: (Double) -> Unit,
    finished: () -> Unit,
): Modifier {
    val current by rememberUpdatedState(value)
    return onKeyEvent {
        val forward = if (mirrored) Key.DirectionLeft else Key.DirectionRight
        val back = if (mirrored) Key.DirectionRight else Key.DirectionLeft
        val next =
            when (it.key) {
                forward, Key.DirectionUp -> range.snap(current + range.step)
                back, Key.DirectionDown -> range.snap(current - range.step)
                Key.PageUp -> range.snap(current + PAGE * range.step)
                Key.PageDown -> range.snap(current - PAGE * range.step)
                Key.MoveHome -> range.min
                Key.MoveEnd -> range.max
                else -> return@onKeyEvent false
            }
        // Saved on release, not at every repeat of a held key.
        if (it.type == KeyEventType.KeyDown) set(next) else finished()
        true
    }
}
