package com.rotaros.rui.components

import androidx.compose.foundation.hoverable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import com.rotaros.rui.foundation.Icon
import com.rotaros.rui.foundation.Label
import com.rotaros.rui.foundation.focusRing
import com.rotaros.rui.foundation.hovered
import com.rotaros.rui.foundation.surface
import com.rotaros.rui.theme.ControlSize
import com.rotaros.rui.theme.Metrics
import com.rotaros.rui.theme.Radius
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem

/** A few pages as pills in a bar; the current one is filled. */
@Composable
public fun <T> NavPill(
    links: List<Option<T>>,
    current: T,
    onNavigate: (T) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
) {
    val colors = RuiTheme.colors
    FlowRow(
        modifier
            .semantics { contentDescription = label }
            .surface(Radius.full, colors.surfaceRaised, colors.border)
            .padding(rem(0.25f)),
        horizontalArrangement = Arrangement.spacedBy(rem(0.25f)),
    ) {
        for (link in links) {
            val source = choiceSource()
            val on = link.value == current
            val hovered = source.hovered(link.enabled)
            val background =
                if (on) {
                    colors.foreground
                } else {
                    colors.hoverTint.copy(
                        alpha = if (hovered) colors.hoverTint.alpha else 0f,
                    )
                }
            val color = if (on) colors.background else colors.foreground
            Row(
                Modifier
                    .heightIn(min = Metrics.control(ControlSize.Sm))
                    .focusRing(source, Radius.full)
                    .hoverable(source, link.enabled)
                    .pointerHoverIcon(PointerIcon.Hand)
                    .selectable(on, source, null, link.enabled, Role.Tab) { onNavigate(link.value) }
                    .surface(Radius.full, background)
                    .padding(horizontal = rem(1f)),
                horizontalArrangement = Arrangement.spacedBy(rem(0.5f)),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                link.icon?.let { Icon(it, tint = color) }
                Label(link.label, style = RuiTheme.typography.sm, color = color, weight = FontWeight.Medium)
            }
        }
    }
}
