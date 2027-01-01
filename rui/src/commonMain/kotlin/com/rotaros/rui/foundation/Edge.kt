package com.rotaros.rui.foundation

import androidx.compose.foundation.border
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp

// A 1px curve is only half covered in its pixels and fades, so it is laid down twice. Straight edges stay the same.
// A see-through colour would darken them too, so it is drawn once.
internal fun edgePasses(color: Color): Int = if (color.alpha < 1f) 1 else 2

/** A border whose round corners are as clear as its sides. */
internal fun Modifier.edge(
    width: Dp,
    color: Color,
    shape: Shape,
): Modifier = (1..edgePasses(color)).fold(this) { result, _ -> result.border(width, color, shape) }
