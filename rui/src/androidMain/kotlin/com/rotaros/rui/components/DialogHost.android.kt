package com.rotaros.rui.components

import androidx.compose.runtime.Composable

@Composable
internal actual fun DialogHost(
    open: Boolean,
    dialog: DialogSpec,
) {
    OverlayDialog(open, dialog)
}
