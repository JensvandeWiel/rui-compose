package com.rotaros.rui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import com.rotaros.rui.theme.Radius
import com.rotaros.rui.theme.RuiTheme

public enum class ButtonVariant { Primary, Accent, Outline, Ghost, Danger, Success, Warning, Error }

public enum class ButtonRadius { Sm, Md, Lg, Pill }

internal const val HOVER_ALPHA = 0.88f

internal class ButtonColors(
    val background: Color,
    val content: Color,
    val border: Color = Color.Unspecified,
    /** A filled button fades a little under the pointer; the others get a tint. */
    val fades: Boolean = true,
)

@Composable
internal fun ButtonRadius.shape(): Shape =
    when (this) {
        ButtonRadius.Sm -> Radius.sm
        ButtonRadius.Md -> Radius.md
        ButtonRadius.Lg -> Radius.lg
        ButtonRadius.Pill -> Radius.full
    }

@Composable
internal fun ButtonVariant.colors(hovered: Boolean): ButtonColors {
    val colors = RuiTheme.colors
    val tint = if (hovered) colors.hoverTint else colors.hoverTint.copy(alpha = 0f)
    return when (this) {
        ButtonVariant.Primary -> ButtonColors(colors.foreground, colors.background)
        ButtonVariant.Accent -> ButtonColors(colors.accent, colors.accentForeground)
        ButtonVariant.Outline -> ButtonColors(tint, colors.foreground, colors.borderStrong, fades = false)
        ButtonVariant.Ghost ->
            ButtonColors(tint, if (hovered) colors.foreground else colors.mutedForeground, fades = false)
        ButtonVariant.Danger, ButtonVariant.Error -> ButtonColors(colors.error, colors.background)
        ButtonVariant.Success -> ButtonColors(colors.success, colors.background)
        ButtonVariant.Warning -> ButtonColors(colors.warning, colors.warningForeground)
    }
}
