package com.rotaros.rui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.semantics.Role
import com.rotaros.rui.foundation.Icon
import com.rotaros.rui.foundation.Label
import com.rotaros.rui.foundation.dimmed
import com.rotaros.rui.foundation.focusRing
import com.rotaros.rui.foundation.hovered
import com.rotaros.rui.foundation.surface
import com.rotaros.rui.icons.RuiIcons
import com.rotaros.rui.theme.ControlSize
import com.rotaros.rui.theme.Metrics
import com.rotaros.rui.theme.Radius
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem

/** A row in a popup list: a tint under the pointer, an outline only for the keyboard. */
@Composable
internal fun ListRow(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    checked: Boolean? = null,
    highlighted: Boolean = false,
    role: Role = Role.Button,
    tone: Tone = Tone.Neutral,
) {
    val source = remember { MutableInteractionSource() }
    val colors = RuiTheme.colors
    val hovered = source.hovered(enabled)
    val color = if (tone == Tone.Neutral) colors.foreground else tone.color
    val tint =
        if (hovered || highlighted) colors.hoverTint else colors.hoverTint.copy(alpha = 0f)
    Row(
        modifier
            .fillMaxWidth()
            .dimmed(enabled)
            .heightIn(min = Metrics.control(ControlSize.Sm))
            .focusRing(source, Radius.sm, inset = true)
            .hoverable(source, enabled)
            .pointerHoverIcon(if (enabled) PointerIcon.Hand else PointerIcon.Default)
            .clickable(source, indication = null, enabled = enabled, role = role, onClick = onClick)
            .surface(Radius.sm, tint)
            .padding(horizontal = rem(0.625f), vertical = rem(0.375f)),
        horizontalArrangement = Arrangement.spacedBy(rem(0.625f)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        icon?.let { Icon(it, tint = color) }
        Label(text, Modifier.weight(1f), RuiTheme.typography.sm, color)
        if (checked != null) {
            Icon(RuiIcons.Check, tint = if (checked) colors.accent else colors.accent.copy(alpha = 0f))
        }
    }
}

@Composable
internal fun ListHeading(text: String) {
    Label(
        text,
        Modifier.padding(horizontal = rem(0.625f), vertical = rem(0.375f)),
        RuiTheme.typography.xs,
        RuiTheme.colors.mutedForeground,
    )
}
