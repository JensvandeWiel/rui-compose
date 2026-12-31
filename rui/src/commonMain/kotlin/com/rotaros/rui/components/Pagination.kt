package com.rotaros.rui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.rotaros.rui.foundation.Label
import com.rotaros.rui.icons.RuiIcons
import com.rotaros.rui.theme.ControlSize
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem

private val pageSizes = listOf(5, 10, 25, 50, 100)

/**
 * Moves through pages, counted from 1. With [pageSize] and [onPageSizeChange] it also sets how many rows a page
 * has.
 */
@Composable
public fun Pagination(
    page: Int,
    pageCount: Int,
    onPageChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    pageSize: Int? = null,
    onPageSizeChange: ((Int) -> Unit)? = null,
    pageSizeOptions: List<Int> = pageSizes,
    enabled: Boolean = true,
) {
    PageBar(page, pageCount, onPageChange, modifier, pageSize, onPageSizeChange, pageSizeOptions, enabled)
}

/** `Pagination` with its own word for the page size, for what does not count in rows. */
@Composable
internal fun PageBar(
    page: Int,
    pageCount: Int,
    onPageChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    pageSize: Int? = null,
    onPageSizeChange: ((Int) -> Unit)? = null,
    pageSizeOptions: List<Int> = pageSizes,
    enabled: Boolean = true,
    pageSizeLabel: String = RuiTheme.labels.pageSize,
) {
    val labels = RuiTheme.labels
    val count = pageCount.coerceAtLeast(1)
    val muted = RuiTheme.colors.mutedForeground
    FlowRow(
        modifier.fillMaxWidth().semantics { contentDescription = labels.page },
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalArrangement = Arrangement.spacedBy(rem(0.75f)),
    ) {
        if (pageSize != null && onPageSizeChange != null) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(rem(0.5f)),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Label(pageSizeLabel, style = RuiTheme.typography.sm, color = muted)
                Select(
                    pageSizeOptions.map { Option(it, it.toString()) },
                    pageSize,
                    onPageSizeChange,
                    pageSizeLabel,
                    Modifier.width(rem(5.5f)),
                    size = ControlSize.Sm,
                    hideLabel = true,
                    enabled = enabled,
                )
            }
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(rem(0.25f)),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Label(
                "${labels.page} $page ${labels.of} $count",
                Modifier.padding(end = rem(0.5f)).semantics { liveRegion = LiveRegionMode.Polite },
                RuiTheme.typography.sm,
                muted,
            )
            val back = enabled && page > 1
            val on = enabled && page < count
            PageButton(RuiIcons.ChevronsLeft, labels.firstPage, back) { onPageChange(1) }
            PageButton(RuiIcons.ChevronLeft, labels.previous, back) { onPageChange(page - 1) }
            PageButton(RuiIcons.ChevronRight, labels.next, on) { onPageChange(page + 1) }
            PageButton(RuiIcons.ChevronsRight, labels.lastPage, on) { onPageChange(count) }
        }
    }
}

@Composable
private fun PageButton(
    icon: ImageVector,
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    IconButton(icon, label, onClick, variant = ButtonVariant.Outline, size = ControlSize.Sm, enabled = enabled)
}
