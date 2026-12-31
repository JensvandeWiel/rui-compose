package com.rotaros.rui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.UIKitInteropProperties
import androidx.compose.ui.viewinterop.UIKitView
import com.rotaros.rui.theme.RuiTheme
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.ObjCAction
import platform.Foundation.NSSelectorFromString
import platform.UIKit.UIControlEventValueChanged
import platform.UIKit.UISegmentedControl
import platform.UIKit.UISwitch
import platform.UIKit.accessibilityLabel
import platform.darwin.NSObject

internal actual val hasSystemControls: Boolean = true

// Over the Compose canvas, where the system's glass and popups have the page under them.
@OptIn(ExperimentalComposeUiApi::class)
internal val overlaid = UIKitInteropProperties(placedAsOverlay = true, isNativeAccessibilityEnabled = true)

/** What UIKit calls when a control changes. */
@OptIn(BetaInteropApi::class)
internal class ControlTarget(
    private val changed: () -> Unit,
) : NSObject() {
    @ObjCAction
    fun changed() = changed.invoke()
}

@OptIn(ExperimentalForeignApi::class)
internal val controlChanged get() = NSSelectorFromString("changed")

@OptIn(ExperimentalForeignApi::class, ExperimentalComposeUiApi::class)
@Composable
internal actual fun NativeSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    label: String,
    enabled: Boolean,
    modifier: Modifier,
) {
    val change by rememberUpdatedState(onCheckedChange)
    // Counted so that a change the caller turns down is put back.
    var changes by remember { mutableStateOf(0) }
    val view = remember { UISwitch() }
    val target =
        remember {
            ControlTarget {
                change(view.isOn())
                changes++
            }
        }
    val tint = RuiTheme.colors.accent.toUIColor()
    UIKitView(
        factory = { view.also { it.addTarget(target, controlChanged, UIControlEventValueChanged) } },
        modifier = modifier,
        update = {
            changes.let { _ -> it.setOn(checked, animated = true) }
            it.enabled = enabled
            it.onTintColor = tint
            it.accessibilityLabel = label
        },
        properties = overlaid,
    )
}

@OptIn(ExperimentalForeignApi::class, ExperimentalComposeUiApi::class)
@Composable
internal actual fun NativeSegments(
    labels: List<String>,
    enabled: List<Boolean>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier,
) {
    val select by rememberUpdatedState(onSelect)
    var changes by remember { mutableStateOf(0) }
    val view = remember(labels) { UISegmentedControl(items = labels) }
    val target =
        remember(view) {
            ControlTarget {
                select(view.selectedSegmentIndex.toInt())
                changes++
            }
        }
    UIKitView(
        factory = { view.also { it.addTarget(target, controlChanged, UIControlEventValueChanged) } },
        modifier = modifier,
        update = {
            changes.let { _ -> it.selectedSegmentIndex = selected.toLong() }
            enabled.forEachIndexed { index, works -> it.setEnabled(works, forSegmentAtIndex = index.toULong()) }
        },
        properties = overlaid,
    )
}

@Composable
internal actual fun hasSystemPopups(): Boolean = true
