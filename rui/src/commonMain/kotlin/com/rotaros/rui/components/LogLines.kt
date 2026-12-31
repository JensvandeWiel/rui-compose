package com.rotaros.rui.components

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.DisableSelection
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.max
import com.rotaros.rui.foundation.Label
import com.rotaros.rui.terminal.BufferedLine
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem

private const val MEASURED = "0000000000"

/** The scrolling lines of a `LogView` or `Terminal`. */
@Composable
internal fun LogLines(
    lines: List<BufferedLine>,
    label: String,
    find: ((String) -> List<IntRange>)?,
    list: LazyListState,
    cursor: LineCursor,
    look: RowLook,
    empty: String,
    modifier: Modifier = Modifier,
    /** Under the last line and scrolling with the lines: the prompt of a terminal. */
    tail: (@Composable () -> Unit)? = null,
) {
    // Code reads left to right in every language.
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        val source = remember { MutableInteractionSource() }
        val sideways = rememberScrollState()
        val position = remember(list) { list.position() }
        Box(modifier.lineKeys(cursor, list, source)) {
            BoxWithConstraints(Modifier.fillMaxSize()) {
                val width = if (look.wrap) maxWidth else max(maxWidth, widthOf(lines, look.style, look))
                Box(if (look.wrap) Modifier else Modifier.horizontalScroll(sideways)) {
                    SelectionContainer {
                        LazyColumn(
                            Modifier.width(width).fillMaxHeight().semantics { contentDescription = label },
                            state = list,
                            contentPadding = PaddingValues(vertical = rem(0.5f)),
                        ) {
                            items(lines, key = { it.id }) { LogRow(it, find, it.id in cursor.chosen, look) }
                            if (tail != null) item(key = "tail") { DisableSelection { tail() } }
                        }
                    }
                }
            }
            if (lines.isEmpty() && tail == null) {
                Label(empty, Modifier.padding(rem(0.75f)), look.style, RuiTheme.colors.mutedForeground)
            }
            Scrollbar(position, Orientation.Vertical, true, Modifier.matchParentSize())
            Sideways(sideways, Modifier.matchParentSize().align(Alignment.BottomCenter))
        }
    }
}

@Composable
private fun Sideways(
    state: ScrollState,
    modifier: Modifier,
) {
    Scrollbar(state, Orientation.Horizontal, false, modifier)
}

// The font has one width, so the longest line can be told without measuring every one.
@Composable
private fun widthOf(
    lines: List<BufferedLine>,
    style: TextStyle,
    look: RowLook,
) = with(LocalDensity.current) {
    val measurer = rememberTextMeasurer()
    val character = remember(style, density, fontScale) { measurer.measure(MEASURED, style).size.width }
    val longest = remember(lines) { lines.maxOfOrNull { it.plain.length } ?: 0 }
    val before = if (look.lineNumbers || look.timestamps) GUTTER else 0
    (character / MEASURED.length.toFloat() * (longest + before)).toDp() + rem(1.5f)
}

private const val GUTTER = 18

/** The width of a character of the monospace [style]. */
@Composable
internal fun characterWidth(style: TextStyle): TextUnit {
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    return remember(style, density) {
        with(density) { (measurer.measure(MEASURED, style).size.width / MEASURED.length.toFloat()).toSp() }
    }
}
