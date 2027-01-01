package com.rotaros.rui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.rotaros.rui.theme.RuiTheme

/**
 * Where the mark of the chosen item is. It slides only when [chosen] changes: on the first layout, and when the
 * items move, it is there at once. [target] is null until the item has been placed.
 */
@Composable
internal fun slid(
    chosen: Int,
    target: Float?,
): Float {
    val at = remember { Animatable(0f) }
    var last by remember { mutableStateOf<Int?>(null) }
    val spec = RuiTheme.motion.spec<Float>()
    LaunchedEffect(chosen, target) {
        if (target == null) return@LaunchedEffect
        val slide = last != null && (last != chosen || at.isRunning)
        last = chosen
        if (slide) at.animateTo(target, spec) else at.snapTo(target)
    }
    val still = last == null || (last == chosen && !at.isRunning)
    return if (still && target != null) target else at.value
}
