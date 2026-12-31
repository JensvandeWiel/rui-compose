package com.rotaros.rui.foundation

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.Clipboard

@OptIn(ExperimentalComposeUiApi::class)
public actual suspend fun Clipboard.setText(text: String) {
    setClipEntry(ClipEntry.withPlainText(text))
}

@OptIn(ExperimentalComposeUiApi::class)
public actual suspend fun Clipboard.getText(): String? = getClipEntry()?.getPlainText()
