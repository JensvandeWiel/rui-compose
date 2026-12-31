package com.rotaros.rui.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.ZeroCornerSize
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import com.rotaros.rui.foundation.Icon
import com.rotaros.rui.foundation.control
import com.rotaros.rui.foundation.dimmed
import com.rotaros.rui.foundation.hovered
import com.rotaros.rui.foundation.surface
import com.rotaros.rui.icons.RuiIcons
import com.rotaros.rui.theme.ControlSize
import com.rotaros.rui.theme.Metrics
import com.rotaros.rui.theme.Radius
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.currentTextStyle
import com.rotaros.rui.theme.rem

internal fun plainNumber(value: Double): String =
    if (value == value.toLong().toDouble()) value.toLong().toString() else value.toString()

/** A stepper that fills its end of the field, up to the divider, so that the hover shows the whole part. */
@Composable
private fun StepButton(
    icon: ImageVector,
    label: String,
    enabled: Boolean,
    first: Boolean,
    onClick: () -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    val hovered = source.hovered(enabled)
    // Its outer corners follow those of the field; in an InputGroup the group clips them.
    val round = if (LocalInputGroup.current == null) Radius.md else Radius.md.copy(all = ZeroCornerSize)
    val shape =
        if (first) {
            round.copy(topEnd = ZeroCornerSize, bottomEnd = ZeroCornerSize)
        } else {
            round.copy(topStart = ZeroCornerSize, bottomStart = ZeroCornerSize)
        }
    val tint = if (hovered) RuiTheme.colors.hoverTint else Color.Transparent
    Box(
        Modifier
            .size(Metrics.control(ControlSize.Md))
            .dimmed(enabled)
            .control(source, shape, enabled, insetRing = true, onClick = onClick)
            .surface(shape, tint)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon)
    }
}

/** A number with minus and plus buttons. The up and down arrows step too. */
@Composable
public fun NumberInput(
    value: Double?,
    onValueChange: (Double?) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    variant: FieldVariant = FieldVariant.Default,
    hideLabel: Boolean = false,
    hint: String? = null,
    error: String? = null,
    enabled: Boolean = true,
    min: Double = -Double.MAX_VALUE,
    max: Double = Double.MAX_VALUE,
    step: Double = 1.0,
    format: (Double) -> String = ::plainNumber,
) {
    val source = remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    var typed by remember { mutableStateOf("") }
    // While the field is in use it shows what was typed, so a half number such as "-" or "1." stays.
    val matches = typed.replace(',', '.').toDoubleOrNull() == value
    val shown = if (focused && matches) typed else value?.let(format).orEmpty()
    val halfway = focused && value == null

    fun change(by: Double) {
        onValueChange(((value ?: 0.0) + by).coerceIn(min, max))
        typed = ""
    }

    FieldFrame(label, modifier, hideLabel, hint, error) {
        val invalid = error != null
        FieldBox(
            source,
            variant = variant,
            enabled = enabled,
            invalid = invalid,
            padding = rem(0f),
            spacing = rem(0f),
        ) {
            StepButton(
                RuiIcons.Minus,
                RuiTheme.labels.decrease,
                enabled && (value ?: max) > min,
                true,
            ) { change(-step) }
            Separator(Modifier.height(rem(ControlSize.Md.height)), Orientation.Vertical)
            TextControl(
                if (halfway) typed else shown,
                {
                    typed = it
                    val number = it.replace(',', '.').toDoubleOrNull()
                    if (number != null || it.isEmpty()) onValueChange(number?.coerceIn(min, max))
                },
                label,
                source,
                Modifier.onPreviewKeyEvent {
                    if (it.type != KeyEventType.KeyDown || !enabled) return@onPreviewKeyEvent false
                    when (it.key) {
                        Key.DirectionUp -> change(step)
                        Key.DirectionDown -> change(-step)
                        else -> return@onPreviewKeyEvent false
                    }
                    true
                },
                enabled = enabled,
                error = error,
                style = currentTextStyle.copy(textAlign = TextAlign.Center),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            )
            Separator(Modifier.height(rem(ControlSize.Md.height)), Orientation.Vertical)
            StepButton(RuiIcons.Plus, RuiTheme.labels.increase, enabled && (value ?: min) < max, false) { change(step) }
        }
    }
}
