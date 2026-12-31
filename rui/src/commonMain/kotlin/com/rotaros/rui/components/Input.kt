package com.rotaros.rui.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.VisualTransformation
import com.rotaros.rui.foundation.Content
import com.rotaros.rui.theme.ControlSize
import com.rotaros.rui.theme.RuiTheme

/** A text field with its label, hint and error. [start] and [end] sit inside the box, such as an icon. */
@Composable
public fun Input(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    variant: FieldVariant = FieldVariant.Default,
    size: ControlSize = ControlSize.Md,
    hideLabel: Boolean = false,
    hint: String? = null,
    error: String? = null,
    placeholder: String? = null,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    transformation: VisualTransformation = VisualTransformation.None,
    start: (@Composable () -> Unit)? = null,
    end: (@Composable () -> Unit)? = null,
) {
    val source = remember { MutableInteractionSource() }
    FieldFrame(label, modifier, hideLabel, hint, error) {
        FieldBox(source, variant = variant, size = size, enabled = enabled, invalid = error != null) {
            Content(RuiTheme.colors.mutedForeground) { start?.invoke() }
            TextControl(
                value,
                onValueChange,
                label,
                source,
                placeholder = placeholder,
                enabled = enabled,
                readOnly = readOnly,
                error = error,
                keyboardOptions = keyboardOptions,
                keyboardActions = keyboardActions,
                transformation = transformation,
            )
            Content(RuiTheme.colors.mutedForeground) { end?.invoke() }
        }
    }
}
