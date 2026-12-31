package com.rotaros.rui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.rotaros.rui.table.FilterValue
import com.rotaros.rui.table.TableQuery
import kotlinx.serialization.json.Json

/**
 * The query and selection of a table, for a screen that keeps them in Compose. With Decompose, a ViewModel or a
 * store, keep a [TableQuery] there instead and give it to the table.
 */
public class TableState<K : Any>(
    query: TableQuery = TableQuery(),
    selected: Set<K> = emptySet(),
) {
    public var query: TableQuery by mutableStateOf(query)

    /** The keys of the chosen rows, also of pages that are not shown. */
    public var selected: Set<K> by mutableStateOf(selected)

    public fun search(text: String) {
        query = query.searched(text)
    }

    public fun filter(
        column: String,
        value: FilterValue?,
    ) {
        query = query.filtered(column, value)
    }

    public fun sortBy(column: String) {
        query = query.sortedBy(column)
    }

    public fun clearFilters() {
        query = query.cleared()
    }
}

/** Survives a recreated screen. Keys other than text and whole numbers cannot be saved, so those are dropped. */
@Composable
public fun <K : Any> rememberTableState(initial: TableQuery = TableQuery()): TableState<K> =
    rememberSaveable(saver = tableStateSaver()) { TableState(initial) }

private fun <K : Any> tableStateSaver(): Saver<TableState<K>, Any> =
    listSaver(
        save = { state ->
            val savable = state.selected.all { it is String || it is Int || it is Long }
            listOf(
                Json.encodeToString(TableQuery.serializer(), state.query),
                ArrayList<Any>(if (savable) state.selected else emptySet()),
            )
        },
        restore = { saved ->
            @Suppress("UNCHECKED_CAST")
            TableState(
                Json.decodeFromString(TableQuery.serializer(), saved[0] as String),
                (saved[1] as List<K>).toSet(),
            )
        },
    )
