package com.rotaros.rui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import com.rotaros.rui.table.ColumnFilter
import com.rotaros.rui.table.FilterValue
import com.rotaros.rui.table.TableQuery
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem

/** The fields under the header, over the columns that can be filtered; nothing when none can. */
@Composable
internal fun <T> FilterRow(
    columns: List<Column<T>>,
    query: TableQuery,
    onQueryChange: (TableQuery) -> Unit,
    selectable: Boolean,
    reorder: Boolean = false,
) {
    if (columns.none { it.field.filter != null }) return
    Row(
        Modifier.fillMaxWidth().padding(horizontal = rem(0.75f), vertical = rem(0.5f)),
        horizontalArrangement = Arrangement.spacedBy(rem(0.75f)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (selectable) Spacer(Modifier.width(rem(CHECKBOX)))
        for (column in columns) {
            Box(Modifier.weight(column.weight), propagateMinConstraints = true) {
                ColumnFilterField(column, query.filters[column.id]) {
                    onQueryChange(query.filtered(column.id, it))
                }
            }
        }
        if (reorder) Box(orderRoom())
    }
    Separator()
}

internal const val CHECKBOX = 1.25f

@Composable
internal fun <T> ColumnFilterField(
    column: Column<T>,
    value: FilterValue?,
    onChange: (FilterValue?) -> Unit,
) {
    when (val filter = column.field.filter) {
        null -> Unit
        is ColumnFilter.Text -> {
            val draft = rememberDraft((value as? FilterValue.Text)?.value.orEmpty()) { onChange(FilterValue.Text(it)) }
            Input(
                draft.text,
                draft.onChange,
                column.header,
                hideLabel = true,
                placeholder = column.header,
            )
        }
        is ColumnFilter.Choice ->
            MultiCombobox(
                filter.options.map { Option(it.value, it.label) },
                (value as? FilterValue.Choice)?.values.orEmpty(),
                { onChange(FilterValue.Choice(it)) },
                column.header,
                hideLabel = true,
                placeholder = column.header,
            )
        is ColumnFilter.Dates -> DatesFilter(column.header, value as? FilterValue.Dates, onChange)
        is ColumnFilter.Numbers -> NumbersFilter(column.header, value as? FilterValue.Numbers, onChange)
    }
}

@Composable
private fun DatesFilter(
    header: String,
    value: FilterValue.Dates?,
    onChange: (FilterValue?) -> Unit,
) {
    DateRangePicker(
        value?.from?.let { DateRange(it, value.to) },
        { onChange(FilterValue.Dates(it.start, it.end)) },
        header,
        hideLabel = true,
    )
}

@Composable
private fun NumbersFilter(
    header: String,
    value: FilterValue.Numbers?,
    onChange: (FilterValue?) -> Unit,
) {
    val labels = RuiTheme.labels
    val now = value ?: FilterValue.Numbers()
    Row(horizontalArrangement = Arrangement.spacedBy(rem(0.25f))) {
        NumberField(now.min, "$header, ${labels.min}", labels.min, Modifier.weight(1f)) { onChange(now.copy(min = it)) }
        NumberField(now.max, "$header, ${labels.max}", labels.max, Modifier.weight(1f)) { onChange(now.copy(max = it)) }
    }
}

// Not a NumberInput: its step buttons leave no room for the number in a column.
@Composable
private fun NumberField(
    value: Double?,
    label: String,
    placeholder: String,
    modifier: Modifier,
    onChange: (Double?) -> Unit,
) {
    val shown = value?.let { if (it % 1.0 == 0.0) it.toLong().toString() else it.toString() }.orEmpty()
    val draft = rememberDraft(shown) { onChange(it.replace(',', '.').toDoubleOrNull()) }
    Input(
        draft.text,
        draft.onChange,
        label,
        modifier,
        hideLabel = true,
        placeholder = placeholder,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
    )
}
