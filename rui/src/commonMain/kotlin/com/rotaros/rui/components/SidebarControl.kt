package com.rotaros.rui.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import com.rotaros.rui.foundation.Content
import com.rotaros.rui.foundation.control
import com.rotaros.rui.foundation.dimmed
import com.rotaros.rui.foundation.fade
import com.rotaros.rui.foundation.hovered
import com.rotaros.rui.foundation.surface
import com.rotaros.rui.theme.Radius
import com.rotaros.rui.theme.RuiColors
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem

/** The button of an item, in the muted colour until it is current or under the pointer. */
@Composable
internal fun SidebarControl(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    current: Boolean = false,
    enabled: Boolean = true,
    minHeight: Dp = rem(2.75f),
    padding: Dp = rem(0.75f),
    verticalPadding: Dp = rem(0.5f),
    name: String? = null,
    content: @Composable RowScope.() -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    val hovered = source.hovered(enabled)
    val colors = RuiTheme.colors
    val tint =
        when {
            current -> colors.foreground.copy(alpha = RuiColors.TINT_SELECTED)
            hovered -> colors.hoverTint
            else -> Color.Transparent
        }
    val foreground = if (current || hovered) colors.foreground else colors.mutedForeground
    Row(
        modifier
            .marked(current)
            .fillMaxWidth()
            .heightIn(min = minHeight)
            .dimmed(enabled)
            .control(source, Radius.md, enabled, insetRing = true, onClick = onClick)
            .semantics {
                selected = current
                if (name != null) contentDescription = name
            }.surface(Radius.md, fade(tint))
            .padding(horizontal = padding, vertical = verticalPadding),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Content(fade(foreground), RuiTheme.typography.sm) { content() }
    }
}
