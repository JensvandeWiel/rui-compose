package com.rotaros.rui.components

import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import com.rotaros.rui.foundation.Label
import com.rotaros.rui.foundation.control
import com.rotaros.rui.foundation.hovered
import com.rotaros.rui.foundation.surface
import com.rotaros.rui.icons.RuiIcons
import com.rotaros.rui.table.Sort
import com.rotaros.rui.table.TableQuery
import com.rotaros.rui.theme.ControlSize
import com.rotaros.rui.theme.Metrics
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem
import androidx.compose.foundation.layout.Column as Stack

/** Above the cards, for what the header and the filter row do in a table: sorting and filtering. */
@Composable
internal fun <T> CardControls(
    columns: List<Column<T>>,
    query: TableQuery,
    onQueryChange: (TableQuery) -> Unit,
) {
    val sortable = columns.filter { it.field.sortBy != null }
    val filterable = columns.any { it.field.filter != null }
    if (sortable.isEmpty() && !filterable) return
    var filtering by remember { mutableStateOf(false) }
    val labels = RuiTheme.labels
    FlowRow(horizontalArrangement = Arrangement.spacedBy(rem(0.5f))) {
        if (sortable.isNotEmpty()) SortMenu(sortable, query, onQueryChange)
        if (filterable) {
            Button(
                labels.filters,
                { filtering = true },
                variant = ButtonVariant.Outline,
                size = ControlSize.Sm,
                icon = RuiIcons.ListFilter,
            )
        }
    }
    Drawer(filtering, { filtering = false }, labels.filters, hideTitle = true) {
        DataTableFilters(columns, query, onQueryChange, Modifier.fillMaxWidth(), AccordionVariant.Ghost)
    }
}

@Composable
private fun <T> SortMenu(
    columns: List<Column<T>>,
    query: TableQuery,
    onQueryChange: (TableQuery) -> Unit,
) {
    val labels = RuiTheme.labels
    val options =
        listOf(Option<Sort?>(null, labels.unsorted)) +
            columns.flatMap {
                listOf(
                    Option<Sort?>(Sort(it.id), "${it.header}, ${labels.ascending}"),
                    Option<Sort?>(Sort(it.id, ascending = false), "${it.header}, ${labels.descending}"),
                )
            }
    Menu(
        trigger = {
            Button(
                labels.sort,
                it::toggle,
                variant = ButtonVariant.Outline,
                size = ControlSize.Sm,
                icon = RuiIcons.ArrowUpDown,
            )
        },
    ) {
        MenuRadioGroup(options, query.sort.firstOrNull(), {
            onQueryChange(query.copy(sort = listOfNotNull(it), page = 1))
        })
    }
}

/** Ticks every row, as the box in the header of a table does. */
@Composable
internal fun CardsHeader(selection: Selection<*>) {
    Row(Modifier.padding(horizontal = rem(0.75f)).heightIn(min = Metrics.control(ControlSize.Md))) {
        Checkbox(
            selection.all,
            selection::setShown,
            RuiTheme.labels.selectAll,
            indeterminate = !selection.all && selection.some,
        )
    }
    Separator()
}

/** A row as a card: the box and the title on the first line, the other values under it, each after its header. */
@Composable
internal fun <T> CardRow(
    row: T,
    columns: List<Column<T>>,
    key: Any,
    selection: Selection<*>?,
    onRowClick: ((T) -> Unit)?,
    onCellChange: ((T, String, String) -> Unit)?,
    reorder: Reorder?,
    position: Int,
    tone: Tone? = null,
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
    val heading = columns.firstOrNull { it.mobile == ColumnMobile.Title } ?: columns.firstOrNull()
    val name =
        heading
            ?.field
            ?.value
            ?.invoke(row)
            .orEmpty()
    Stack(
        control
            .surface(RectangleShape, tone?.tint ?: Color.Transparent)
            .surface(RectangleShape, tint)
            .fillMaxWidth()
            .padding(rem(0.75f)),
        verticalArrangement = Arrangement.spacedBy(rem(0.5f)),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(rem(0.5f)),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (selection != null) {
                Checkbox(
                    selected,
                    { selection.set(key, it) },
                    "${RuiTheme.labels.selectRow} $name",
                    hideLabel = true,
                )
            }
            if (heading != null) {
                Toned(tone, Modifier.weight(1f)) { CellContent(row, heading, name, onCellChange, FontWeight.SemiBold) }
            }
        }
        for (column in columns) {
            if (column === heading || column.mobile == ColumnMobile.Hidden) continue
            Row(
                Modifier.fillMaxWidth().semantics(mergeDescendants = true) { contentDescription = column.header },
                horizontalArrangement = Arrangement.spacedBy(rem(1f)),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Label(column.header, style = RuiTheme.typography.sm, color = colors.mutedForeground)
                Box(Modifier.weight(1f), contentAlignment = Alignment.CenterEnd) {
                    CellContent(row, column, name, onCellChange)
                }
            }
        }
        if (reorder != null) Box(Modifier.align(Alignment.End)) { reorder.Buttons(position, name) }
    }
    Separator()
}
