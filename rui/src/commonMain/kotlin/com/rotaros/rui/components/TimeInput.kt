package com.rotaros.rui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import com.rotaros.rui.foundation.Icon
import com.rotaros.rui.icons.RuiIcons
import com.rotaros.rui.theme.RuiTheme

private const val HOUR = 60
private const val DAY = 24 * HOUR
private const val MAX_DIGITS = 4

/** Minutes from "9", "930", "9:30" or "09.30"; null when it is no time of day. */
public fun parseTime(text: String): Int? {
    val parts = text.trim().split(':', '.', 'h')
    val digits = parts.singleOrNull()
    val (hours, minutes) =
        when {
            digits != null && digits.length <= 2 -> digits to "0"
            digits != null && digits.length <= MAX_DIGITS -> digits.dropLast(2) to digits.takeLast(2)
            parts.size == 2 -> parts[0] to parts[1].ifEmpty { "0" }
            else -> return null
        }
    val h = hours.toIntOrNull() ?: return null
    val m = minutes.toIntOrNull() ?: return null
    return (h * HOUR + m).takeIf { h in 0..23 && m in 0 until HOUR }
}

public fun formatTime(minutes: Int): String =
    "${(minutes / HOUR).toString().padStart(2, '0')}:${(minutes % HOUR).toString().padStart(2, '0')}"

/** A time of day, typed as digits. [value] is in minutes from midnight; what is typed is tidied on leaving. */
@Composable
public fun TimeInput(
    value: Int?,
    onValueChange: (Int?) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    hideLabel: Boolean = false,
    hint: String? = null,
    error: String? = null,
    enabled: Boolean = true,
) {
    MinutesInput(
        value,
        onValueChange,
        label,
        modifier,
        hideLabel,
        hint,
        error,
        enabled,
        ::parseTime,
        { formatTime(it.mod(DAY)) },
        wheels = true,
    )
}

/** Minutes from "7:30", "730", "7" or "7.5" hours; null when it is no length of time. */
internal fun parseDuration(text: String): Int? {
    val parts = text.trim().split(':')
    val digits = parts.singleOrNull()
    // Three or four digits read as in a time of day, as a number keyboard may have no colon.
    if (digits != null && digits.length in MAX_DIGITS - 1..MAX_DIGITS && digits.all { it.isDigit() }) {
        val minutes = digits.takeLast(2).toInt()
        return (digits.dropLast(2).toInt() * HOUR + minutes).takeIf { minutes < HOUR }
    }
    val hours = parts[0].replace(',', '.').toDoubleOrNull()
    val minutes = parts.getOrNull(1)?.ifEmpty { "0" }?.toIntOrNull()
    return when {
        hours == null || hours < 0 || parts.size > 2 -> null
        parts.size == 1 -> (hours * HOUR).toInt()
        minutes != null && minutes in 0 until HOUR -> hours.toInt() * HOUR + minutes
        else -> null
    }
}

/** A length of time in hours and minutes, such as "7:30" or "730"; a number of one or two digits is hours. */
@Composable
public fun DurationInput(
    value: Int?,
    onValueChange: (Int?) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    hideLabel: Boolean = false,
    hint: String? = null,
    error: String? = null,
    enabled: Boolean = true,
) {
    MinutesInput(value, onValueChange, label, modifier, hideLabel, hint, error, enabled, ::parseDuration, {
        "${it / HOUR}:${(it % HOUR).toString().padStart(2, '0')}"
    })
}

@Composable
private fun MinutesInput(
    value: Int?,
    onValueChange: (Int?) -> Unit,
    label: String,
    modifier: Modifier,
    hideLabel: Boolean,
    hint: String?,
    error: String?,
    enabled: Boolean,
    parse: (String) -> Int?,
    format: (Int) -> String,
    /** The value is a time of day, which the system can pick. */
    wheels: Boolean = false,
) {
    val source = remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    var typed by remember { mutableStateOf(value?.let(format).orEmpty()) }
    LaunchedEffect(value, focused) {
        // What cannot be read stays, so the user can mend it.
        if (!focused && (value != null || typed.isEmpty())) typed = value?.let(format).orEmpty()
    }
    FieldFrame(label, modifier, hideLabel, hint, error) {
        FieldBox(source, enabled = enabled, invalid = error != null) {
            ClockMark(value, label, enabled && wheels) { minutes ->
                typed = format(minutes)
                onValueChange(minutes)
            }
            TextControl(
                typed,
                {
                    typed = it
                    onValueChange(parse(it))
                },
                label,
                source,
                enabled = enabled,
                error = error,
                placeholder = "--:--",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            )
        }
    }
}

/** The clock before a time. With the system's controls it opens the system's wheels. */
@Composable
private fun ClockMark(
    value: Int?,
    label: String,
    /** Whether it can open the system's wheels. */
    picks: Boolean,
    onPick: (Int) -> Unit,
) {
    val tint = RuiTheme.colors.mutedForeground
    if (!picks || !RuiTheme.nativeControls || !hasSystemControls) return Icon(RuiIcons.Clock, tint = tint)
    var open by remember { mutableStateOf(false) }
    // The icon alone, so the text starts where it does without the wheels; the touch target is wider anyway.
    val opens = Modifier.pointerHoverIcon(PointerIcon.Hand).clickable(role = Role.Button) { open = true }
    Icon(RuiIcons.Clock, opens.semantics { contentDescription = label }, tint = tint)
    if (open) {
        NativeTimeSheet(value, onPick) { open = false }
    }
}
