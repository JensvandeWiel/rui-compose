package com.rotaros.rui.components

import androidx.compose.runtime.Composable

@Composable
internal actual fun NativeSheet(
    title: String,
    rows: List<NativeRow>,
    onClose: () -> Unit,
): Unit = Unit
