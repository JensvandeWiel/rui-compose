package com.rotaros.rui.components

import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.rotaros.rui.foundation.Icon
import com.rotaros.rui.foundation.Label
import com.rotaros.rui.foundation.control
import com.rotaros.rui.foundation.hovered
import com.rotaros.rui.foundation.surface
import com.rotaros.rui.icons.RuiIcons
import com.rotaros.rui.table.TableQuery
import com.rotaros.rui.theme.ControlSize
import com.rotaros.rui.theme.Metrics
import com.rotaros.rui.theme.Radius
import com.rotaros.rui.theme.RuiColors
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem

@Composable
internal fun RowFrame(
    modifier: Modifier,
    align: Alignment.Vertical = Alignment.CenterVertically,
    content: @Composable RowScope.() -> Unit,
) {
    // Centred content has room of its own; content at an edge would touch the line.
    val space = if (align == Alignment.CenterVertically) rem(0f) else rem(0.5f)
    Row(
        modifier
            .fillMaxWidth()
            .heightIn(min = Metrics.control(ControlSize.Md))
            .padding(horizontal = rem(0.75f), vertical = space),
        horizontalArrangement = Arrangement.spacedBy(rem(0.75f)),
        verticalAlignment = align,
        content = content,
    )
}

@Composable
internal fun selectedTint(): Color = RuiTheme.colors.accent.copy(alpha = RuiColors.TINT_SELECTED)

/** The ticked rows, and the keys of the rows that are shown. */
internal class Selection<K : Any>(
    val shown: List<K>,
    val selected: Set<K>,
    private val onChange: (Set<K>) -> Unit,
) {
    val all: Boolean get() = shown.isNotEmpty() && selected.containsAll(shown)
    val some: Boolean get() = shown.any { it in selected }

    fun setShown(ticked: Boolean) {
        onChange(if (ticked) selected + shown else selected - shown.toSet())
    }

    fun set(
        key: Any,
        ticked: Boolean,
    ) {
        val one = shown.firstOrNull { it == key } ?: return
        onChange(if (ticked) selected + one else selected - one)
    }
}

@Composable
internal fun <T> HeaderRow(
    columns: List<Column<T>>,
    query: TableQuery,
    onQueryChange: (TableQuery) -> Unit,
    selection: Selection<*>?,
    reorder: Boolean = false,
    toned: Boolean = false,
) {
    val muted = RuiTheme.colors.mutedForeground
    // Tinted as the rows are once every one of them is selected.
    val tint = if (selection?.all == true) Modifier.surface(RectangleShape, selectedTint()) else Modifier
    RowFrame(tint) {
        if (selection != null) {
            Checkbox(
                selection.all,
                selection::setShown,
                RuiTheme.labels.selectAll,
                hideLabel = true,
                indeterminate = !selection.all && selection.some,
            )
        }
        for (column in columns) {
            val align = if (column.numeric) Alignment.CenterEnd else Alignment.CenterStart
            // Lined up with the values under it, which stand beside the room of a tone's icon.
            val indent = if (toned && column === columns.first()) toneRoom() else rem(0f)
            Box(Modifier.weight(column.weight).padding(start = indent), contentAlignment = align) {
                if (column.field.sortBy == null) {
                    Label(column.header, style = RuiTheme.typography.xs, color = muted, weight = FontWeight.Medium)
                } else {
                    val source = remember { MutableInteractionSource() }
                    val sort = query.sort.firstOrNull { it.column == column.id }
                    val labels = RuiTheme.labels
                    Row(
                        Modifier
                            .heightIn(min = Metrics.control(ControlSize.Sm))
                            .control(source, Radius.sm, onClick = { onQueryChange(query.sortedBy(column.id)) })
                            .semantics {
                                if (sort != null) stateDescription = if (sort.ascending) labels.up else labels.down
                            },
                        horizontalArrangement = Arrangement.spacedBy(rem(0.25f)),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Label(column.header, style = RuiTheme.typography.xs, color = muted, weight = FontWeight.Medium)
                        val icon =
                            when (sort?.ascending) {
                                true -> RuiIcons.ArrowUp
                                false -> RuiIcons.ArrowDown
                                null -> RuiIcons.ArrowUpDown
                            }
                        Icon(icon, tint = muted)
                    }
                }
            }
        }
        if (reorder) Box(orderRoom())
    }
    Separator()
}

@Composable
internal fun <T> BodyRow(
    row: T,
    columns: List<Column<T>>,
    key: Any,
    selection: Selection<*>?,
    onRowClick: ((T) -> Unit)?,
    onCellChange: ((T, String, String) -> Unit)? = null,
    reorder: Reorder? = null,
    position: Int = 0,
    tone: Tone? = null,
    tones: Boolean = false,
    cellAlignment: Alignment.Vertical = Alignment.CenterVertically,
) {
    val source = remember { MutableInteractionSource() }
    val colors = RuiTheme.colors
    val selected = selection != null && key in selection.selected
    val tint =
        when {
            selected -> selectedTint()
            source.hovered() -> colors.hoverTint
            else -> colors.hoverTint.copy(alpha = 0f)
        }
    val control =
        if (onRowClick == null) {
            Modifier.hoverable(source)
        } else {
            Modifier.control(source, RectangleShape, insetRing = true) { onRowClick(row) }
        }
    val name =
        columns
            .firstOrNull()
            ?.field
            ?.value
            ?.invoke(row)
            .orEmpty()
    // Under the hover and selection tints, which stay as they are.
    val toned = tone?.tint ?: Color.Transparent
    RowFrame(control.surface(RectangleShape, toned).surface(RectangleShape, tint), cellAlignment) {
        if (selection != null) {
            Checkbox(
                selected,
                { selection.set(key, it) },
                "${RuiTheme.labels.selectRow} $name",
                hideLabel = true,
            )
        }
        for (column in columns) {
            val align = if (column.numeric) Alignment.CenterEnd else Alignment.CenterStart
            Box(
                Modifier.weight(column.weight).semantics(mergeDescendants = true) {
                    contentDescription = column.header
                },
                contentAlignment = align,
            ) {
                val first = column === columns.first()
                Toned(tone.takeIf { first }, reserve = tones && first) { CellContent(row, column, name, onCellChange) }
            }
        }
        reorder?.Buttons(position, name)
    }
    Separator()
}

/** What a cell shows: its field, the cell of the column, or its value as text. */
@Composable
internal fun <T> CellContent(
    row: T,
    column: Column<T>,
    name: String,
    onCellChange: ((T, String, String) -> Unit)?,
    weight: FontWeight? = null,
) {
    val cell = column.cell
    if (column.editor != null && onCellChange != null) {
        val label = "${column.header} ${RuiTheme.labels.of} $name"
        CellEditor(row, column, label) { onCellChange(row, column.id, it) }
    } else if (cell != null) {
        cell(row)
    } else {
        val type = RuiTheme.typography
        val style = if (column.numeric) type.sm.copy(fontFamily = type.mono) else type.sm
        val end = if (column.numeric) TextAlign.End else TextAlign.Start
        Label(column.field.value(row), style = style, weight = weight, align = end)
    }
}
