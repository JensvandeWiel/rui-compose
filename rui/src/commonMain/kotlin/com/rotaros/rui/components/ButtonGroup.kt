package com.rotaros.rui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.rotaros.rui.foundation.edgePasses
import com.rotaros.rui.theme.ControlSize
import com.rotaros.rui.theme.Metrics
import com.rotaros.rui.theme.RuiTheme

internal data class ButtonGroupStyle(
    val variant: ButtonVariant?,
    val size: ControlSize?,
    val shape: Shape,
)

internal val LocalButtonGroup = compositionLocalOf<ButtonGroupStyle?> { null }

public enum class Orientation { Horizontal, Vertical }

/**
 * Buttons that belong together, joined into one. Give the group the `variant` and `size` for all of them;
 * [label] names it for screen readers.
 */
@Composable
public fun ButtonGroup(
    label: String,
    modifier: Modifier = Modifier,
    orientation: Orientation = Orientation.Horizontal,
    variant: ButtonVariant? = null,
    size: ControlSize? = null,
    radius: ButtonRadius = ButtonRadius.Pill,
    content: @Composable () -> Unit,
) {
    val shape = radius.shape()
    val outline = variant == ButtonVariant.Outline
    // Outlines share one border; the others keep a line between them.
    val gap = Arrangement.spacedBy(if (outline) -Metrics.border else Metrics.border)
    val line = Metrics.border
    val edge = RuiTheme.colors.borderStrong
    val box =
        modifier
            .semantics { contentDescription = label }
            .drawWithContent {
                drawContent()
                // Over the buttons, so the round corners have their border too.
                if (outline) {
                    val around = shape.createOutline(this.size, layoutDirection, this)
                    repeat(edgePasses(edge)) { drawOutline(around, edge, style = Stroke(line.toPx())) }
                }
            }.clip(shape)
    CompositionLocalProvider(LocalButtonGroup provides ButtonGroupStyle(variant, size, RectangleShape)) {
        if (orientation == Orientation.Horizontal) {
            Row(box, horizontalArrangement = gap) { content() }
        } else {
            Column(box.width(IntrinsicSize.Max), verticalArrangement = gap) { content() }
        }
    }
}
