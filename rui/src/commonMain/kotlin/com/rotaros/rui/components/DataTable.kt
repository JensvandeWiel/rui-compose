package com.rotaros.rui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.CollectionInfo
import androidx.compose.ui.semantics.collectionInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import com.rotaros.rui.foundation.Icon
import com.rotaros.rui.foundation.surface
import com.rotaros.rui.icons.RuiIcons
import com.rotaros.rui.table.TableData
import com.rotaros.rui.table.TableQuery
import com.rotaros.rui.theme.ControlSize
import com.rotaros.rui.theme.Radius
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem
import kotlinx.coroutines.delay
import androidx.compose.foundation.layout.Column as Stack

/**
 * One page of rows, with sorting, filters, paging and selection. It keeps none of that itself: it shows [data],
 * and reports what the user asks for as a new [query].
 *
 * [key] names a row. Rows can be ticked when [onSelectedChange] is given, and [actions] says what to do with the
 * ticked ones. [onRetry] adds a button to a failed load. [filterRow] can be turned off, for a table with
 * [DataTableFilters] beside it. On a narrow screen each row is a card, with sorting and filters above; [mobile]
 * can keep the table and scroll it sideways.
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
    empty: @Composable () -> Unit = { EmptyState(RuiTheme.labels.noResults) },
    mobile: TableMobile = TableMobile.Cards,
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
                    HeaderRow(columns, query, onQueryChange, selection, reorder != null)
                    if (filterRow) FilterRow(columns, query, onQueryChange, selection != null, reorder != null)
                }
                TableBody(data, columns, key, selection, onRetry, onRowClick, onCellChange, reorder, empty, cards)
            }
            if (narrow && !cards) Sideways(columns, table) else table()
        }
        TablePages(data, query, onQueryChange, pageSizeOptions, Modifier.align(Alignment.End))
    }
}

@Composable
private fun <T> TableBody(
    data: TableData<T>,
    columns: List<Column<T>>,
    key: (T) -> Any,
    selection: Selection<*>?,
    onRetry: (() -> Unit)?,
    onRowClick: ((T) -> Unit)?,
    onCellChange: ((T, String, String) -> Unit)?,
    reorder: Reorder?,
    empty: @Composable () -> Unit,
    cards: Boolean,
) {
    val labels = RuiTheme.labels
    when {
        data.error != null ->
            EmptyState(
                labels.loadFailed,
                Modifier.padding(rem(0.75f)),
                actions = onRetry?.let { retry -> { Button(labels.retry, retry, variant = ButtonVariant.Outline) } },
            )
        data.rows.isEmpty() && data.loading -> Loading(Modifier.fillMaxWidth().padding(rem(1.5f)))
        data.rows.isEmpty() -> empty()
        else ->
            LoadingOver(data.loading) {
                Stack {
                    data.rows.forEachIndexed { position, row ->
                        // Keyed, so that what a row holds, such as focus, moves with it.
                        key(key(row)) {
                            val id = key(row)
                            if (cards) {
                                CardRow(row, columns, id, selection, onRowClick, onCellChange, reorder, position)
                            } else {
                                BodyRow(row, columns, id, selection, onRowClick, onCellChange, reorder, position)
                            }
                        }
                    }
                }
            }
    }
}

private const val LOADING_DELAY = 1000L
private const val LOADING_ROWS = 0.15f

/**
 * The old rows stay while the next page comes, so the table does not jump. When that takes long they are nearly
 * gone, so the loader can be read.
 */
@Composable
private fun LoadingOver(
    loading: Boolean,
    rows: @Composable () -> Unit,
) {
    var slow by remember { mutableStateOf(false) }
    LaunchedEffect(loading) {
        slow = false
        if (loading) {
            delay(LOADING_DELAY)
            slow = true
        }
    }
    val alpha by animateFloatAsState(if (slow) LOADING_ROWS else 1f, RuiTheme.motion.spec(), label = "rows")
    Box(contentAlignment = Alignment.Center) {
        Box(Modifier.alpha(alpha)) { rows() }
        if (slow) Loading(size = ControlSize.Sm, showLabel = true)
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
