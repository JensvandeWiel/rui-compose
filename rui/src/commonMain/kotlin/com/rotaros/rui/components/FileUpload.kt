package com.rotaros.rui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.rotaros.rui.icons.RuiIcons
import com.rotaros.rui.theme.RuiTheme

private const val KILO = 1024L

internal fun fileSize(bytes: Long): String =
    when {
        bytes < KILO -> "$bytes B"
        bytes < KILO * KILO -> "${bytes / KILO} kB"
        else -> "${bytes / (KILO * KILO)} MB"
    }

/**
 * Picks files and lists them. Sending them is up to the app. [extensions] such as "pdf" limit what can be chosen;
 * files over [maxBytes] are refused.
 */
@Composable
public fun FileUpload(
    files: List<PickedFile>,
    onFilesChange: (List<PickedFile>) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    multiple: Boolean = false,
    extensions: List<String> = emptyList(),
    maxBytes: Long = Long.MAX_VALUE,
    hint: String? = null,
    error: String? = null,
    enabled: Boolean = true,
) {
    val pick =
        rememberFilePicker(multiple, extensions) { picked ->
            val fitting = picked.filter { it.size <= maxBytes }
            onFilesChange(if (multiple) (files + fitting).distinctBy { it.location } else fitting.take(1))
        }
    FieldFrame(label, modifier, hint = hint, error = error) {
        Button(
            RuiTheme.labels.chooseFile,
            pick,
            icon = RuiIcons.Upload,
            variant = ButtonVariant.Outline,
            enabled = enabled,
        )
        if (files.isNotEmpty()) {
            ItemList(label) {
                for (file in files) {
                    ListItem(
                        file.name,
                        description = fileSize(file.size),
                        divider = file != files.last(),
                        end = {
                            IconButton(
                                RuiIcons.Trash2,
                                "${RuiTheme.labels.remove} ${file.name}",
                                { onFilesChange(files - file) },
                                enabled = enabled,
                            )
                        },
                    )
                }
            }
        }
    }
}
