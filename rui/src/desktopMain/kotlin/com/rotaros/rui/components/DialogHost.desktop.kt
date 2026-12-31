@file:OptIn(ExperimentalComposeUiApi::class)

package com.rotaros.rui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.awt.LocalAwtWindow
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.window.DialogState
import androidx.compose.ui.window.DialogWindow
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import androidx.compose.ui.window.rememberDialogState
import com.rotaros.rui.foundation.LocalFocusVisibility
import com.rotaros.rui.foundation.WindowOrigin
import com.rotaros.rui.foundation.trackFocusVisibility
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem

/** The kind of window a dialog opens. [onKey] handles the keys the content did not. */
public interface DialogWindows {
    @Composable
    public fun Window(
        title: String,
        state: DialogState,
        onClose: () -> Unit,
        onKey: (KeyEvent) -> Boolean,
        content: @Composable () -> Unit,
    )
}

/** Set it to give dialogs other windows, such as ones with a title bar in the colours of the app. */
public val LocalDialogWindows: ProvidableCompositionLocal<DialogWindows?> = compositionLocalOf { null }

/** Dialogs with the title bar of the system. */
private object SystemDialogWindows : DialogWindows {
    @Composable
    override fun Window(
        title: String,
        state: DialogState,
        onClose: () -> Unit,
        onKey: (KeyEvent) -> Boolean,
        content: @Composable () -> Unit,
    ) {
        DialogWindow(onClose, state, title = title, resizable = false, onKeyEvent = onKey) { content() }
    }
}

@Composable
internal actual fun DialogHost(
    open: Boolean,
    dialog: DialogSpec,
) {
    // Off screen, as in a test, there is no window to open another one from.
    val windows = LocalDialogWindows.current ?: SystemDialogWindows.takeIf { LocalAwtWindow.current != null }
    if (windows == null) {
        OverlayDialog(open, dialog)
    } else {
        if (LocalAwtWindow.current != null) Backdrop(open)
        if (open) DialogInWindow(windows, dialog)
    }
}

/** Dims the window that a dialog's window stands over. The system already keeps clicks from it. */
@Composable
private fun Backdrop(open: Boolean) {
    val alpha = remember { Animatable(0f) }
    val spec = RuiTheme.motion.spec<Float>(RuiTheme.motion.duration)
    LaunchedEffect(open) { alpha.animateTo(if (open) 1f else 0f, spec) }
    if (!open && alpha.value == 0f) return
    // Not focusable, so that focus stays on what opened the dialog.
    Popup(popupPositionProvider = WindowOrigin, properties = PopupProperties(focusable = false)) {
        Box(Modifier.fillMaxSize().alpha(alpha.value).background(RuiTheme.colors.backdrop))
    }
}

@Composable
private fun DialogInWindow(
    windows: DialogWindows,
    dialog: DialogSpec,
) {
    val state = rememberDialogState(size = DpSize(rem(dialog.maxWidth), Dp.Unspecified))
    // A window starts from the system's settings, so what the app changed is passed on.
    val fontScale = LocalDensity.current.fontScale
    val direction = LocalLayoutDirection.current
    val focus = LocalFocusVisibility.current
    val escape: (KeyEvent) -> Boolean = {
        val pressed = it.type == KeyEventType.KeyDown && it.key == Key.Escape
        if (pressed) dialog.onClose()
        pressed
    }
    windows.Window(dialog.title, state, dialog.onClose, escape) {
        val window = LocalAwtWindow.current
        // Again when it has fitted its content, a frame after the window got the new size.
        LaunchedEffect(window, state.size) {
            withFrameNanos { }
            window?.setLocationRelativeTo(window.owner)
        }
        CompositionLocalProvider(
            LocalDensity provides Density(LocalDensity.current.density, fontScale),
            LocalLayoutDirection provides direction,
        ) {
            val surface = Modifier.background(RuiTheme.colors.surface).trackFocusVisibility(focus)
            Box(surface) {
                ScrollArea(Modifier.fillMaxWidth()) {
                    DialogBody(dialog, dialog.modifier.fillMaxWidth())
                }
            }
        }
    }
}
