package com.rotaros.rui.components

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.ZeroCornerSize
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import com.rotaros.rui.foundation.Label
import com.rotaros.rui.foundation.LocalFocusVisibility
import com.rotaros.rui.foundation.outlineWhen
import com.rotaros.rui.foundation.surface
import com.rotaros.rui.theme.ControlSize
import com.rotaros.rui.theme.Metrics
import com.rotaros.rui.theme.Radius
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.mix
import com.rotaros.rui.theme.rem

private fun TerminalCommands.send() {
    if (field.text.isNotBlank()) submit(listOf(field.text))
}

private fun TerminalCommands.key(event: KeyEvent): Boolean {
    if (event.type != KeyEventType.KeyDown) return false
    when (event.key) {
        Key.Enter, Key.NumPadEnter -> send()
        Key.DirectionUp -> recall(-1)
        Key.DirectionDown -> recall(1)
        // Without something to complete, Tab moves on as everywhere.
        Key.Tab -> if (event.isShiftPressed || completer == null || field.text.isBlank()) return false else offer()
        Key.Escape -> if (field.text.isEmpty()) return false else cancel()
        else -> return false
    }
    return true
}

/** The command line of a `Terminal`, with what could complete it. [pinned] is the one that stays at the bottom. */
@Composable
internal fun TerminalPrompt(
    commands: TerminalCommands,
    label: String,
    prompt: String,
    pinned: Boolean,
    enabled: Boolean,
    disabledReason: String?,
    keys: (KeyEvent) -> Boolean,
) {
    val colors = RuiTheme.colors
    val typography = RuiTheme.typography
    val style = typography.sm.copy(fontFamily = typography.mono, color = colors.foreground)
    val source = remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    val log = RuiTheme.labels.log
    val name = "$label, ${log.command}"
    val focus = remember { FocusRequester() }
    val typing = enabled || disabledReason == null

    if (commands.choices.isNotEmpty()) {
        FlowRow(
            Modifier.fillMaxWidth().padding(horizontal = rem(0.5f)).semantics { contentDescription = log.completions },
            horizontalArrangement = Arrangement.spacedBy(rem(0.25f)),
        ) {
            for (choice in commands.choices) {
                Button(
                    choice.value,
                    { commands.choose(choice.value) },
                    variant = ButtonVariant.Outline,
                    size = ControlSize.Sm,
                )
            }
        }
    }
    commands.failure?.let {
        Label(
            "${log.failed}: $it",
            Modifier.padding(horizontal = rem(0.75f)).semantics { liveRegion = LiveRegionMode.Assertive },
            typography.sm,
            colors.error,
        )
    }
    // Pinned it looks like a field: focus tints it, and the ring follows the corners of the frame.
    if (pinned) Separator(color = if (focused) colors.accent else colors.border)
    val frame = Radius.lg
    val corners =
        frame.copy(
            topStart = ZeroCornerSize,
            topEnd = ZeroCornerSize,
            bottomStart = if (pinned) frame.bottomStart else ZeroCornerSize,
            bottomEnd = if (pinned) frame.bottomEnd else ZeroCornerSize,
        )
    val tint = if (pinned && focused) mix(colors.accent, colors.fieldTint, colors.surfaceRaised) else Color.Unspecified
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = Metrics.control(if (pinned) ControlSize.Md else ControlSize.Sm))
            .outlineWhen(focused && LocalFocusVisibility.current.keyboard, corners, inset = true)
            .surface(corners, tint)
            // The whole line takes a tap: the field itself is only as high as its text.
            .pointerInput(typing) { detectTapGestures { if (typing) focus.requestFocus() } }
            .padding(horizontal = rem(0.75f)),
        horizontalArrangement = Arrangement.spacedBy(rem(0.5f)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Label(prompt.trimEnd(), style = style, color = colors.mutedForeground)
        if (!enabled && disabledReason != null) {
            Label(disabledReason, style = style, color = colors.mutedForeground)
        } else {
            BasicTextField(
                commands.field,
                commands::type,
                Modifier
                    .weight(1f)
                    .focusRequester(focus)
                    .onPreviewKeyEvent { keys(it) || commands.key(it) }
                    .semantics { contentDescription = name },
                enabled = enabled,
                singleLine = true,
                // A soft keyboard would else offer to correct commands, and only close on Enter.
                keyboardOptions = KeyboardOptions(autoCorrectEnabled = false, imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { commands.send() }),
                textStyle = style,
                cursorBrush = SolidColor(colors.foreground),
                interactionSource = source,
            )
        }
        if (commands.pending) Loading(size = ControlSize.Sm)
    }
}
