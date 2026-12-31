package com.rotaros.rui.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import com.rotaros.rui.foundation.AnchoredPopup
import com.rotaros.rui.icons.RuiIcons
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem

/** The field and list of both comboboxes. Focus stays in the field; the arrows move a highlight in the list. */
@Composable
internal fun <T> ComboboxField(
    options: List<Option<T>>,
    query: String,
    filter: String,
    onQueryChange: (String) -> Unit,
    selected: Set<T>,
    onPick: (T) -> Unit,
    closeOnPick: Boolean,
    onClose: () -> Unit,
    label: String,
    modifier: Modifier,
    hideLabel: Boolean,
    hint: String?,
    error: String?,
    placeholder: String?,
    enabled: Boolean,
    chips: (@Composable () -> Unit)? = null,
) {
    val source = remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    var open by remember { mutableStateOf(false) }
    var highlight by remember { mutableStateOf(0) }
    var width by remember { mutableStateOf(0) }
    val shown = options.filter { it.label.contains(filter, ignoreCase = true) }

    fun close() {
        open = false
        onClose()
    }

    fun pick(option: Option<T>) {
        if (!option.enabled) return
        onPick(option.value)
        if (closeOnPick) open = false
    }

    LaunchedEffect(focused) { if (!focused) close() }

    FieldFrame(label, modifier, hideLabel, hint, error) {
        Box(Modifier.onSizeChanged { width = it.width }, propagateMinConstraints = true) {
            FieldBox(source, enabled = enabled, invalid = error != null, active = open) {
                FlowRow(
                    Modifier.weight(1f).padding(vertical = rem(0.25f)),
                    verticalArrangement = Arrangement.spacedBy(rem(0.25f)),
                    itemVerticalAlignment = Alignment.CenterVertically,
                ) {
                    chips?.invoke()
                    TextControl(
                        query,
                        {
                            open = true
                            highlight = 0
                            onQueryChange(it)
                        },
                        label,
                        source,
                        Modifier.onPreviewKeyEvent {
                            if (it.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                            when {
                                it.key == Key.DirectionDown && !open -> open = true
                                it.key == Key.DirectionDown ->
                                    highlight = (highlight + 1).coerceAtMost((shown.size - 1).coerceAtLeast(0))
                                it.key == Key.DirectionUp -> highlight = (highlight - 1).coerceAtLeast(0)
                                it.key == Key.Enter && open -> shown.getOrNull(highlight)?.let(::pick)
                                it.key == Key.Escape && open -> close()
                                it.key == Key.Tab -> {
                                    close()
                                    return@onPreviewKeyEvent false
                                }
                                else -> return@onPreviewKeyEvent false
                            }
                            true
                        },
                        placeholder = placeholder,
                        enabled = enabled,
                        error = error,
                    )
                }
                IconButton(
                    RuiIcons.ChevronDown,
                    label,
                    { if (open) close() else open = true },
                    size = com.rotaros.rui.theme.ControlSize.Sm,
                    enabled = enabled,
                )
            }
            if (open) {
                AnchoredPopup(onDismiss = ::close, focusable = false) {
                    PopupPanel(Modifier.width(with(LocalDensity.current) { width.toDp() })) {
                        ScrollArea(Modifier.heightIn(max = rem(20f))) {
                            Column(Modifier.padding(rem(0.375f))) {
                                if (shown.isEmpty()) ListHeading(RuiTheme.labels.noResults)
                                shown.forEachIndexed { index, option ->
                                    ListRow(
                                        option.label,
                                        { pick(option) },
                                        icon = option.icon,
                                        enabled = option.enabled,
                                        checked = option.value in selected,
                                        highlighted = index == highlight,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
