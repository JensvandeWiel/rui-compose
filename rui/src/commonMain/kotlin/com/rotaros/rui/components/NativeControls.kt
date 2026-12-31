package com.rotaros.rui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import kotlinx.datetime.LocalDate

/** Whether this platform has the controls below. Where it has not, they are never called. */
internal expect val hasSystemControls: Boolean

/** Whether the system can show menus and alerts, which some platforms can without having the controls. */
@Composable
internal expect fun hasSystemPopups(): Boolean

/** One entry of a system menu. Entries with the same [section] stand together, under [heading] if it has one. */
internal data class NativeMenuEntry(
    val label: String,
    val icon: ImageVector? = null,
    val enabled: Boolean = true,
    val danger: Boolean = false,
    val checked: Boolean = false,
    val section: Int = 0,
    val heading: String? = null,
)

/** A clear layer over a trigger that opens a system menu when pressed. */
@Composable
internal expect fun NativeMenuAnchor(
    entries: List<NativeMenuEntry>,
    onPick: (Int) -> Unit,
    label: String?,
    modifier: Modifier,
)

/** The system's alert. It closes itself on either button. */
@Composable
internal expect fun NativeAlert(
    title: String,
    description: String,
    confirmLabel: String,
    cancelLabel: String,
    danger: Boolean,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
)

/** A sheet of the system holding Compose [content]. */
@Composable
internal expect fun NativeContentSheet(
    onClose: () -> Unit,
    dismissible: Boolean,
    content: @Composable () -> Unit,
)

@Composable
internal expect fun NativeSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    label: String,
    enabled: Boolean,
    modifier: Modifier,
)

@Composable
internal expect fun NativeSegments(
    labels: List<String>,
    enabled: List<Boolean>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier,
)

/** A sheet with the system's calendar. */
@Composable
internal expect fun NativeDateSheet(
    value: LocalDate?,
    onValueChange: (LocalDate) -> Unit,
    onClose: () -> Unit,
)

/** A sheet with the system's calendar for a range, and a menu of [presets]. */
@Composable
internal expect fun NativeRangeSheet(
    value: DateRange?,
    presets: List<DatePreset>,
    onValueChange: (DateRange) -> Unit,
    onClose: () -> Unit,
)

/** A sheet with wheels for a time of day, [minutes] from midnight. */
@Composable
internal expect fun NativeTimeSheet(
    minutes: Int?,
    onValueChange: (Int) -> Unit,
    onClose: () -> Unit,
)
