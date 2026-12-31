package com.rotaros.rui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import com.rotaros.rui.foundation.Label
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.RuiTypography
import com.rotaros.rui.theme.rem

public enum class HeadingScale { Sm, Md, Lg, Xl, DisplayL, DisplayXl }

/**
 * A title, marked as a heading for screen readers. The large scales are light; give [weight] to change that.
 */
@Composable
public fun Heading(
    text: String,
    modifier: Modifier = Modifier,
    scale: HeadingScale = HeadingScale.Lg,
    weight: FontWeight? = null,
    subtitle: String? = null,
) {
    val type = RuiTheme.typography
    val gap = if (scale <= HeadingScale.Md) rem(0.125f) else rem(0.25f)
    Column(modifier, verticalArrangement = Arrangement.spacedBy(gap)) {
        Label(text, Modifier.semantics { heading() }, headingStyle(scale, type), weight = weight)
        if (subtitle != null) {
            val style =
                if (scale == HeadingScale.Sm) {
                    type.xs
                } else if (scale <= HeadingScale.Lg) {
                    type.sm
                } else {
                    type.base
                }
            Label(subtitle, style = style, color = RuiTheme.colors.mutedForeground)
        }
    }
}

private fun headingStyle(
    scale: HeadingScale,
    type: RuiTypography,
): TextStyle {
    fun TextStyle.medium() = copy(fontWeight = FontWeight.Medium, letterSpacing = RuiTypography.tight)

    fun TextStyle.light() = copy(fontWeight = FontWeight.Light, letterSpacing = RuiTypography.display)

    return when (scale) {
        HeadingScale.Sm -> type.base.medium()
        HeadingScale.Md -> type.lg.medium()
        HeadingScale.Lg -> type.x2l.medium()
        HeadingScale.Xl -> type.x3l.light()
        HeadingScale.DisplayL -> type.x4l.light()
        HeadingScale.DisplayXl -> type.x5l.light()
    }
}
