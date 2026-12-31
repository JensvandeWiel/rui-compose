package com.rotaros.rui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.rotaros.rui.foundation.Icon
import com.rotaros.rui.foundation.Label
import com.rotaros.rui.foundation.dimmed
import com.rotaros.rui.foundation.focusRing
import com.rotaros.rui.foundation.surface
import com.rotaros.rui.icons.RuiIcons
import com.rotaros.rui.theme.ControlSize
import com.rotaros.rui.theme.Metrics
import com.rotaros.rui.theme.Radius
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem

/** A word that stands for something chosen. With [onRemove] it has a cross. */
@Composable
public fun Chip(
    text: String,
    modifier: Modifier = Modifier,
    onRemove: (() -> Unit)? = null,
    enabled: Boolean = true,
) {
    Row(
        modifier
            .dimmed(enabled)
            .heightIn(min = rem(1.75f))
            .surface(Radius.full, RuiTheme.colors.hoverTint)
            .padding(start = rem(0.75f), end = rem(if (onRemove == null) 0.75f else 0.375f)),
        horizontalArrangement = Arrangement.spacedBy(rem(0.25f)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Label(text, style = RuiTheme.typography.sm, maxLines = 1)
        if (onRemove != null) Cross("${RuiTheme.labels.remove} $text", enabled, onRemove)
    }
}

/** A cross without a hover of its own, with a target larger than what shows. */
@Composable
internal fun Cross(
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val source = choiceSource()
    Box(Modifier.size(Metrics.icon), contentAlignment = Alignment.Center) {
        Box(
            Modifier
                .requiredSize(Metrics.control(ControlSize.Sm))
                .focusRing(source, Radius.full, inset = true)
                .pointerHoverIcon(PointerIcon.Hand)
                .clickable(source, indication = null, enabled = enabled, role = Role.Button, onClick = onClick)
                .semantics { contentDescription = label },
            contentAlignment = Alignment.Center,
        ) {
            Icon(RuiIcons.X)
        }
    }
}
