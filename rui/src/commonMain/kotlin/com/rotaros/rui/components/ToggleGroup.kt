package com.rotaros.rui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import com.rotaros.rui.foundation.Label
import com.rotaros.rui.foundation.dimmed
import com.rotaros.rui.foundation.fade
import com.rotaros.rui.foundation.focusRing
import com.rotaros.rui.foundation.hovered
import com.rotaros.rui.theme.ControlSize
import com.rotaros.rui.theme.Metrics
import com.rotaros.rui.theme.Radius
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem

/** Options that each turn on or off, such as the days a shop is open. */
@Composable
public fun <T> ToggleGroup(
    options: List<Option<T>>,
    selected: Set<T>,
    onSelectedChange: (Set<T>) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    hideLabel: Boolean = false,
    hint: String? = null,
    error: String? = null,
    enabled: Boolean = true,
) {
    Column(
        modifier.dimmed(enabled).semantics { contentDescription = label },
    ) {
        if (!hideLabel) FieldLabel(label)
        FlowRow(
            Modifier.padding(top = rem(0.25f)),
            horizontalArrangement = Arrangement.spacedBy(rem(0.375f)),
            verticalArrangement = Arrangement.spacedBy(rem(0.375f)),
        ) {
            for (option in options) {
                Toggle(option.label, option.value in selected, enabled && option.enabled, Modifier.weight(1f)) {
                    onSelectedChange(if (it) selected + option.value else selected - option.value)
                }
            }
        }
        GroupFooter(hint, error)
    }
}

/** A button that stays on. On, its border is twice as thick, so it does not show by colour alone. */
@Composable
public fun Toggle(
    text: String,
    checked: Boolean,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
    onCheckedChange: (Boolean) -> Unit,
) {
    val source = choiceSource()
    val colors = RuiTheme.colors
    val hovered = source.hovered(enabled)
    val content = if (checked || hovered) colors.foreground else colors.mutedForeground
    val shape = Radius.md
    Box(
        modifier
            .dimmed(enabled)
            .widthIn(min = Metrics.control(ControlSize.Sm))
            .heightIn(min = Metrics.control(ControlSize.Sm))
            .focusRing(source, shape)
            .hoverable(source, enabled)
            .pointerHoverIcon(if (enabled) PointerIcon.Hand else PointerIcon.Default)
            .toggleable(checked, source, null, enabled, Role.Checkbox, onCheckedChange)
            .background(fade(if (hovered) colors.hoverTint else colors.hoverTint.copy(alpha = 0f)), shape)
            .border(
                if (checked) Metrics.borderThick else Metrics.border,
                fade(if (checked) colors.accent else colors.borderStrong),
                shape,
            ).padding(horizontal = rem(0.5625f)),
        contentAlignment = Alignment.Center,
    ) {
        Label(text, style = RuiTheme.typography.sm, color = fade(content), weight = FontWeight.Medium, maxLines = 1)
    }
}
