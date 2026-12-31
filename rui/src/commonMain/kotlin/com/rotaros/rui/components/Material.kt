package com.rotaros.rui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import com.rotaros.rui.foundation.Content
import com.rotaros.rui.theme.Radius
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.RuiThemeColors
import com.rotaros.rui.theme.shellColors
import com.rotaros.rui.theme.shiftHue

private const val GLOW = 0.45f
private const val SECOND_HUE = -40f

/** A dark ground with two soft glows and a grain. What is inside takes the dark frame's colours. */
@Composable
public fun Material(
    modifier: Modifier = Modifier,
    accent: Color = shellColors().accent,
    hueShift: Float = SECOND_HUE,
    shape: Shape = Radius.card,
    content: @Composable BoxScope.() -> Unit = {},
) {
    val colors = shellColors(accent)
    val second = accent.shiftHue(hueShift)
    val grain = if (RuiTheme.lowGraphics) Modifier else Modifier.grain()
    Box(
        modifier
            .clip(shape)
            .drawBehind {
                drawRect(colors.background)

                fun glow(
                    color: Color,
                    center: Offset,
                ) {
                    val radius = size.maxDimension * 0.75f
                    val brush =
                        Brush.radialGradient(
                            listOf(color.copy(alpha = GLOW), color.copy(alpha = 0f)),
                            center,
                            radius,
                        )
                    drawRect(brush)
                }
                glow(accent, Offset(size.width, 0f))
                glow(second, Offset(0f, size.height))
            }.then(grain),
    ) {
        RuiThemeColors(colors) { Content(colors.foreground) { content() } }
    }
}
