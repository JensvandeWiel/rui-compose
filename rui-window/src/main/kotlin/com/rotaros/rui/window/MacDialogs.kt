package com.rotaros.rui.window

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogState
import androidx.compose.ui.window.DialogWindow
import com.rotaros.rui.components.DialogWindows
import com.rotaros.rui.components.LocalDesktopSystem
import com.rotaros.rui.components.LocalDialogResizable
import com.rotaros.rui.foundation.Label
import com.rotaros.rui.theme.RuiTheme

/** Dialogs whose title bar is macOS's own, clear over the colour of the app. */
internal object MacDialogs : DialogWindows {
    @Composable
    override fun Window(
        title: String,
        state: DialogState,
        onClose: () -> Unit,
        onKey: (KeyEvent) -> Boolean,
        content: @Composable () -> Unit,
    ) {
        startTall(state)
        DialogWindow(onClose, state, title = title, resizable = LocalDialogResizable.current, onKeyEvent = onKey) {
            remember(window) { window.useMacTitleBar() }
            val colors = RuiTheme.colors
            Column(Modifier.fillMaxSize().background(colors.surface)) {
                Box(Modifier.fillMaxWidth().height(macDialogBar), contentAlignment = Alignment.Center) {
                    Label(
                        title,
                        style = RuiTheme.typography.sm,
                        color = colors.foreground,
                        weight = FontWeight.Medium,
                        maxLines = 1,
                    )
                }
                // Its menus stand against this window, not the one that opened it.
                val system = remember(window) { MacSystem(window) }
                CompositionLocalProvider(LocalDesktopSystem provides system) {
                    Fitted(state, macDialogBar, content)
                }
            }
        }
    }
}

// The height of a macOS title bar without a toolbar.
private val macDialogBar = 32.dp
