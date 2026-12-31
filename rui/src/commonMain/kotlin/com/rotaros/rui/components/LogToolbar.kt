package com.rotaros.rui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.rotaros.rui.foundation.Icon
import com.rotaros.rui.foundation.setText
import com.rotaros.rui.icons.RuiIcons
import com.rotaros.rui.terminal.LogBuffer
import com.rotaros.rui.terminal.LogLevel
import com.rotaros.rui.terminal.LogQuery
import com.rotaros.rui.theme.ControlSize
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem
import com.rotaros.rui.theme.withNumber
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val COPIED_FOR = 2000L
private const val ANNOUNCE_EVERY = 3000L

/** Says to a screen reader how many lines came, now and then rather than for each. */
@Composable
internal fun AnnounceNew(buffer: LogBuffer) {
    var news by remember { mutableStateOf("") }
    val words = RuiTheme.labels.log.newLines
    LaunchedEffect(buffer, words) {
        var last =
            buffer.lines.value
                .lastOrNull()
                ?.id ?: -1
        while (true) {
            delay(ANNOUNCE_EVERY)
            val lines = buffer.lines.value
            val count = lines.count { it.id > last }
            if (count > 0) news = words.withNumber(count)
            last = lines.lastOrNull()?.id ?: last
        }
    }
    Box(
        Modifier.semantics {
            liveRegion = LiveRegionMode.Polite
            contentDescription = news
        },
    )
}

/** Search, the levels to show, and copy. [extra] goes after them. */
@Composable
internal fun LogToolbar(
    query: LogQuery,
    onQueryChange: (LogQuery) -> Unit,
    text: () -> String,
    announce: Boolean,
    onAnnounceChange: (Boolean) -> Unit,
    times: @Composable MenuScope.() -> Unit,
    extra: @Composable RowScope.() -> Unit = {},
) {
    val labels = RuiTheme.labels
    val log = labels.log
    Row(
        Modifier.fillMaxWidth().padding(rem(0.5f)),
        horizontalArrangement = Arrangement.spacedBy(rem(0.5f)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Input(
            query.search,
            { onQueryChange(query.copy(search = it)) },
            labels.search,
            Modifier.weight(1f),
            size = ControlSize.Sm,
            hideLabel = true,
            placeholder = labels.search,
            start = { Icon(RuiIcons.Search) },
            end =
                if (query.search.isEmpty()) {
                    null
                } else {
                    {
                        val clear = { onQueryChange(query.copy(search = "")) }
                        IconButton(RuiIcons.X, labels.clear, clear, size = ControlSize.Xs)
                    }
                },
        )
        Menu(
            { state -> IconButton(RuiIcons.ListFilter, log.filter, state::open, size = ControlSize.Sm) },
        ) {
            for (level in LogLevel.entries) {
                MenuCheckboxItem(level.named(log), level in query.levels, { on ->
                    onQueryChange(query.copy(levels = if (on) query.levels + level else query.levels - level))
                })
            }
            MenuSeparator()
            MenuCheckboxItem(log.onlyMatches, query.onlyMatches, { onQueryChange(query.copy(onlyMatches = it)) })
            times()
            MenuCheckboxItem(log.announce, announce, onAnnounceChange)
        }
        CopyAll(text)
        extra()
    }
}

@Composable
private fun CopyAll(text: () -> String) {
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()
    var copies by remember { mutableStateOf(0) }
    var copied by remember { mutableStateOf(false) }
    LaunchedEffect(copies) {
        if (copies == 0) return@LaunchedEffect
        copied = true
        delay(COPIED_FOR)
        copied = false
    }
    IconButton(
        if (copied) RuiIcons.Check else RuiIcons.Copy,
        if (copied) RuiTheme.labels.copied else RuiTheme.labels.copy,
        {
            scope.launch {
                clipboard.setText(text())
                copies++
            }
        },
        size = ControlSize.Sm,
    )
}
