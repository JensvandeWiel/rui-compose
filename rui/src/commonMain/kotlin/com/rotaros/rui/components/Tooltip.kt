package com.rotaros.rui.components

import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import com.rotaros.rui.foundation.AnchoredPopup
import com.rotaros.rui.foundation.Label
import com.rotaros.rui.foundation.LocalFocusVisibility
import com.rotaros.rui.foundation.PopupSide
import com.rotaros.rui.foundation.surface
import com.rotaros.rui.theme.Radius
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem
import kotlinx.coroutines.delay

private const val DELAY = 500L

/**
 * A short explanation under the pointer or keyboard focus. It adds to the name of the control, it never replaces
 * it: give the control its own label.
 */
@Composable
public fun Tooltip(
    text: String,
    modifier: Modifier = Modifier,
    side: PopupSide = PopupSide.Top,
    content: @Composable () -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    val hovered by source.collectIsHoveredAsState()
    var focused by remember { mutableStateOf(false) }
    var shown by remember { mutableStateOf(false) }
    val keyboard = LocalFocusVisibility.current.keyboard
    LaunchedEffect(hovered, focused) {
        if (hovered) delay(DELAY)
        shown = hovered || focused && keyboard
    }
    Box(
        modifier
            .hoverable(source)
            .onFocusChanged { focused = it.hasFocus }
            .onPreviewKeyEvent {
                val dismiss = shown && it.type == KeyEventType.KeyDown && it.key == Key.Escape
                if (dismiss) shown = false
                dismiss
            },
    ) {
        content()
        if (shown) {
            AnchoredPopup({ shown = false }, side = side, focusable = false, centered = true) {
                Box(
                    Modifier
                        .widthIn(max = rem(18f))
                        .surface(Radius.sm, RuiTheme.colors.foreground)
                        .padding(horizontal = rem(0.625f), vertical = rem(0.375f)),
                ) {
                    Label(text, style = RuiTheme.typography.xs, color = RuiTheme.colors.background)
                }
            }
        }
    }
}
