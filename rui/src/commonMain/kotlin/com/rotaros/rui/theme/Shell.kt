package com.rotaros.rui.theme

import androidx.compose.ui.graphics.Color

/**
 * The colours of the frame of an app around its page: dark in both modes, in the hue of [brand]. Components inside
 * the frame take them as their theme.
 */
public fun shellColors(brand: Color = darkColors().accent): RuiColors {
    val (_, chroma, hue) = brand.toOklch()
    val background = oklch(0.18f, 0.01f, hue)
    val foreground = oklch(0.95f, 0.005f, hue)
    val accent = oklch(0.8f, chroma, hue)
    val onAccent = if (accent.toOklch().first > ON_ACCENT_FLIP) 0f else 1f
    return darkColors().copy(
        background = background,
        surface = background,
        surfaceRaised = mix(foreground, RuiColors.TINT_HOVER, background),
        border = oklch(0.37f, 0.012f, hue),
        borderStrong = oklch(0.62f, 0.02f, hue),
        foreground = foreground,
        mutedForeground = oklch(0.81f, 0.01f, hue),
        accent = accent,
        accentDecor = accent,
        accentForeground = oklch(onAccent, 0f, 0f),
    )
}

private const val ON_ACCENT_FLIP = 0.57f
