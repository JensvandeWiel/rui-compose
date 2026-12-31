package com.rotaros.rui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private const val ROOT = 16f

/** CSS `rem`: 16dp times the user's font scale, so sizes follow the text. */
@Composable
@ReadOnlyComposable
public fun rem(value: Float): Dp = (value * ROOT * LocalDensity.current.fontScale).dp

/** Control sizes. */
public enum class ControlSize(
    internal val height: Float,
) {
    Xs(1.75f),
    Sm(2.25f),
    Md(2.75f),
    Lg(3.25f),
}

public object Metrics {
    public val icon: Dp @Composable get() = rem(1f)
    public val border: Dp @Composable get() = rem(0.0625f)
    public val borderThick: Dp @Composable get() = rem(0.125f)
    public val focusWidth: Dp @Composable get() = rem(0.125f)
    public val focusOffset: Dp @Composable get() = rem(0.125f)
    public const val DISABLED_ALPHA: Float = 0.45f

    @Composable
    public fun control(size: ControlSize): Dp = rem(size.height)
}

private const val RADIUS = 0.625f

/** Every corner follows from one radius, as in the React library. */
public object Radius {
    public val sm: RoundedCornerShape @Composable get() = RoundedCornerShape(rem(RADIUS * 0.6f))
    public val md: RoundedCornerShape @Composable get() = RoundedCornerShape(rem(RADIUS))
    public val lg: RoundedCornerShape @Composable get() = RoundedCornerShape(rem(RADIUS * 1.6f))
    public val xl: RoundedCornerShape @Composable get() = RoundedCornerShape(rem(RADIUS * 2.4f))
    public val panel: RoundedCornerShape @Composable get() = RoundedCornerShape(rem(RADIUS * 2f))
    public val card: RoundedCornerShape @Composable get() = RoundedCornerShape(rem(RADIUS * 2.8f))
    public val full: RoundedCornerShape = RoundedCornerShape(percent = 50)
}
