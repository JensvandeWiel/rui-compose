package com.rotaros.rui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.CollectionInfo
import androidx.compose.ui.semantics.collectionInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Dp
import com.rotaros.rui.foundation.Icon
import com.rotaros.rui.foundation.surface
import com.rotaros.rui.icons.RuiIcons
import com.rotaros.rui.table.TableData
import com.rotaros.rui.table.TableQuery
import com.rotaros.rui.theme.ControlSize
import com.rotaros.rui.theme.Radius
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem
import androidx.compose.foundation.layout.Column as Stack

/**
 * One page of rows, with sorting, filters, paging and selection. It keeps none of that itself: it shows [data],
 * and reports what the user asks for as a new [query].
 *
 * [key] names a row. Rows can be ticked when [onSelectedChange] is given, and [actions] says what to do with the
 * ticked ones. [onRetry] adds a button to a failed load. [filterRow] can be turned off, for a table with
 * [DataTableFilters] beside it. On a narrow screen each row is a card, with sorting and filters above; [mobile]
 * can keep the table and scroll it sideways. [rowTone] marks rows, with a tint and the tone's icon. With a
 * [maxHeight] the rows scroll under the header and only those in view are composed.
 * With [cellAlignment] `Top`, a message under one field does not move the other cells.
 */
@Composable
public fun <T, K : Any> DataTable(
    data: TableData<T>,
    columns: List<Column<T>>,
    key: (T) -> K,
    label: String,
    query: TableQuery,
    onQueryChange: (TableQuery) -> Unit,
    modifier: Modifier = Modifier,
    selected: Set<K> = emptySet(),
    onSelectedChange: ((Set<K>) -> Unit)? = null,
    searchable: Boolean = false,
    filterRow: Boolean = true,
    pageSizeOptions: List<Int> = emptyList(),
    onRetry: (() -> Unit)? = null,
    onRowClick: ((T) -> Unit)? = null,
    onCellChange: ((row: T, column: String, value: String) -> Unit)? = null,
    onReorder: ((from: Int, to: Int) -> Unit)? = null,
    actions: (@Composable (Set<K>) -> Unit)? = null,
    empty: @Composable () -> Unit = { TableEmpty() },
    mobile: TableMobile = TableMobile.Cards,
    rowTone: ((T) -> Tone?)? = null,
    maxHeight: Dp? = null,
    cellAlignment: Alignment.Vertical = Alignment.CenterVertically,
) {
    ClampPage(data, query, onQueryChange)
    val selection = onSelectedChange?.let { Selection(data.rows.map(key), selected, it) }
    val narrow = narrowWindow()
    val cards = narrow && mobile == TableMobile.Cards

    Stack(modifier, verticalArrangement = Arrangement.spacedBy(rem(0.75f))) {
        TableToolbar(columns, query, onQueryChange, searchable)
        if (cards) CardControls(columns, query, onQueryChange)
        if (actions != null && onSelectedChange != null) {
            BulkActionBar(selected.size, { onSelectedChange(emptySet()) }) { actions(selected) }
        }
        val busy = if (data.loading) RuiTheme.labels.loading else ""
        Stack(
            Modifier
                .fillMaxWidth()
                .semantics {
                    contentDescription = label
                    stateDescription = busy
                    collectionInfo = CollectionInfo(data.total ?: data.rows.size, columns.size)
                }.surface(Radius.lg, RuiTheme.colors.surfaceRaised, RuiTheme.colors.border)
                .clip(Radius.lg),
        ) {
            val reorder = onReorder?.let { Reorder(it, query, data.rows.size, data.total) }
            val table: @Composable () -> Unit = {
                if (cards) {
                    selection?.let { CardsHeader(it) }
                } else {
                    HeaderRow(columns, query, onQueryChange, selection, reorder != null, rowTone != null)
                    if (filterRow) FilterRow(columns, query, onQueryChange, selection != null, reorder != null)
                }
                val spec =
                    RowSpec(columns, key, selection, onRowClick, onCellChange, reorder, rowTone, cards, cellAlignment)
                TableBody(data, spec, label, maxHeight, onRetry, empty)
            }
            if (narrow && !cards) Sideways(columns.sumOf { it.weight.toDouble() }, table) else table()
        }
        TablePages(data, query, onQueryChange, pageSizeOptions, Modifier.align(Alignment.End))
    }
}

@Composable
private fun <T> TableToolbar(
    columns: List<Column<T>>,
    query: TableQuery,
    onQueryChange: (TableQuery) -> Unit,
    searchable: Boolean,
) {
    if (searchable) {
        val draft = rememberDraft(query.search) { onQueryChange(query.searched(it)) }
        Input(
            draft.text,
            draft.onChange,
            RuiTheme.labels.search,
            Modifier.widthIn(max = rem(20f)),
            hideLabel = true,
            placeholder = RuiTheme.labels.search,
            start = { Icon(RuiIcons.Search) },
        )
    }
    if (query.filters.isNotEmpty() && columns.any { it.field.filter != null }) {
        Button(
            RuiTheme.labels.clearFilters,
            { onQueryChange(query.cleared()) },
            variant = ButtonVariant.Ghost,
            size = ControlSize.Sm,
        )
    }
}
