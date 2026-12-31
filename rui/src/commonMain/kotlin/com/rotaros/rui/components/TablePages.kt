package com.rotaros.rui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.rotaros.rui.foundation.Label
import com.rotaros.rui.icons.RuiIcons
import com.rotaros.rui.table.TableData
import com.rotaros.rui.table.TableQuery
import com.rotaros.rui.theme.ControlSize
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem

/** Back to the last page when rows went away under the one that is shown. */
@Composable
internal fun ClampPage(
    data: TableData<*>,
    query: TableQuery,
    onQueryChange: (TableQuery) -> Unit,
) {
    LaunchedEffect(data, query) {
        val total = data.total ?: return@LaunchedEffect
        if (data.loading || data.error != null) return@LaunchedEffect
        val last = query.pages(total)
        if (query.page > last) onQueryChange(query.paged(last))
    }
}

@Composable
internal fun TablePages(
    data: TableData<*>,
    query: TableQuery,
    onQueryChange: (TableQuery) -> Unit,
    pageSizeOptions: List<Int>,
    modifier: Modifier,
) {
    val pageSize = query.pageSize ?: return
    val total = data.total
    if (total == null) {
        // A short page is the last one a source that cannot count will give.
        UncountedPages(query.page, data.rows.size >= pageSize, { onQueryChange(query.paged(it)) }, modifier)
    } else if (query.pages(total) > 1 || pageSizeOptions.isNotEmpty()) {
        Pagination(
            query.page.coerceAtMost(query.pages(total)),
            query.pages(total),
            { onQueryChange(query.paged(it)) },
            modifier,
            pageSize = pageSize.takeIf { pageSizeOptions.isNotEmpty() },
            onPageSizeChange = { onQueryChange(query.sized(it)) },
            pageSizeOptions = pageSizeOptions,
        )
    }
}

@Composable
private fun UncountedPages(
    page: Int,
    more: Boolean,
    onPageChange: (Int) -> Unit,
    modifier: Modifier,
) {
    val labels = RuiTheme.labels
    Row(
        modifier,
        horizontalArrangement = Arrangement.spacedBy(rem(0.25f)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Label("${labels.page} $page", style = RuiTheme.typography.sm, color = RuiTheme.colors.mutedForeground)
        IconButton(
            RuiIcons.ChevronLeft,
            labels.previous,
            { onPageChange(page - 1) },
            variant = ButtonVariant.Outline,
            size = ControlSize.Sm,
            enabled = page > 1,
        )
        IconButton(
            RuiIcons.ChevronRight,
            labels.next,
            { onPageChange(page + 1) },
            variant = ButtonVariant.Outline,
            size = ControlSize.Sm,
            enabled = more,
        )
    }
}
