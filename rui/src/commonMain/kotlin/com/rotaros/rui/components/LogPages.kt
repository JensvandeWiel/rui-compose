package com.rotaros.rui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.rotaros.rui.foundation.Label
import com.rotaros.rui.terminal.BufferedLine
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem
import com.rotaros.rui.theme.withNumber

private val PAGE_SIZES = listOf(50, 100, 500, 1000)

/** The page of a paginated log. */
@Stable
internal class LogPages(
    size: Int,
) {
    var size by mutableStateOf(size)
    var page by mutableStateOf(1)

    fun count(lines: Int): Int = ((lines + size - 1) / size).coerceAtLeast(1)

    /** Counted from the newest line, so the last page is full and the first holds what is left. */
    fun of(
        lines: List<BufferedLine>,
        shown: Int,
    ): List<BufferedLine> {
        val end = lines.size - (count(lines.size) - shown) * size
        return lines.subList((end - size).coerceAtLeast(0), end.coerceIn(0, lines.size))
    }
}

/** How many lines there are, and the pages. */
@Composable
internal fun LogFooter(
    total: Int,
    shown: Int,
    pages: LogPages?,
    page: Int,
    onPageChange: (Int) -> Unit,
    onPageSizeChange: (Int) -> Unit,
) {
    val log = RuiTheme.labels.log
    val all = log.lines.withNumber(total)
    val count = if (shown == total) all else "$shown ${RuiTheme.labels.of} $all"
    Row(
        Modifier.fillMaxWidth().padding(horizontal = rem(0.75f), vertical = rem(0.25f)),
        horizontalArrangement = Arrangement.spacedBy(rem(0.75f)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Label(count, style = RuiTheme.typography.sm, color = RuiTheme.colors.mutedForeground)
        if (pages != null) {
            PageBar(
                page,
                pages.count(shown),
                onPageChange,
                Modifier.weight(1f),
                pageSize = pages.size,
                onPageSizeChange = onPageSizeChange,
                pageSizeOptions = PAGE_SIZES,
                pageSizeLabel = log.pageSize,
            )
        }
    }
}
