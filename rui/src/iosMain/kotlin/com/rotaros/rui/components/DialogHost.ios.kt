package com.rotaros.rui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.rotaros.rui.theme.rem

@Composable
internal actual fun DialogHost(
    open: Boolean,
    dialog: DialogSpec,
) {
    if (!dialog.native) return OverlayDialog(open, dialog)
    if (!open) return
    NativeContentSheet(dialog.onClose, dialog.dismissible) {
        ScrollArea {
            DialogBody(dialog, Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(rem(1f))) {
                    Heading(dialog.title, scale = HeadingScale.Md)
                }
            }
        }
    }
}
