package com.rotaros.rui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.input.ImeAction
import com.rotaros.rui.icons.RuiIcons
import com.rotaros.rui.theme.ControlSize
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem

/** Find and replace, or go to line, above the text. */
@Composable
internal fun EditorBars(controller: EditorController) {
    val bar = controller.bar
    if (bar == EditorBar.None) return
    val labels = RuiTheme.labels
    val words = labels.editor
    val focus = remember { FocusRequester() }
    LaunchedEffect(bar) { focus.requestFocus() }
    FlowRow(
        Modifier.fillMaxWidth().padding(rem(0.5f)),
        horizontalArrangement = Arrangement.spacedBy(rem(0.5f)),
        verticalArrangement = Arrangement.spacedBy(rem(0.5f)),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        if (bar == EditorBar.GoToLine) {
            var line by remember { mutableStateOf("") }
            val go = {
                line.toIntOrNull()?.let(controller::goToLine)
                controller.bar = EditorBar.None
            }
            Field(line, { line = it }, words.goToLine, go, Modifier.focusRequester(focus))
            Button(words.go, go, size = ControlSize.Sm, variant = ButtonVariant.Outline)
        } else {
            val next = { controller.find() }
            Field(controller.search, { controller.search = it }, words.find, next, Modifier.focusRequester(focus))
            IconButton(RuiIcons.ArrowUp, labels.previous, { controller.find(false) }, size = ControlSize.Sm)
            IconButton(RuiIcons.ArrowDown, labels.next, next, size = ControlSize.Sm)
            Checkbox(controller.matchCase, { controller.matchCase = it }, words.matchCase)
            if (bar == EditorBar.Replace) {
                Field(controller.replacement, { controller.replacement = it }, words.replace, controller::replaceOne)
                Button(words.replaceOne, controller::replaceOne, size = ControlSize.Sm, variant = ButtonVariant.Outline)
                Button(words.replaceAll, controller::replaceAll, size = ControlSize.Sm, variant = ButtonVariant.Outline)
            }
        }
        IconButton(RuiIcons.X, labels.close, { controller.bar = EditorBar.None }, size = ControlSize.Sm)
    }
    Separator()
}

@Composable
private fun Field(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Input(
        value,
        onValueChange,
        label,
        modifier.width(rem(14f)),
        size = ControlSize.Sm,
        hideLabel = true,
        placeholder = label,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { onDone() }),
    )
}
