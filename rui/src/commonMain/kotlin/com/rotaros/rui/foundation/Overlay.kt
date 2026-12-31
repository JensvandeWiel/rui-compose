package com.rotaros.rui.foundation

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusTarget
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import com.rotaros.rui.theme.RuiTheme

/**
 * A layer over the whole window with a dimmed backdrop, for dialogs and drawers. It fades in and out, and focus
 * stays inside. [content] gets how far it has opened, from 0 to 1.
 */
@Composable
internal fun Overlay(
    open: Boolean,
    onDismiss: () -> Unit,
    dismissOnOutside: Boolean = true,
    alignment: Alignment = Alignment.Center,
    millis: Int = RuiTheme.motion.duration,
    content: @Composable (progress: Float) -> Unit,
) {
    val progress = remember { Animatable(0f) }
    val spec = RuiTheme.motion.spec<Float>(millis)
    LaunchedEffect(open) { progress.animateTo(if (open) 1f else 0f, spec) }
    if (!open && progress.value == 0f) return

    val focus = LocalFocusVisibility.current
    val backdrop = RuiTheme.colors.backdrop
    val requester = remember { FocusRequester() }
    OverlayWindow(onDismiss) {
        Box(
            Modifier
                .fillMaxSize()
                .trackFocusVisibility(focus)
                .onKeyEvent {
                    val escape = it.type == KeyEventType.KeyDown && it.key == Key.Escape
                    if (escape) onDismiss()
                    escape
                }.focusRequester(requester)
                .focusTarget(),
        ) {
            Box(
                Modifier
                    .fillMaxSize()
                    .alpha(progress.value)
                    .background(backdrop)
                    .pointerInput(dismissOnOutside, onDismiss) {
                        detectTapGestures { if (dismissOnOutside) onDismiss() }
                    },
            )
            Box(Modifier.align(alignment).alpha(progress.value)) { content(progress.value) }
        }
        LaunchedEffect(Unit) { requester.requestFocus() }
    }
}
