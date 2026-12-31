package com.rotaros.rui.table

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

/**
 * Loads a page for every new query of [query], for as long as [scope] lives. It waits for typing to stop,
 * cancels the request that a newer query replaces, and keeps the old rows while loading.
 */
public class TableLoader<T>(
    scope: CoroutineScope,
    query: Flow<TableQuery>,
    debounce: Duration = 300.milliseconds,
    load: suspend (TableQuery) -> TablePage<T>,
) {
    private val state = MutableStateFlow(TableData<T>(emptyList(), loading = true))
    private val reloads = MutableStateFlow(0)

    public val data: StateFlow<TableData<T>> = state.asStateFlow()

    init {
        scope.launch {
            var last: TableQuery? = null
            query.combine(reloads) { asked, turn -> asked to turn }.collectLatest { (asked, _) ->
                val typing = last?.let { asked.typedSince(it) } == true
                last = asked
                state.update { it.copy(loading = true, error = null) }
                if (typing) delay(debounce)
                try {
                    val page = load(asked)
                    state.value = TableData(page.rows, page.total)
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (failed: Exception) {
                    state.value = TableData(emptyList(), error = failed)
                }
            }
        }
    }

    /** Loads the current query again, such as after a failure. */
    public fun reload() {
        reloads.update { it + 1 }
    }
}

// Search, text and numbers arrive a key at a time; the rest is one deliberate choice.
private fun TableQuery.typedSince(before: TableQuery): Boolean = search != before.search || typed() != before.typed()

private fun TableQuery.typed() = filters.filterValues { it is FilterValue.Text || it is FilterValue.Numbers }
