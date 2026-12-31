package com.rotaros.rui.components

import androidx.compose.foundation.ScrollState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem

private const val FADE = 1.25f

/** Fades the edges behind which there is more to scroll to. */
@Composable
internal fun Modifier.edgeFade(
    state: ScrollState,
    orientation: Orientation,
): Modifier =
    edgeFade(
        orientation,
        before = { state.value > 0 },
        after = { state.value < state.maxValue && state.maxValue != Int.MAX_VALUE },
    )

@Composable
internal fun Modifier.edgeFade(
    orientation: Orientation,
    before: () -> Boolean,
    after: () -> Boolean,
): Modifier {
    // Only the alpha of a mask counts.
    val solid = RuiTheme.colors.foreground
    val length = rem(FADE)
    return graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
        .drawWithContent {
            drawContent()
            val upright = orientation == Orientation.Vertical
            val end = if (upright) size.height else size.width
            val fade = length.toPx()

            fun mask(
                from: Float,
                to: Float,
                colors: List<Color>,
            ) {
                val brush =
                    if (upright) {
                        Brush.verticalGradient(colors, from, to)
                    } else {
                        Brush.horizontalGradient(colors, from, to)
                    }
                drawRect(brush, blendMode = BlendMode.DstIn)
            }
            // Outside its own stretch a gradient keeps its last colour, so the rest stays as it was.
            if (before()) mask(0f, fade, listOf(Color.Transparent, solid))
            if (after()) mask(end - fade, end, listOf(solid, Color.Transparent))
        }
}
