package com.rotaros.rui.components

import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import com.rotaros.rui.foundation.Label
import com.rotaros.rui.icons.RuiIcons
import com.rotaros.rui.table.FilterValue
import com.rotaros.rui.table.TableQuery
import com.rotaros.rui.theme.ControlSize
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem

/**
 * The filters of a table as a panel to put beside it, one section for each column that can be filtered. Give it the
 * columns and query of the [DataTable], and turn off the `filterRow` of the table.
 */
@Composable
public fun <T> DataTableFilters(
    columns: List<Column<T>>,
    query: TableQuery,
    onQueryChange: (TableQuery) -> Unit,
    modifier: Modifier = Modifier,
    variant: AccordionVariant = AccordionVariant.Framed,
) {
    val filtered = columns.filter { it.field.filter != null }
    var open by remember { mutableStateOf(filtered.map { it.id }.toSet()) }
    val labels = RuiTheme.labels
    val sections =
        filtered.map { column ->
            val value = query.filters[column.id]
            AccordionSection(column.id, column.header, end = { Chosen(value) }) {
                ColumnFilterField(column, value) { onQueryChange(query.filtered(column.id, it)) }
            }
        }
    Accordion(
        sections,
        open,
        { open = it },
        modifier.widthIn(max = rem(18f)),
        multiple = true,
        variant = variant,
    ) {
        Label(
            labels.filters,
            Modifier.weight(1f).semantics { heading() },
            RuiTheme.typography.sm,
            weight = FontWeight.Bold,
        )
        if (query.filters.isNotEmpty()) {
            Button(
                labels.clearFilters,
                { onQueryChange(query.copy(filters = emptyMap(), page = 1)) },
                variant = ButtonVariant.Ghost,
                size = ControlSize.Sm,
                icon = RuiIcons.X,
            )
        }
    }
}

/** A [DataTableFilters] over a [TableState]. */
@Composable
public fun <T> DataTableFilters(
    columns: List<Column<T>>,
    state: TableState<*>,
    modifier: Modifier = Modifier,
    variant: AccordionVariant = AccordionVariant.Framed,
) {
    DataTableFilters(columns, state.query, { state.query = it }, modifier, variant)
}

@Composable
private fun Chosen(value: FilterValue?) {
    if (value == null || value.isEmpty) return
    val count = if (value is FilterValue.Choice) value.values.size else 1
    val words = "$count ${RuiTheme.labels.chosen}"
    Badge(count.toString(), Modifier.clearAndSetSemantics { contentDescription = words })
}
