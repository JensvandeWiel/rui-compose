package com.rotaros.rui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import com.rotaros.rui.table.TableData
import com.rotaros.rui.table.TableQuery

/** A [DataTable] whose query and selection are in a [TableState]. */
@Composable
public fun <T, K : Any> DataTable(
    data: TableData<T>,
    columns: List<Column<T>>,
    key: (T) -> K,
    label: String,
    state: TableState<K>,
    modifier: Modifier = Modifier,
    searchable: Boolean = false,
    filterRow: Boolean = true,
    selectable: Boolean = false,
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
    val onSelectedChange: ((Set<K>) -> Unit)? = if (selectable) ({ state.selected = it }) else null
    DataTable(
        data = data,
        columns = columns,
        key = key,
        label = label,
        query = state.query,
        onQueryChange = { state.query = it },
        modifier = modifier,
        selected = state.selected,
        onSelectedChange = onSelectedChange,
        searchable = searchable,
        filterRow = filterRow,
        pageSizeOptions = pageSizeOptions,
        onRetry = onRetry,
        onRowClick = onRowClick,
        onCellChange = onCellChange,
        onReorder = onReorder,
        actions = actions,
        empty = empty,
        mobile = mobile,
        rowTone = rowTone,
        maxHeight = maxHeight,
        cellAlignment = cellAlignment,
    )
}

/** A [DataTable] of rows that are all in memory: it searches, sorts, filters and pages them itself. */
@Composable
public fun <T, K : Any> DataTable(
    rows: List<T>,
    columns: List<Column<T>>,
    key: (T) -> K,
    label: String,
    modifier: Modifier = Modifier,
    pageSize: Int? = null,
    state: TableState<K> = rememberTableState(TableQuery(pageSize = pageSize)),
    searchable: Boolean = false,
    filterRow: Boolean = true,
    selectable: Boolean = false,
    pageSizeOptions: List<Int> = emptyList(),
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
    DataTable(
        data = rememberTableData(state, rows, columns),
        columns = columns,
        key = key,
        label = label,
        state = state,
        modifier = modifier,
        searchable = searchable,
        filterRow = filterRow,
        selectable = selectable,
        pageSizeOptions = pageSizeOptions,
        onRowClick = onRowClick,
        onCellChange = onCellChange,
        onReorder = onReorder,
        actions = actions,
        empty = empty,
        mobile = mobile,
        rowTone = rowTone,
        maxHeight = maxHeight,
        cellAlignment = cellAlignment,
    )
}
