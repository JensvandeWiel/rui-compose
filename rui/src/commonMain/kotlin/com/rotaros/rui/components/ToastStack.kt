package com.rotaros.rui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.util.lerp
import androidx.compose.ui.zIndex
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.roundToInt

/** How many toasts of a folded stack are seen: the front one and the edges behind it. */
private const val LAYERS = 3

/**
 * The toasts above each other, newest at the bottom. Folded, the older ones are behind the newest with only an edge
 * of them showing; [open] slides them out. [card] draws one, and fades what is in it by the alpha it is given.
 */
@Composable
internal fun ToastStack(
    toasts: List<Toast>,
    open: Boolean,
    modifier: Modifier = Modifier,
    card: @Composable (Toast, content: () -> Float) -> Unit,
) {
    val motion = RuiTheme.motion
    val spread: State<Float> = animateFloatAsState(if (open) 1f else 0f, motion.spec(), label = "spread")
    // How many toasts are newer than each, sliding there when one comes or goes.
    val depths =
        toasts.mapIndexed { index, toast ->
            key(toast.id) {
                animateFloatAsState((toasts.lastIndex - index).toFloat(), motion.spec(), label = "depth")
            }
        }
    val gap = rem(0.5f)
    Layout(
        content = {
            toasts.forEachIndexed { index, toast ->
                key(toast.id) {
                    val depth = toasts.lastIndex - index
                    Box(
                        Modifier
                            .zIndex(-depth.toFloat())
                            // Toasts too deep in a folded stack are not seen.
                            .graphicsLayer { alpha = if (depth < LAYERS) 1f else spread.value },
                        propagateMinConstraints = true,
                    ) {
                        card(toast) { if (depth == 0) 1f else spread.value }
                    }
                }
            }
        },
        modifier = modifier,
    ) { measurables, constraints ->
        val width = constraints.maxWidth
        val step = gap.toPx()
        val wide = spread.value
        val natural = measurables.map { it.maxIntrinsicHeight(width) }
        val front = natural.lastOrNull() ?: 0

        // Where the bottom of the toast with this many newer ones is, above the bottom of the stack.
        fun rise(slot: Int): Float {
            val column = natural.takeLast(slot).sum() + step * slot
            return lerp(step * minOf(slot, LAYERS - 1), column, wide)
        }
        val placed: List<Triple<Placeable, Int, Int>> =
            measurables.mapIndexed { index, measurable ->
                val depth = depths[index].value
                val inset = (step * minOf(depth, LAYERS - 1f) * (1 - wide)).roundToInt()
                val height = lerp(front.toFloat(), natural[index].toFloat(), wide).roundToInt()
                val below = floor(depth).toInt()
                val above = ceil(depth).toInt()
                val bottom = lerp(rise(below), rise(above), depth - below).roundToInt()
                val placeable = measurable.measure(Constraints.fixed(width - 2 * inset, height))
                Triple(placeable, inset, bottom + height)
            }
        val total = placed.maxOfOrNull { it.third } ?: 0
        layout(width, total) {
            for ((placeable, inset, top) in placed) placeable.place(inset, total - top)
        }
    }
}
