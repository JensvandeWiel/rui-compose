package com.rotaros.rui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.UIKitView
import kotlinx.cinterop.ExperimentalForeignApi
import platform.UIKit.UIAction
import platform.UIKit.UIButton
import platform.UIKit.UIButtonTypeCustom
import platform.UIKit.UIImage
import platform.UIKit.UIMenu
import platform.UIKit.UIMenuElementAttributesDestructive
import platform.UIKit.UIMenuElementAttributesDisabled
import platform.UIKit.UIMenuElementState
import platform.UIKit.UIMenuOptionsDisplayInline
import platform.UIKit.accessibilityLabel

@OptIn(ExperimentalForeignApi::class, ExperimentalComposeUiApi::class)
@Composable
internal actual fun NativeMenuAnchor(
    entries: List<NativeMenuEntry>,
    onPick: (Int) -> Unit,
    label: String?,
    modifier: Modifier,
) {
    val pick by rememberUpdatedState(onPick)
    val images = entries.map { entry -> entry.icon?.let { rememberTabImage(it) } }
    UIKitView(
        factory = {
            UIButton.buttonWithType(UIButtonTypeCustom).also { it.showsMenuAsPrimaryAction = true }
        },
        modifier = modifier,
        update = { button ->
            button.menu = menu(entries, images) { pick(it) }
            if (label != null) button.accessibilityLabel = label
        },
        properties = overlaid,
    )
}

/** Each section stands inline in the menu, with a line before it. */
private fun menu(
    entries: List<NativeMenuEntry>,
    images: List<UIImage?>,
    pick: (Int) -> Unit,
): UIMenu {
    val sections =
        entries.withIndex().groupBy { it.value.section }.values.map { section ->
            val actions = section.map { (index, entry) -> action(entry, images[index]) { pick(index) } }
            UIMenu.menuWithTitle(
                section
                    .first()
                    .value.heading
                    .orEmpty(),
                image = null,
                identifier = null,
                options = UIMenuOptionsDisplayInline,
                children = actions,
            )
        }
    return UIMenu.menuWithTitle("", children = sections)
}

private fun action(
    entry: NativeMenuEntry,
    image: UIImage?,
    pick: () -> Unit,
): UIAction {
    val action = UIAction.actionWithTitle(entry.label, image = image, identifier = null) { pick() }
    action.state =
        if (entry.checked) UIMenuElementState.UIMenuElementStateOn else UIMenuElementState.UIMenuElementStateOff
    var attributes = 0uL
    if (entry.danger) attributes = attributes or UIMenuElementAttributesDestructive
    if (!entry.enabled) attributes = attributes or UIMenuElementAttributesDisabled
    action.attributes = attributes
    return action
}
