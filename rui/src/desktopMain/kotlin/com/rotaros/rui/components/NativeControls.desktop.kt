package com.rotaros.rui.components

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import com.rotaros.rui.theme.RuiTheme
import kotlinx.coroutines.delay
import kotlinx.datetime.LocalDate

internal actual val hasSystemControls: Boolean = false

@Composable
internal actual fun hasSystemPopups(): Boolean = LocalDesktopSystem.current != null

// A tap only, so that the trigger under it keeps the focus and the keys.
@Composable
internal actual fun NativeMenuAnchor(
    entries: List<NativeMenuEntry>,
    onPick: (Int) -> Unit,
    label: String?,
    modifier: Modifier,
) {
    val system = LocalDesktopSystem.current ?: return
    val items by rememberUpdatedState(entries)
    val pick by rememberUpdatedState(onPick)
    val dark by rememberUpdatedState(RuiTheme.colors.isDark)
    var bounds by remember { mutableStateOf(Rect.Zero) }
    Box(
        modifier
            .onGloballyPositioned { bounds = it.boundsInWindow() }
            .pointerHoverIcon(
                PointerIcon.Hand,
            ).pointerInput(system) {
                detectTapGestures {
                    val menu =
                        items.map {
                            DesktopMenuItem(it.label, it.enabled, it.danger, it.checked, it.section, it.heading)
                        }
                    val anchor = DesktopAnchor(bounds.left.toDp(), bounds.bottom.toDp(), bounds.width.toDp())
                    system.menu(menu, anchor, dark) { pick(it) }
                }
            },
    )
}

// Long enough for the alert to have left before it is asked for again.
private const val AGAIN = 600L

@Composable
internal actual fun NativeAlert(
    title: String,
    description: String,
    confirmLabel: String,
    cancelLabel: String,
    danger: Boolean,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
) {
    val system = LocalDesktopSystem.current ?: return
    val confirm by rememberUpdatedState(onConfirm)
    val cancel by rememberUpdatedState(onCancel)
    val dark = RuiTheme.colors.isDark
    var answers by remember { mutableStateOf(0) }
    // Still asked for after an answer, so it comes back.
    LaunchedEffect(answers, title, description) {
        if (answers > 0) delay(AGAIN)
        system.alert(DesktopAlert(title, description, confirmLabel, cancelLabel, danger), dark) { confirmed ->
            answers++
            if (confirmed) confirm() else cancel()
        }
    }
}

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
internal actual fun NativeRangeSheet(
    value: DateRange?,
    presets: List<DatePreset>,
    onValueChange: (DateRange) -> Unit,
    onClose: () -> Unit,
): Unit = Unit
