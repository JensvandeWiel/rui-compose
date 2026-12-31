package com.rotaros.rui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/** The colour tokens, with the roles of the React library's `tokens.css`. */
@Immutable
public data class RuiColors(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val surfaceRaised: Color,
    val border: Color,
    val borderStrong: Color,
    val borderStrongOnTint: Color,
    val foreground: Color,
    val mutedForeground: Color,
    val accent: Color,
    val accentForeground: Color,
    val accentDecor: Color,
    val success: Color,
    val warning: Color,
    val warningForeground: Color,
    val error: Color,
    val successTint: Color,
    val warningTint: Color,
    val errorTint: Color,
    val chart: List<Color>,
    val codeKeyword: Color,
    val codeString: Color,
    val codeNumber: Color,
    val codeFunction: Color,
    val backdrop: Color,
    val fieldTint: Float,
) {
    /** The accent a step darker, for a filled control under the pointer. */
    val accentHover: Color
        get() {
            val (lightness, chroma, hue) = accent.toOklch()
            return oklch(lightness - HOVER_STEP, chroma, hue)
        }

    /** A tint of the text colour, for a control under the pointer. */
    val hoverTint: Color get() = foreground.copy(alpha = TINT_HOVER)

    /** Also for what stands on the accent: black or white, whichever it can be read in. */
    public fun withAccent(accent: Color): RuiColors =
        copy(accent = accent, accentDecor = accent, accentForeground = onAccent(accent))

    public companion object {
        public const val TINT_HOVER: Float = 0.08f
        public const val TINT_SELECTED: Float = 0.12f
        public const val TINT_STRONG: Float = 0.20f
        private const val HOVER_STEP = 0.07f
    }
}
