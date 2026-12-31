package com.rotaros.rui.foundation

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.Clipboard
import java.awt.datatransfer.DataFlavor
import java.awt.datatransfer.StringSelection
import java.awt.datatransfer.Transferable

@OptIn(ExperimentalComposeUiApi::class)
public actual suspend fun Clipboard.setText(text: String) {
    setClipEntry(ClipEntry(StringSelection(text)))
}

@OptIn(ExperimentalComposeUiApi::class)
public actual suspend fun Clipboard.getText(): String? {
    val content = getClipEntry()?.nativeClipEntry as? Transferable ?: return null
    if (!content.isDataFlavorSupported(DataFlavor.stringFlavor)) return null
    return content.getTransferData(DataFlavor.stringFlavor) as? String
}
