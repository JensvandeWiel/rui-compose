package com.rotaros.rui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import com.rotaros.rui.table.TableData
import com.rotaros.rui.table.TableLoader
import com.rotaros.rui.table.TablePage
import com.rotaros.rui.table.TableQuery
import com.rotaros.rui.table.applyTo

/** The page to show of [rows] that are all in memory. */
@Composable
public fun <T> rememberTableData(
    state: TableState<*>,
    rows: List<T>,
    columns: List<Column<T>>,
): TableData<T> {
    val query = state.query
    return remember(rows, columns, query) {
        val page = query.applyTo(rows, columns.map { it.field })
        TableData(page.rows, page.total)
    }
}

/** A [TableLoader] that follows [state], for when its `reload` is needed. */
@Composable
public fun <T> rememberTableLoader(
    state: TableState<*>,
    load: suspend (TableQuery) -> TablePage<T>,
): TableLoader<T> {
    val scope = rememberCoroutineScope()
    val latest by rememberUpdatedState(load)
    return remember(state) { TableLoader(scope, snapshotFlow { state.query }) { latest(it) } }
}

/** The page to show, loaded by [load] for every new query of [state]. */
@Composable
public fun <T> rememberTableData(
    state: TableState<*>,
    load: suspend (TableQuery) -> TablePage<T>,
): TableData<T> = rememberTableLoader(state, load).data.collectAsState().value
