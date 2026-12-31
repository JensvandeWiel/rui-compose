package com.rotaros.rui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import com.rotaros.rui.foundation.surface
import com.rotaros.rui.icons.RuiIcons
import com.rotaros.rui.terminal.LogBuffer
import com.rotaros.rui.terminal.LogQuery
import com.rotaros.rui.terminal.filter
import com.rotaros.rui.terminal.matcher
import com.rotaros.rui.theme.ControlSize
import com.rotaros.rui.theme.Radius
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem
import com.rotaros.rui.theme.withNumber
import androidx.compose.foundation.layout.Column as Stack

private const val HEIGHT = 20f
private const val PAGE_SIZE = 100

/**
 * The lines of a [buffer] as they come in, with search, a filter on level and copy. It follows the end until
 * scrolled up. The arrow keys choose lines and Ctrl+C copies them. It is 20rem high unless [modifier] says otherwise.
 */
@Composable
public fun LogView(
    buffer: LogBuffer,
    label: String,
    query: LogQuery,
    onQueryChange: (LogQuery) -> Unit,
    follow: Boolean,
    onFollowChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    wrap: Boolean = false,
    lineNumbers: Boolean = false,
    timestamps: Boolean = false,
    toolbar: Boolean = true,
    loading: Boolean = false,
    empty: String = RuiTheme.labels.log.empty,
    lineCount: Boolean = true,
    pagination: Boolean = false,
    pageSize: Int = PAGE_SIZE,
) {
    LogFrame(
        buffer,
        label,
        query,
        onQueryChange,
        follow,
        onFollowChange,
        modifier.height(rem(HEIGHT)),
        wrap,
        lineNumbers,
        timestamps,
        toolbar,
        loading,
        empty,
        lineCount,
        pagination,
        pageSize,
    )
}

/** A [LogView] that keeps its search and following in [state]. */
@Composable
public fun LogView(
    buffer: LogBuffer,
    label: String,
    modifier: Modifier = Modifier,
    state: LogViewState = rememberLogViewState(),
    wrap: Boolean = false,
    lineNumbers: Boolean = false,
    timestamps: Boolean = false,
    toolbar: Boolean = true,
    loading: Boolean = false,
    lineCount: Boolean = true,
    pagination: Boolean = false,
    pageSize: Int = PAGE_SIZE,
) {
    LogView(
        buffer,
        label,
        state.query,
        { state.query = it },
        state.follow,
        { state.follow = it },
        modifier,
        wrap,
        lineNumbers,
        timestamps,
        toolbar,
        loading,
        lineCount = lineCount,
        pagination = pagination,
        pageSize = pageSize,
    )
}

/** The box of a `LogView` or `Terminal`, with what a terminal adds under the lines. */
@Composable
internal fun LogFrame(
    buffer: LogBuffer,
    label: String,
    query: LogQuery,
    onQueryChange: (LogQuery) -> Unit,
    follow: Boolean,
    onFollowChange: (Boolean) -> Unit,
    modifier: Modifier,
    wrap: Boolean,
    lineNumbers: Boolean,
    timestamps: Boolean,
    toolbar: Boolean,
    loading: Boolean,
    empty: String,
    lineCount: Boolean = false,
    pagination: Boolean = false,
    pageSize: Int = PAGE_SIZE,
    extra: @Composable RowScope.() -> Unit = {},
    footer: @Composable ColumnScope.() -> Unit = {},
    tail: (@Composable () -> Unit)? = null,
    times: Times? = null,
) {
    val all by buffer.lines.collectAsState()
    val filtered = remember(all, query) { query.filter(all) }
    val pages = if (pagination) remember(pageSize) { LogPages(pageSize) } else null
    // Following is being on the last page, which moves on as lines come.
    val pageCount = pages?.count(filtered.size) ?: 1
    val page = if (follow) pageCount else (pages?.page ?: 1).coerceAtMost(pageCount)
    SideEffect { if (follow) pages?.page = pageCount }
    val lines = remember(filtered, page, pages?.size) { pages?.of(filtered, page) ?: filtered }
    val list = rememberLazyListState()
    // Another page starts at its first line.
    LaunchedEffect(page) { if (!follow) list.scrollToItem(0) }
    var stamped by remember(timestamps) { mutableStateOf(timestamps) }
    val time = times ?: Times.all(stamped, RuiTheme.labels.log.timestamps) { stamped = it }
    val find = remember(query.search, query.regex, query.matchCase) { query.matcher() }
    val cursor = remember { LineCursor() }
    cursor.lines = lines
    var announce by remember { mutableStateOf(false) }
    val unseen = rememberUnseen(list, lines, follow, onFollowChange, page == pageCount, tail != null)
    val colors = RuiTheme.colors
    val typography = RuiTheme.typography
    val style = typography.sm.copy(fontFamily = typography.mono)

    Stack(modifier.surface(Radius.lg, colors.surfaceRaised, colors.border).clip(Radius.lg)) {
        if (toolbar) {
            val shown = {
                filtered.joinToString("\n") {
                    val at = it.line.time.takeIf { _ -> time.includes(it) }
                    if (at == null) it.plain else "$at ${it.plain}"
                }
            }
            LogToolbar(query, onQueryChange, shown, announce, { announce = it }, time.menu, extra)
            Separator()
        }
        Box(Modifier.weight(1f).fillMaxWidth()) {
            if (loading) {
                Loading(Modifier.align(Alignment.Center))
            } else {
                LogLines(
                    lines,
                    label,
                    find,
                    list,
                    cursor,
                    RowLook(
                        style,
                        wrap,
                        lineNumbers,
                        time.shown && lines.any { it.line.time != null },
                        characterWidth(style),
                        time.includes,
                    ),
                    empty,
                    Modifier.fillMaxSize(),
                    tail,
                )
            }
            if (unseen > 0) {
                Button(
                    RuiTheme.labels.log.newLines
                        .withNumber(unseen),
                    { onFollowChange(true) },
                    Modifier.align(Alignment.BottomCenter).padding(rem(0.5f)),
                    icon = RuiIcons.ArrowDown,
                    variant = ButtonVariant.Accent,
                    size = ControlSize.Sm,
                )
            }
            if (announce) AnnounceNew(buffer)
        }
        if (lineCount || pages != null) {
            Separator()
            val goTo = { next: Int ->
                pages?.page = next
                onFollowChange(next == pageCount)
            }
            LogFooter(all.size, filtered.size, pages, page, goTo) { pages?.size = it }
        }
        footer()
    }
}
