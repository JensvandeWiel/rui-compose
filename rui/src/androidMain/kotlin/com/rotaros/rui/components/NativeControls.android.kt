package com.rotaros.rui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import kotlinx.datetime.LocalDate

internal actual val hasSystemControls: Boolean = false

@Composable
internal actual fun NativeMenuAnchor(
    entries: List<NativeMenuEntry>,
    onPick: (Int) -> Unit,
    label: String?,
    modifier: Modifier,
): Unit = Unit

@Composable
internal actual fun NativeAlert(
    title: String,
    description: String,
    confirmLabel: String,
    cancelLabel: String,
    danger: Boolean,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
): Unit = Unit

@Composable
internal actual fun NativeContentSheet(
    onClose: () -> Unit,
    dismissible: Boolean,
    content: @Composable () -> Unit,
): Unit = Unit

@Composable
internal actual fun NativeSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    label: String,
    enabled: Boolean,
    modifier: Modifier,
): Unit = Unit

@Composable
internal actual fun NativeSegments(
    labels: List<String>,
    enabled: List<Boolean>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier,
): Unit = Unit

@Composable
internal actual fun NativeDateSheet(
    value: LocalDate?,
    onValueChange: (LocalDate) -> Unit,
    onClose: () -> Unit,
): Unit = Unit

@Composable
internal actual fun NativeTimeSheet(
    minutes: Int?,
    onValueChange: (Int) -> Unit,
    onClose: () -> Unit,
): Unit = Unit

@Composable
internal actual fun hasSystemPopups(): Boolean = false

@Composable
internal actual fun NativeRangeSheet(
    value: DateRange?,
    presets: List<DatePreset>,
    onValueChange: (DateRange) -> Unit,
    onClose: () -> Unit,
): Unit = Unit
