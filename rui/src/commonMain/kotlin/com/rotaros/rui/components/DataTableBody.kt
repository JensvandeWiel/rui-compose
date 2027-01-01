package com.rotaros.rui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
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
import androidx.compose.ui.unit.Dp
import com.rotaros.rui.foundation.Icon
import com.rotaros.rui.table.TableData
import com.rotaros.rui.theme.ControlSize
import com.rotaros.rui.theme.Metrics
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem
import kotlinx.coroutines.delay
import androidx.compose.foundation.layout.Column as Stack

/** What each row of a table is shown with. */
internal class RowSpec<T>(
    val columns: List<Column<T>>,
    val key: (T) -> Any,
    val selection: Selection<*>?,
    val onRowClick: ((T) -> Unit)?,
    val onCellChange: ((T, String, String) -> Unit)?,
    val reorder: Reorder?,
    val tone: ((T) -> Tone?)?,
    val cards: Boolean,
    val cellAlignment: Alignment.Vertical,
)

@Composable
private fun TableNotice(content: @Composable () -> Unit) {
    Stack(
        Modifier.fillMaxWidth().heightIn(min = rem(6f)).padding(rem(0.75f)),
        verticalArrangement = Arrangement.spacedBy(rem(0.75f), Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) { content() }
}

/** What a table without rows says, unless `empty` says otherwise. */
@Composable
internal fun TableEmpty() {
    TableNotice { Text(RuiTheme.labels.noResults, variant = TextVariant.Muted) }
}

/** The rows, or what stands in their place. With a [maxHeight] only those in view are composed, and they scroll. */
@Composable
internal fun <T> TableBody(
    data: TableData<T>,
    spec: RowSpec<T>,
    label: String,
    maxHeight: Dp?,
    onRetry: (() -> Unit)?,
    empty: @Composable () -> Unit,
) {
    val labels = RuiTheme.labels
    when {
        data.error != null ->
            TableNotice {
                Message(labels.loadFailed, tone = Tone.Error)
                if (onRetry != null) Button(labels.retry, onRetry, variant = ButtonVariant.Outline)
            }
        data.rows.isEmpty() && data.loading -> Loading(Modifier.fillMaxWidth().padding(rem(1.5f)))
        data.rows.isEmpty() -> empty()
        else ->
            LoadingOver(data.loading) {
                if (maxHeight == null) {
                    Stack {
                        data.rows.forEachIndexed { position, row ->
                            // Keyed, so that what a row holds, such as focus, moves with it.
                            key(spec.key(row)) { TableRowOf(row, position, spec) }
                        }
                    }
                } else {
                    LazyRows(data.rows, spec, label, maxHeight)
                }
            }
    }
}

@Composable
private fun <T> LazyRows(
    rows: List<T>,
    spec: RowSpec<T>,
    label: String,
    maxHeight: Dp,
) {
    val state = rememberLazyListState()
    ScrollArea(state, Modifier.fillMaxWidth().heightIn(max = maxHeight), label = label) {
        LazyColumn(state = state) {
            // Android saves the keys of a lazy list, which it can only do with plain ones.
            items(rows.size, key = { saveable(spec.key(rows[it])) }) { TableRowOf(rows[it], it, spec) }
        }
    }
}

private fun saveable(key: Any): Any = if (key is String || key is Int || key is Long) key else key.toString()

@Composable
private fun <T> TableRowOf(
    row: T,
    position: Int,
    spec: RowSpec<T>,
) {
    val id = spec.key(row)
    val tone = spec.tone?.invoke(row)
    if (spec.cards) {
        CardRow(
            row,
            spec.columns,
            id,
            spec.selection,
            spec.onRowClick,
            spec.onCellChange,
            spec.reorder,
            position,
            tone,
        )
    } else {
        BodyRow(
            row,
            spec.columns,
            id,
            spec.selection,
            spec.onRowClick,
            spec.onCellChange,
            spec.reorder,
            position,
            tone,
            spec.tone != null,
            spec.cellAlignment,
        )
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

/** What the icon of a tone takes up before a value. */
@Composable
internal fun toneRoom(): Dp = Metrics.icon + rem(0.5f)

/** The icon of a row's tone, which says what its tint does, also to a screen reader. */
@Composable
internal fun Toned(
    tone: Tone?,
    modifier: Modifier = Modifier,
    reserve: Boolean = false,
    content: @Composable () -> Unit,
) {
    if (tone == null) {
        Box(modifier.padding(start = if (reserve) toneRoom() else rem(0f))) { content() }
    } else {
        val (icon, word) = toneIcon(tone)
        Row(
            modifier,
            horizontalArrangement = Arrangement.spacedBy(rem(0.5f)),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icon, label = word, tint = tone.color)
            content()
        }
    }
}
