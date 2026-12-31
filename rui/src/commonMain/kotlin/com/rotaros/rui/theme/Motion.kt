package com.rotaros.rui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable

/** The durations and the one easing curve. All durations are 0 with reduced motion. */
@Immutable
public class RuiMotion(
    public val reduced: Boolean,
) {
    public val duration: Int = if (reduced) 0 else 150
    public val crossfade: Int = if (reduced) 0 else 250
    public val slide: Int = if (reduced) 0 else 300

    public fun <T> spec(millis: Int = duration): FiniteAnimationSpec<T> =
        if (millis == 0) snap() else tween(millis, easing = easing)

    public companion object {
        public val easing: CubicBezierEasing = CubicBezierEasing(0.2f, 0f, 0f, 1f)
    }
}

/** Whether the system asks for less motion. Desktop has no shared setting, so it says no. */
@Composable
public expect fun systemReducedMotion(): Boolean
