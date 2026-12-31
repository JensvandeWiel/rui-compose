package com.rotaros.rui.components

import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.currentTextStyle
import com.rotaros.rui.theme.rem

private const val PADDING = 0.625f
internal const val RESIZE_HANDLE: String = "resize"

/**
 * A field for several lines of text. It grows with what is in it from [minLines] to [maxLines] lines, and scrolls
 * after that. With [resizable] the corner can be dragged, between the same limits.
 */
@Composable
public fun Textarea(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    variant: FieldVariant = FieldVariant.Default,
    hideLabel: Boolean = false,
    hint: String? = null,
    error: String? = null,
    placeholder: String? = null,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    minLines: Int = 3,
    maxLines: Int = Int.MAX_VALUE,
    resizable: Boolean = true,
) {
    require(minLines in 1..maxLines) { "Textarea needs 1 <= minLines <= maxLines" }
    val source = remember { MutableInteractionSource() }
    var dragged by remember { mutableStateOf<Float?>(null) }
    var height by remember { mutableStateOf(0) }
    FieldFrame(label, modifier, hideLabel, hint, error) {
        FieldBox(source, variant = variant, enabled = enabled, invalid = error != null) {
            val density = LocalDensity.current
            val line = with(density) { currentTextStyle.lineHeight.toPx() }
            val padding = with(density) { rem(PADDING).toPx() * 2 }
            val shortest = line * minLines + padding
            val tallest = if (maxLines == Int.MAX_VALUE) Float.MAX_VALUE else line * maxLines + padding
            val fixed = dragged?.let { with(density) { it.coerceIn(shortest, tallest).toDp() } }
            TextControl(
                value,
                onValueChange,
                label,
                source,
                (if (fixed == null) Modifier else Modifier.height(fixed)).onSizeChanged { height = it.height },
                placeholder = placeholder,
                enabled = enabled,
                readOnly = readOnly,
                error = error,
                lines = minLines,
                maxLines = maxLines,
            )
            if (resizable && enabled) {
                ResizeHandle { by -> dragged = ((dragged ?: height.toFloat()) + by).coerceIn(shortest, tallest) }
            }
        }
    }
}

/** The two strokes in the corner that drag the field taller. */
@Composable
private fun RowScope.ResizeHandle(onDrag: (Float) -> Unit) {
    val drag by rememberUpdatedState(onDrag)
    val color = RuiTheme.colors.mutedForeground
    val stroke = rem(0.0625f)
    Box(
        Modifier
            .align(Alignment.Bottom)
            .size(rem(1f))
            .testTag(RESIZE_HANDLE)
            .pointerHoverIcon(PointerIcon.Hand)
            .pointerInput(Unit) {
                detectDragGestures { change, amount ->
                    change.consume()
                    drag(amount.y)
                }
            }.drawBehind {
                val width = stroke.toPx()
                val edge = size.width
                drawLine(color, Offset(edge * 0.2f, size.height * 0.8f), Offset(edge * 0.8f, edge * 0.2f), width)
                drawLine(color, Offset(edge * 0.55f, size.height * 0.8f), Offset(edge * 0.8f, edge * 0.55f), width)
            },
    )
}
