package com.rotaros.rui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.rotaros.rui.foundation.AnchoredPopup
import com.rotaros.rui.foundation.PopupSide
import com.rotaros.rui.theme.rem

/** Whether something is open. Give your own to open or close it from outside. */
public class OpenState(
    open: Boolean = false,
) {
    public var isOpen: Boolean by mutableStateOf(open)

    public fun open() {
        isOpen = true
    }

    public fun close() {
        isOpen = false
    }

    public fun toggle() {
        isOpen = !isOpen
    }
}

@Composable
public fun rememberOpenState(open: Boolean = false): OpenState = remember { OpenState(open) }

/** A panel at its [trigger] with anything in it. */
@Composable
public fun Popover(
    trigger: @Composable (OpenState) -> Unit,
    modifier: Modifier = Modifier,
    state: OpenState = rememberOpenState(),
    side: PopupSide = PopupSide.Bottom,
    content: @Composable (OpenState) -> Unit,
) {
    Box(modifier) {
        trigger(state)
        if (state.isOpen) {
            AnchoredPopup(onDismiss = state::close, side = side) {
                PopupPanel(Modifier.widthIn(max = rem(24f))) {
                    Box(Modifier.padding(rem(1f))) { content(state) }
                }
            }
        }
    }
}
