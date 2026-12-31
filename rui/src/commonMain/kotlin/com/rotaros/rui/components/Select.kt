package com.rotaros.rui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import com.rotaros.rui.foundation.AnchoredPopup
import com.rotaros.rui.foundation.Icon
import com.rotaros.rui.foundation.Label
import com.rotaros.rui.icons.RuiIcons
import com.rotaros.rui.theme.ControlSize
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.currentTextStyle

/** One of a list that opens. For a long list to type in, use [Combobox]. */
@Composable
public fun <T> Select(
    options: List<Option<T>>,
    value: T?,
    onValueChange: (T) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    variant: FieldVariant = FieldVariant.Default,
    size: ControlSize = ControlSize.Md,
    hideLabel: Boolean = false,
    hint: String? = null,
    error: String? = null,
    placeholder: String = "",
    enabled: Boolean = true,
    native: Boolean = RuiTheme.nativeControls,
) {
    val source = remember { MutableInteractionSource() }
    val trigger = remember { FocusRequester() }
    var open by remember { mutableStateOf(false) }
    var width by remember { mutableStateOf(0) }
    val chosen = options.firstOrNull { it.value == value }

    fun close(refocus: Boolean) {
        open = false
        if (refocus) trigger.requestFocus()
    }

    FieldFrame(label, modifier, hideLabel, hint, error) {
        Box(Modifier.onSizeChanged { width = it.width }, propagateMinConstraints = true) {
            FieldBox(
                source,
                Modifier
                    .focusRequester(trigger)
                    .pointerHoverIcon(if (enabled) PointerIcon.Hand else PointerIcon.Default)
                    .clickable(source, indication = null, enabled = enabled, role = Role.DropdownList) { open = !open }
                    .semantics {
                        contentDescription = label
                        if (error != null) error(error)
                    },
                variant = variant,
                size = size,
                enabled = enabled,
                invalid = error != null,
                active = open,
            ) {
                val muted = RuiTheme.colors.mutedForeground
                chosen?.icon?.let { Icon(it) }
                Label(
                    chosen?.label ?: placeholder,
                    Modifier.weight(1f),
                    currentTextStyle,
                    if (chosen == null) muted else RuiTheme.colors.foreground,
                    maxLines = 1,
                )
                Icon(RuiIcons.ChevronDown, tint = muted)
            }
            if (native && hasSystemPopups() && enabled) {
                val entries =
                    options.map {
                        NativeMenuEntry(
                            it.label,
                            it.icon,
                            it.enabled,
                            checked = it.value == value,
                            section = options.indexOfFirst { other -> other.group == it.group },
                            heading = it.group,
                        )
                    }
                NativeMenuAnchor(entries, { onValueChange(options[it].value) }, label, Modifier.matchParentSize())
            }
            if (open) {
                AnchoredPopup(onDismiss = { close(false) }, onEscape = { close(true) }) {
                    val start = remember { FocusRequester() }
                    val first = options.indexOfFirst { it.value == value }.coerceAtLeast(0)
                    PopupList(Modifier.width(with(LocalDensity.current) { width.toDp() }), start) {
                        options.forEachIndexed { index, option ->
                            val heading = option.group
                            if (heading != null && options.getOrNull(index - 1)?.group != heading) ListHeading(heading)
                            ListRow(
                                option.label,
                                {
                                    onValueChange(option.value)
                                    close(false)
                                },
                                if (index == first) Modifier.focusRequester(start) else Modifier,
                                icon = option.icon,
                                enabled = option.enabled,
                                checked = option.value == value,
                                role = Role.RadioButton,
                            )
                        }
                    }
                }
            }
        }
    }
}
