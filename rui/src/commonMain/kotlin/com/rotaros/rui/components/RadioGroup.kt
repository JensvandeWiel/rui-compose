package com.rotaros.rui.components

import androidx.compose.foundation.hoverable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.rotaros.rui.foundation.Roving
import com.rotaros.rui.foundation.fade
import com.rotaros.rui.foundation.focusRing
import com.rotaros.rui.foundation.hovered
import com.rotaros.rui.foundation.rememberRoving
import com.rotaros.rui.foundation.rovingItem
import com.rotaros.rui.foundation.surface
import com.rotaros.rui.theme.ControlSize
import com.rotaros.rui.theme.Metrics
import com.rotaros.rui.theme.Radius
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem

/** One of a few options, all in view. The arrow keys choose. */
@Composable
public fun <T> RadioGroup(
    options: List<Option<T>>,
    value: T?,
    onValueChange: (T) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    orientation: Orientation = Orientation.Vertical,
    hideLabel: Boolean = false,
    hint: String? = null,
    error: String? = null,
    enabled: Boolean = true,
) {
    val roving =
        rememberRoving(
            count = options.size,
            tabStop = options.indexOfFirst { it.value == value },
            enabled = { enabled && options[it].enabled },
            onMove = { onValueChange(options[it].value) },
        )
    Column(
        modifier.selectableGroup().semantics { contentDescription = label },
    ) {
        if (!hideLabel) FieldLabel(label)
        val items: @Composable () -> Unit = {
            options.forEachIndexed { index, option ->
                Radio(option, option.value == value, onValueChange, enabled && option.enabled, error, roving, index)
            }
        }
        if (orientation == Orientation.Vertical) {
            Column { items() }
        } else {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(rem(1.5f))) { items() }
        }
        GroupFooter(hint, error)
    }
}

@Composable
private fun <T> Radio(
    option: Option<T>,
    selected: Boolean,
    onValueChange: (T) -> Unit,
    enabled: Boolean,
    error: String?,
    roving: Roving,
    index: Int,
) {
    val source = choiceSource()
    val select =
        Modifier
            .heightIn(min = Metrics.control(ControlSize.Md))
            .hoverable(source, enabled)
            .pointerHoverIcon(if (enabled) PointerIcon.Hand else PointerIcon.Default)
            .rovingItem(roving, index)
            .selectable(selected, source, indication = null, enabled = enabled, role = Role.RadioButton) {
                onValueChange(option.value)
            }
    ChoiceRow(option.label, Modifier, select, false, option.hint, null, enabled) {
        val colors = RuiTheme.colors
        val border =
            when {
                error != null -> colors.error
                selected -> colors.accent
                source.hovered(enabled) -> colors.foreground
                else -> colors.borderStrong
            }
        Box(
            Modifier
                .focusRing(source, Radius.full)
                .size(rem(1.25f))
                .surface(Radius.full, fade(if (selected) colors.accent else colors.surfaceRaised), fade(border)),
            contentAlignment = Alignment.Center,
        ) {
            if (selected) Box(Modifier.size(rem(0.5f)).surface(Radius.full, colors.accentForeground))
        }
    }
}
