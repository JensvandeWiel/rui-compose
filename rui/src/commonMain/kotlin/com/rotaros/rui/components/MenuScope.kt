package com.rotaros.rui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import com.rotaros.rui.theme.rem

/** The parts of a [Menu]. */
public class MenuScope internal constructor(
    private val state: OpenState,
    /** Set where the items are only read, to fill a system menu. */
    private val native: NativeMenuItems? = null,
) {
    /** An action; the menu closes after it. */
    @Composable
    public fun MenuItem(
        text: String,
        onClick: () -> Unit,
        icon: ImageVector? = null,
        enabled: Boolean = true,
        tone: Tone = Tone.Neutral,
    ) {
        if (native != null) {
            return native.Item(NativeMenuEntry(text, icon, enabled, danger = tone == Tone.Error), onClick)
        }
        ListRow(
            text,
            {
                state.close()
                onClick()
            },
            icon = icon,
            enabled = enabled,
            tone = tone,
        )
    }

    /** A setting in a menu; the menu stays open. */
    @Composable
    public fun MenuCheckboxItem(
        text: String,
        checked: Boolean,
        onCheckedChange: (Boolean) -> Unit,
        enabled: Boolean = true,
    ) {
        if (native != null) {
            return native.Item(
                NativeMenuEntry(text, enabled = enabled, checked = checked),
            ) { onCheckedChange(!checked) }
        }
        ListRow(text, { onCheckedChange(!checked) }, enabled = enabled, checked = checked, role = Role.Checkbox)
    }

    /** One of a few, with a check on the chosen one. */
    @Composable
    public fun <T> MenuRadioGroup(
        options: List<Option<T>>,
        value: T,
        onValueChange: (T) -> Unit,
        label: String? = null,
    ) {
        if (native != null) {
            native.Section(label) {
                for (option in options) {
                    val entry =
                        NativeMenuEntry(
                            option.label,
                            option.icon,
                            option.enabled,
                            checked =
                                option.value == value,
                        )
                    native.Item(entry) { onValueChange(option.value) }
                }
            }
            return
        }
        if (label != null) ListHeading(label)
        for (option in options) {
            ListRow(
                option.label,
                { onValueChange(option.value) },
                icon = option.icon,
                enabled = option.enabled,
                checked = option.value == value,
                role = Role.RadioButton,
            )
        }
    }

    @Composable
    public fun MenuGroup(
        label: String,
        content: @Composable MenuScope.() -> Unit,
    ) {
        if (native != null) return native.Section(label) { content() }
        ListHeading(label)
        content()
    }

    @Composable
    public fun MenuSeparator() {
        if (native != null) return native.divider()
        Separator(Modifier.padding(vertical = rem(0.25f)))
    }
}
