package com.rotaros.rui.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import com.rotaros.rui.foundation.Label
import com.rotaros.rui.foundation.control
import com.rotaros.rui.foundation.hovered
import com.rotaros.rui.foundation.surface
import com.rotaros.rui.theme.ControlSize
import com.rotaros.rui.theme.Metrics
import com.rotaros.rui.theme.Radius
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem

/** Rows in one bordered box, with lines between them. */
@Composable
public fun ItemList(
    label: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier
            .semantics { contentDescription = label }
            .surface(Radius.lg, RuiTheme.colors.surfaceRaised, RuiTheme.colors.border)
            .clip(Radius.lg),
        content = content,
    )
}

/** One row of an [ItemList]: something before, a title and line, something after. */
@Composable
public fun ListItem(
    title: String,
    modifier: Modifier = Modifier,
    description: String? = null,
    onClick: (() -> Unit)? = null,
    divider: Boolean = true,
    start: (@Composable () -> Unit)? = null,
    end: (@Composable () -> Unit)? = null,
) {
    val source = remember { MutableInteractionSource() }
    val colors = RuiTheme.colors
    val tint = if (onClick != null && source.hovered()) colors.hoverTint else colors.hoverTint.copy(alpha = 0f)
    val control =
        if (onClick == null) Modifier else Modifier.control(source, Radius.sm, insetRing = true, onClick = onClick)
    Column {
        Row(
            modifier
                .fillMaxWidth()
                .heightIn(min = Metrics.control(ControlSize.Md))
                .then(control)
                .surface(androidx.compose.ui.graphics.RectangleShape, tint)
                .padding(horizontal = rem(1f), vertical = rem(0.625f)),
            horizontalArrangement = Arrangement.spacedBy(rem(0.75f)),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            start?.invoke()
            Column(Modifier.weight(1f)) {
                Label(title, style = RuiTheme.typography.sm, weight = FontWeight.Medium)
                description?.let { Label(it, style = RuiTheme.typography.xs, color = colors.mutedForeground) }
            }
            end?.invoke()
        }
        if (divider) Separator()
    }
}
