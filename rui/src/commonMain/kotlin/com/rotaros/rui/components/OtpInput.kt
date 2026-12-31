package com.rotaros.rui.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import com.rotaros.rui.foundation.Label
import com.rotaros.rui.theme.ControlSize
import com.rotaros.rui.theme.Metrics
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem

private const val DEFAULT_LENGTH = 6

/**
 * A code from a message or an authenticator app, one box per character. It is one field underneath, so pasting
 * fills every box. It takes digits, unless [letters].
 */
@Composable
public fun OtpInput(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    size: ControlSize = ControlSize.Md,
    hideLabel: Boolean = false,
    hint: String? = null,
    error: String? = null,
    enabled: Boolean = true,
    length: Int = DEFAULT_LENGTH,
    groupSize: Int? = null,
    mask: Boolean = false,
    letters: Boolean = false,
    onComplete: (String) -> Unit = {},
) {
    val source = remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    FieldFrame(label, modifier, hideLabel, hint, error) {
        BasicTextField(
            value = TextFieldValue(value, TextRange(value.length)),
            onValueChange = { changed ->
                val next = changed.text.filter { if (letters) it.isLetterOrDigit() else it.isDigit() }.take(length)
                if (next != value) {
                    onValueChange(next)
                    if (next.length == length) onComplete(next)
                }
            },
            modifier = Modifier.semantics { contentDescription = label },
            enabled = enabled,
            singleLine = true,
            keyboardOptions =
                KeyboardOptions(keyboardType = if (letters) KeyboardType.Ascii else KeyboardType.NumberPassword),
            interactionSource = source,
            decorationBox = {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(rem(0.5f)),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    repeat(length) { index ->
                        if (groupSize != null && index > 0 && index % groupSize == 0) {
                            Label("–", color = RuiTheme.colors.mutedForeground)
                        }
                        val current = focused && index == value.length.coerceAtMost(length - 1)
                        FieldBox(
                            remember { MutableInteractionSource() },
                            Modifier.size(Metrics.control(size)),
                            enabled = enabled,
                            invalid = error != null,
                            active = current,
                            padding = rem(0f),
                        ) {
                            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                                val character = value.getOrNull(index)?.toString().orEmpty()
                                Label(if (mask && character.isNotEmpty()) "•" else character)
                            }
                        }
                    }
                }
            },
        )
    }
}
