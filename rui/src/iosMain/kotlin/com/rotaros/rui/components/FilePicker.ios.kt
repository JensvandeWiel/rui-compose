package com.rotaros.rui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSFileManager
import platform.Foundation.NSFileSize
import platform.Foundation.NSNumber
import platform.Foundation.NSURL
import platform.UIKit.UIDocumentPickerDelegateProtocol
import platform.UIKit.UIDocumentPickerViewController
import platform.UniformTypeIdentifiers.UTType
import platform.darwin.NSObject

@Composable
public actual fun rememberFilePicker(
    multiple: Boolean,
    extensions: List<String>,
    onPicked: (List<PickedFile>) -> Unit,
): () -> Unit {
    val picked by rememberUpdatedState(onPicked)
    // The picker only holds its delegate weakly.
    val delegate = remember { PickerDelegate { picked(it) } }
    return {
        val types =
            extensions
                .mapNotNull { UTType.typeWithFilenameExtension(it) }
                .ifEmpty { listOfNotNull(UTType.typeWithIdentifier("public.item")) }
        val picker = UIDocumentPickerViewController(forOpeningContentTypes = types, asCopy = true)
        picker.allowsMultipleSelection = multiple
        picker.delegate = delegate
        topController()?.presentViewController(picker, animated = true, completion = null)
    }
}

@Composable
public actual fun rememberFolderPicker(onPicked: (String) -> Unit): () -> Unit {
    val picked by rememberUpdatedState(onPicked)
    val delegate = remember { PickerDelegate { picked(it.first().location) } }
    return {
        val types = listOfNotNull(UTType.typeWithIdentifier("public.folder"))
        val picker = UIDocumentPickerViewController(forOpeningContentTypes = types)
        picker.delegate = delegate
        topController()?.presentViewController(picker, animated = true, completion = null)
    }
}

private class PickerDelegate(
    private val onPicked: (List<PickedFile>) -> Unit,
) : NSObject(),
    UIDocumentPickerDelegateProtocol {
    override fun documentPicker(
        controller: UIDocumentPickerViewController,
        didPickDocumentsAtURLs: List<*>,
    ) {
        val files = didPickDocumentsAtURLs.filterIsInstance<NSURL>().map { it.describe() }
        if (files.isNotEmpty()) onPicked(files)
    }
}

@OptIn(ExperimentalForeignApi::class)
private fun NSURL.describe(): PickedFile {
    val attributes = path?.let { NSFileManager.defaultManager.attributesOfItemAtPath(it, null) }
    val size = (attributes?.get(NSFileSize) as? NSNumber)?.longLongValue ?: 0L
    return PickedFile(lastPathComponent.orEmpty(), size, absoluteString.orEmpty())
}
