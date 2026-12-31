package com.rotaros.rui.components

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalFocusManager
import com.rotaros.rui.foundation.AnchoredPopup
import com.rotaros.rui.foundation.LocalFocusVisibility
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem

/** A list in a popup that the arrow keys walk through. [start] takes focus when it opens. */
@Composable
internal fun PopupList(
    modifier: Modifier = Modifier,
    start: FocusRequester? = null,
    content: @Composable () -> Unit,
) {
    val manager = LocalFocusManager.current
    val own = remember { FocusRequester() }
    val keyboard = LocalFocusVisibility.current.keyboard
    LaunchedEffect(Unit) {
        withFrameNanos {}
        if (start != null) {
            start.requestFocus()
        } else {
            own.requestFocus()
            if (keyboard) manager.moveFocus(FocusDirection.Next)
        }
    }
    PopupPanel(modifier) {
        ScrollArea(
            Modifier
                .onPreviewKeyEvent {
                    if (it.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                    when (it.key) {
                        Key.DirectionDown -> manager.moveFocus(FocusDirection.Next)
                        Key.DirectionUp -> manager.moveFocus(FocusDirection.Previous)
                        else -> return@onPreviewKeyEvent false
                    }
                    true
                }.focusRequester(own)
                .focusable()
                .heightIn(max = rem(20f))
                .width(IntrinsicSize.Max),
        ) {
            Column(Modifier.padding(rem(0.375f))) { content() }
        }
    }
}

/** Actions behind a [trigger]. The items go in [content], which gets the state to close the menu with. */
@Composable
public fun Menu(
    trigger: @Composable (OpenState) -> Unit,
    modifier: Modifier = Modifier,
    state: OpenState = rememberOpenState(),
    native: Boolean = RuiTheme.nativeControls,
    content: @Composable MenuScope.() -> Unit,
) {
    val system = native && hasSystemPopups()
    Box(modifier) {
        trigger(state)
        // A system menu only opens from its trigger, so one opened from code is the one of rui.
        if (system && !state.isOpen) NativeMenu(state, Modifier.matchParentSize(), content)
        if (state.isOpen) {
            val scope = remember(state) { MenuScope(state) }
            AnchoredPopup(onDismiss = state::close) {
                PopupList(Modifier.widthIn(min = rem(12f))) { scope.content() }
            }
        }
    }
}
