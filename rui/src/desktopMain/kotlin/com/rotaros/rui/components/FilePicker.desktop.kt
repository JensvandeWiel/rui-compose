@file:OptIn(ExperimentalComposeUiApi::class)

package com.rotaros.rui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.awt.LocalAwtWindow
import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.absolutePath
import io.github.vinceglb.filekit.dialogs.FileKitDialogParent
import io.github.vinceglb.filekit.dialogs.FileKitDialogSettings
import io.github.vinceglb.filekit.dialogs.FileKitMode
import io.github.vinceglb.filekit.dialogs.FileKitType
import io.github.vinceglb.filekit.dialogs.openDirectoryPicker
import io.github.vinceglb.filekit.dialogs.openFilePicker
import io.github.vinceglb.filekit.name
import io.github.vinceglb.filekit.size
import kotlinx.coroutines.launch

@Composable
public actual fun rememberFilePicker(
    multiple: Boolean,
    extensions: List<String>,
    onPicked: (List<PickedFile>) -> Unit,
): () -> Unit {
    val scope = rememberCoroutineScope()
    val picked by rememberUpdatedState(onPicked)
    // The window that owns the dialog, so that it cannot get lost behind the app.
    val window = LocalAwtWindow.current
    return {
        scope.launch {
            val type = FileKitType.File(extensions.toSet().ifEmpty { null })
            val settings =
                FileKitDialogSettings.createDefault().copy(parent = window?.let(FileKitDialogParent::awt))
            val files: List<PlatformFile> =
                if (multiple) {
                    FileKit.openFilePicker(type, FileKitMode.Multiple(), dialogSettings = settings).orEmpty()
                } else {
                    listOfNotNull(FileKit.openFilePicker(type, dialogSettings = settings))
                }
            if (files.isNotEmpty()) picked(files.map { PickedFile(it.name, it.size(), it.absolutePath()) })
        }
    }
}

@Composable
public actual fun rememberFolderPicker(onPicked: (String) -> Unit): () -> Unit {
    val scope = rememberCoroutineScope()
    val picked by rememberUpdatedState(onPicked)
    val window = LocalAwtWindow.current
    return {
        scope.launch {
            val settings =
                FileKitDialogSettings.createDefault().copy(parent = window?.let(FileKitDialogParent::awt))
            FileKit.openDirectoryPicker(dialogSettings = settings)?.let { picked(it.absolutePath()) }
        }
    }
}
