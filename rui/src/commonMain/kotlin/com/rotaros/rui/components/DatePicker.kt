package com.rotaros.rui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.rotaros.rui.foundation.AnchoredPopup
import com.rotaros.rui.foundation.Icon
import com.rotaros.rui.foundation.Label
import com.rotaros.rui.icons.RuiIcons
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem
import kotlinx.datetime.LocalDate

/** A shortcut in a range picker, such as "This week". */
public class DatePreset(
    public val label: String,
    public val range: DateRange,
)

private const val TWO = 2

private val anyDate: (LocalDate) -> Boolean = { true }

internal fun formatDate(date: LocalDate): String =
    "${date.day.toString().padStart(TWO, '0')}-${(date.month.ordinal + 1).toString().padStart(TWO, '0')}-${date.year}"

/** A field that opens a calendar. */
@Composable
public fun DatePicker(
    value: LocalDate?,
    onValueChange: (LocalDate) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    hideLabel: Boolean = false,
    hint: String? = null,
    error: String? = null,
    enabled: Boolean = true,
    format: (LocalDate) -> String = ::formatDate,
    selectable: (LocalDate) -> Boolean = anyDate,
    native: Boolean = RuiTheme.nativeControls,
) {
    // The system's picker cannot rule out single days.
    val system = native && hasSystemControls && selectable === anyDate
    PickerField(value?.let(format), label, modifier, hideLabel, hint, error, enabled, system) { close ->
        if (system) {
            NativeDateSheet(value, onValueChange, close)
            return@PickerField
        }
        Calendar(
            value,
            {
                onValueChange(it)
                close()
            },
            Modifier.padding(rem(0.5f)),
            selectable,
        )
    }
}

/** A [DatePicker] for a range, with optional [presets] beside the calendar. */
@Composable
public fun DateRangePicker(
    value: DateRange?,
    onValueChange: (DateRange) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    hideLabel: Boolean = false,
    hint: String? = null,
    error: String? = null,
    enabled: Boolean = true,
    format: (LocalDate) -> String = ::formatDate,
    presets: List<DatePreset> = emptyList(),
    native: Boolean = RuiTheme.nativeControls,
) {
    val text = value?.let { "${format(it.start)} – ${it.end?.let(format) ?: "…"}" }
    val system = native && hasSystemControls
    PickerField(text, label, modifier, hideLabel, hint, error, enabled, system) { close ->
        if (system) {
            NativeRangeSheet(value, presets, onValueChange, close)
            return@PickerField
        }
        Row(Modifier.padding(rem(0.5f)), horizontalArrangement = Arrangement.spacedBy(rem(0.5f))) {
            if (presets.isNotEmpty()) {
                Column {
                    for (preset in presets) {
                        Button(
                            preset.label,
                            {
                                onValueChange(preset.range)
                                close()
                            },
                            variant = ButtonVariant.Ghost,
                            radius = ButtonRadius.Md,
                        )
                    }
                }
            }
            RangeCalendar(
                value,
                {
                    onValueChange(it)
                    if (it.end != null) close()
                },
            )
        }
    }
}

@Composable
internal fun PickerField(
    text: String?,
    label: String,
    modifier: Modifier,
    hideLabel: Boolean,
    hint: String?,
    error: String?,
    enabled: Boolean,
    /** The popup presents itself, as a sheet of the system. */
    system: Boolean = false,
    popup: @Composable (close: () -> Unit) -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    val trigger = remember { FocusRequester() }
    var open by remember { mutableStateOf(false) }
    val placeholder = RuiTheme.labels.pickDate
    FieldFrame(label, modifier, hideLabel, hint, error) {
        Box(propagateMinConstraints = true) {
            FieldBox(
                source,
                Modifier
                    .focusRequester(trigger)
                    .clickable(source, indication = null, enabled = enabled, role = Role.DropdownList) { open = !open }
                    .semantics { contentDescription = "$label: ${text ?: placeholder}" },
                enabled = enabled,
                invalid = error != null,
                active = open,
            ) {
                val muted = RuiTheme.colors.mutedForeground
                Icon(RuiIcons.Calendar, tint = muted)
                Label(
                    text ?: placeholder,
                    Modifier.weight(1f),
                    RuiTheme.typography.sm,
                    if (text == null) muted else RuiTheme.colors.foreground,
                    maxLines = 1,
                )
            }
            if (open && system) {
                popup { open = false }
            } else if (open) {
                val close = {
                    open = false
                    trigger.requestFocus()
                    Unit
                }
                AnchoredPopup(onDismiss = { open = false }, onEscape = close) {
                    PopupPanel { popup(close) }
                }
            }
        }
    }
}
