package com.rotaros.rui.components

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import android.webkit.MimeTypeMap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private fun Context.describe(uri: Uri): PickedFile {
    var name = uri.lastPathSegment.orEmpty()
    var size = 0L
    contentResolver.query(uri, null, null, null, null)?.use { cursor ->
        if (cursor.moveToFirst()) {
            val nameAt = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            val sizeAt = cursor.getColumnIndex(OpenableColumns.SIZE)
            if (nameAt >= 0) name = cursor.getString(nameAt)
            if (sizeAt >= 0) size = cursor.getLong(sizeAt)
        }
    }
    return PickedFile(name, size, uri.toString())
}

@Composable
public actual fun rememberFilePicker(
    multiple: Boolean,
    extensions: List<String>,
    onPicked: (List<PickedFile>) -> Unit,
): () -> Unit {
    val context = LocalContext.current
    val types =
        extensions
            .mapNotNull { MimeTypeMap.getSingleton().getMimeTypeFromExtension(it) }
            .ifEmpty { listOf("*/*") }
            .toTypedArray()
    val many =
        rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
            if (uris.isNotEmpty()) onPicked(uris.map { context.describe(it) })
        }
    val one =
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) onPicked(listOf(context.describe(uri)))
        }
    return { if (multiple) many.launch(types) else one.launch(types) }
}

@Composable
public actual fun rememberFolderPicker(onPicked: (String) -> Unit): () -> Unit {
    val folder =
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
            if (uri != null) onPicked(uri.toString())
        }
    return { folder.launch(null) }
}
