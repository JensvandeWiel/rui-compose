package com.rotaros.rui.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.password
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.VisualTransformation
import com.rotaros.rui.foundation.Label
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.currentTextStyle
import com.rotaros.rui.theme.rem

/** The text field inside a [FieldBox], with its placeholder. */
@Composable
internal fun RowScope.TextControl(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    source: MutableInteractionSource,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    error: String? = null,
    lines: Int = 1,
    maxLines: Int = if (lines == 1) 1 else Int.MAX_VALUE,
    style: TextStyle = currentTextStyle,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    transformation: VisualTransformation = VisualTransformation.None,
    secret: Boolean = false,
) {
    val colors = RuiTheme.colors
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier =
            modifier
                .weight(1f)
                .pointerHoverIcon(PointerIcon.Text)
                .semantics {
                    contentDescription = label
                    if (error != null) error(error)
                    if (secret) password()
                },
        enabled = enabled,
        readOnly = readOnly,
        textStyle = style.copy(color = colors.foreground),
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        singleLine = maxLines == 1,
        minLines = lines,
        maxLines = maxLines,
        visualTransformation = transformation,
        interactionSource = source,
        cursorBrush = SolidColor(colors.foreground),
        decorationBox = { field ->
            // As wide as the control, so that centred text is centred in it.
            Box(
                Modifier.fillMaxWidth().padding(vertical = rem(if (maxLines == 1) 0.25f else 0.625f)),
                propagateMinConstraints = true,
            ) {
                if (value.isEmpty() && placeholder != null) {
                    val hidden = Modifier.clearAndSetSemantics {}
                    Label(placeholder, hidden, style, colors.mutedForeground, maxLines = 1)
                }
                field()
            }
        },
    )
}
