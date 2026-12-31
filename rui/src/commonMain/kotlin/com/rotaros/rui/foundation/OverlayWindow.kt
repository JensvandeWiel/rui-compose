package com.rotaros.rui.foundation

import androidx.compose.runtime.Composable

/** A focusable window over all of the screen, for an [Overlay] to draw in. */
@Composable
internal expect fun OverlayWindow(
    onDismiss: () -> Unit,
    content: @Composable () -> Unit,
)
