package com.rotaros.rui.components

import androidx.compose.foundation.hoverable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.triStateToggleable
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import com.rotaros.rui.foundation.Icon
import com.rotaros.rui.foundation.fade
import com.rotaros.rui.foundation.focusRing
import com.rotaros.rui.foundation.hovered
import com.rotaros.rui.foundation.surface
import com.rotaros.rui.icons.RuiIcons
import com.rotaros.rui.theme.ControlSize
import com.rotaros.rui.theme.Metrics
import com.rotaros.rui.theme.Radius
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem

/**
 * A yes or no. [indeterminate] shows a dash: some of what it covers is on. A [readOnly] one only shows the answer:
 * it cannot be pressed or focused, and is as low as its box.
 * `Sm` makes the row lower.
 */
@Composable
public fun Checkbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    hideLabel: Boolean = false,
    hint: String? = null,
    error: String? = null,
    enabled: Boolean = true,
    indeterminate: Boolean = false,
    readOnly: Boolean = false,
    size: ControlSize = ControlSize.Md,
) {
    val source = choiceSource()
    val state =
        if (indeterminate) ToggleableState.Indeterminate else ToggleableState(checked)
    val toggle =
        if (readOnly) {
            Modifier.semantics(mergeDescendants = true) {
                role = Role.Checkbox
                toggleableState = state
            }
        } else {
            Modifier
                .heightIn(min = Metrics.control(size))
                .hoverable(source, enabled)
                .pointerHoverIcon(if (enabled) PointerIcon.Hand else PointerIcon.Default)
                .triStateToggleable(state, source, indication = null, enabled = enabled, role = Role.Checkbox) {
                    onCheckedChange(indeterminate || !checked)
                }
        }
    ChoiceRow(label, modifier, toggle, hideLabel, hint, error, enabled) {
        val colors = RuiTheme.colors
        val on = checked || indeterminate
        val border =
            when {
                error != null -> colors.error
                on -> colors.accent
                source.hovered(enabled) -> colors.foreground
                else -> colors.borderStrong
            }
        val shape = Radius.sm
        Box(
            Modifier
                .focusRing(source, shape)
                .size(rem(1.25f))
                .surface(shape, fade(if (on) colors.accent else colors.surfaceRaised), fade(border)),
            contentAlignment = Alignment.Center,
        ) {
            if (on) {
                val icon = if (indeterminate) RuiIcons.Minus else RuiIcons.Check
                Icon(icon, tint = colors.accentForeground)
            } else {
                Box(Modifier.surface(shape, Color.Transparent))
            }
        }
    }
}
