package com.rotaros.rui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.colorspace.ColorSpaces
import androidx.compose.ui.graphics.lerp
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

private const val DEGREES = 180f

/** CSS `oklch()`: lightness 0 to 1, chroma, and hue in degrees. */
public fun oklch(
    lightness: Float,
    chroma: Float,
    hue: Float,
    alpha: Float = 1f,
): Color {
    val radians = hue * (PI.toFloat() / DEGREES)
    return Color(lightness, chroma * cos(radians), chroma * sin(radians), alpha, ColorSpaces.Oklab)
        .convert(ColorSpaces.Srgb)
}

/** CSS `color-mix(in oklab, color share, base)`. */
public fun mix(
    color: Color,
    share: Float,
    base: Color,
): Color = lerp(base, color, share)

/** Lightness, chroma and hue of a colour. */
public fun Color.toOklch(): Triple<Float, Float, Float> {
    val lab = convert(ColorSpaces.Oklab)
    val a = lab.component2()
    val b = lab.component3()
    val hue = atan2(b, a) * (DEGREES / PI.toFloat())
    return Triple(lab.component1(), sqrt(a * a + b * b), (hue + 2 * DEGREES) % (2 * DEGREES))
}

/** The same lightness and chroma at another hue. */
public fun Color.shiftHue(degrees: Float): Color {
    val (lightness, chroma, hue) = toOklch()
    return oklch(lightness, chroma, hue + degrees, alpha)
}
