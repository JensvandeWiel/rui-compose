package com.rotaros.rui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.rotaros.rui.foundation.Label
import com.rotaros.rui.foundation.edgePasses
import com.rotaros.rui.foundation.surface
import com.rotaros.rui.theme.Metrics
import com.rotaros.rui.theme.Radius
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem

internal data class InputGroupState(
    val invalid: Boolean,
)

internal val LocalInputGroup = compositionLocalOf<InputGroupState?> { null }

/** Fields and buttons joined into one, under one label. */
@Composable
public fun InputGroup(
    label: String,
    modifier: Modifier = Modifier,
    hideLabel: Boolean = false,
    hint: String? = null,
    error: String? = null,
    content: @Composable RowScope.() -> Unit,
) {
    Column(
        modifier.semantics { contentDescription = label },
        verticalArrangement = Arrangement.spacedBy(rem(0.5f)),
    ) {
        if (!hideLabel) FieldLabel(label)
        val colors = RuiTheme.colors
        val edge = if (error != null) colors.error else colors.borderStrong
        val shape = Radius.md
        val line = Metrics.border
        CompositionLocalProvider(
            LocalInputGroup provides InputGroupState(error != null),
            LocalButtonGroup provides ButtonGroupStyle(null, null, RectangleShape),
        ) {
            Row(
                Modifier.height(IntrinsicSize.Min).clip(shape).drawWithContent {
                    drawContent()
                    val around = shape.createOutline(size, layoutDirection, this)
                    repeat(edgePasses(edge)) { drawOutline(around, edge, style = Stroke(line.toPx())) }
                },
                horizontalArrangement = Arrangement.spacedBy(-line),
                content = content,
            )
        }
        FieldFooter(hint, error)
    }
}

/** A fixed part of an [InputGroup], such as "https://" or "kg". */
@Composable
public fun InputGroupText(
    text: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier
            .fillMaxHeight()
            .surface(RectangleShape, RuiTheme.colors.surface, RuiTheme.colors.borderStrong)
            .padding(horizontal = rem(0.875f)),
        contentAlignment = Alignment.Center,
    ) {
        Label(text, style = RuiTheme.typography.sm, color = RuiTheme.colors.mutedForeground)
    }
}
