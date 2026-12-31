package com.rotaros.rui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

internal class Draft(
    val text: String,
    val onChange: (String) -> Unit,
)

/**
 * What a field shows while its value lives elsewhere. That owner may answer a few keys late, and writing such an
 * answer into the field would undo what was typed since.
 */
@Composable
internal fun rememberDraft(
    value: String,
    onValueChange: (String) -> Unit,
): Draft {
    var text by remember { mutableStateOf(value) }
    val sent = remember { ArrayDeque<String>() }
    LaunchedEffect(value) {
        val at = sent.indexOf(value)
        if (at >= 0) {
            repeat(at + 1) { sent.removeFirst() }
        } else {
            sent.clear()
            text = value
        }
    }
    return Draft(text) {
        text = it
        sent.add(it)
        onValueChange(it)
    }
}
