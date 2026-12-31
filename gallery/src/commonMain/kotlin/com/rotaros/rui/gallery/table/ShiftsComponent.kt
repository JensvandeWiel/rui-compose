package com.rotaros.rui.gallery.table

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.essenty.lifecycle.coroutines.coroutineScope
import com.rotaros.rui.table.TableData
import com.rotaros.rui.table.TableLoader
import com.rotaros.rui.table.TablePage
import com.rotaros.rui.table.TableQuery
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.builtins.SetSerializer
import kotlinx.serialization.builtins.serializer

private const val QUERY = "query"
private const val SELECTED = "selected"

/** A table's state in a Decompose component: no Compose here, and it survives a recreated process. */
internal class ShiftsComponent(
    context: ComponentContext,
    load: suspend (TableQuery) -> TablePage<Shift>,
) : ComponentContext by context {
    private val queries =
        MutableStateFlow(stateKeeper.consume(QUERY, TableQuery.serializer()) ?: TableQuery(pageSize = 5))
    private val ticked =
        MutableStateFlow(stateKeeper.consume(SELECTED, SetSerializer(String.serializer())).orEmpty())
    private val loader = TableLoader(coroutineScope(), queries, load = load)

    val query: StateFlow<TableQuery> = queries.asStateFlow()
    val selected: StateFlow<Set<String>> = ticked.asStateFlow()
    val data: StateFlow<TableData<Shift>> = loader.data

    init {
        stateKeeper.register(QUERY, TableQuery.serializer()) { queries.value }
        stateKeeper.register(SELECTED, SetSerializer(String.serializer())) { ticked.value }
    }

    fun onQuery(next: TableQuery) {
        queries.value = next
    }

    fun onSelected(next: Set<String>) {
        ticked.value = next
    }

    fun onRetry() {
        loader.reload()
    }

    fun onRemove() {
        // A real app would tell the server here.
        ticked.value = emptySet()
    }
}
