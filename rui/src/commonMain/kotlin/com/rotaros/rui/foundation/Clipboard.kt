package com.rotaros.rui.foundation

import androidx.compose.ui.platform.Clipboard

/** Puts plain text on the clipboard. */
public expect suspend fun Clipboard.setText(text: String)

/** The plain text on the clipboard, or null when there is none. */
public expect suspend fun Clipboard.getText(): String?
