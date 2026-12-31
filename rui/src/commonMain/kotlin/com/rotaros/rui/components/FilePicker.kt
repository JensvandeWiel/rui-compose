package com.rotaros.rui.components

import androidx.compose.runtime.Composable

/** A file the user picked. [location] is a path on desktop and a content URI on Android. */
public data class PickedFile(
    val name: String,
    val size: Long,
    val location: String,
)

/** Opens the system's file dialog; the returned function shows it. */
@Composable
public expect fun rememberFilePicker(
    multiple: Boolean,
    extensions: List<String>,
    onPicked: (List<PickedFile>) -> Unit,
): () -> Unit

/** As [rememberFilePicker], for a folder: a path on desktop and a content URI on Android and iOS. */
@Composable
public expect fun rememberFolderPicker(onPicked: (String) -> Unit): () -> Unit
