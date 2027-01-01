package com.rotaros.rui.components

import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.constrainHeight
import com.rotaros.rui.foundation.Label
import com.rotaros.rui.foundation.hovered
import com.rotaros.rui.foundation.surface
import com.rotaros.rui.theme.Radius
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem
import androidx.compose.foundation.layout.Column as Stack

/** A column of a [Table]: its name and how wide it is beside the others. Numbers stand against the end. */
@Immutable
public class TableColumn(
    public val header: String,
    public val weight: Float = 1f,
    public val numeric: Boolean = false,
)

/** The rows of a [Table]; [TableRow] adds one. */
public class TableScope internal constructor(
    internal val columns: List<TableColumn>,
    internal val cellAlignment: Alignment.Vertical,
) {
    /** How many rows have a tone, so that the first column makes room for their icon in every row. */
    internal var toned by mutableIntStateOf(0)
}

/** The cells of a row, in the order of the columns. */
public class TableRowScope internal constructor() {
    internal val cells = mutableListOf<@Composable () -> Unit>()

    /** Text, or a control with a label of its own. Named as React's, though it only collects the cell. */
    @Suppress("ktlint:standard:function-naming")
    public fun TableCell(content: @Composable () -> Unit) {
        cells += content
    }
}

/**
 * Rows and columns that you fill yourself, without sorting, filters or pages; for those use [DataTable]. Add rows
 * with [TableRow]. With a [maxHeight] they scroll under the header. With [cellAlignment] `Top`, a message under one
 * field does not move the other cells of its row. On a narrow screen it scrolls sideways.
 */
@Composable
public fun Table(
    label: String,
    columns: List<TableColumn>,
    modifier: Modifier = Modifier,
    cellAlignment: Alignment.Vertical = Alignment.CenterVertically,
    maxHeight: Dp? = null,
    empty: @Composable () -> Unit = { TableEmpty() },
    rows: @Composable TableScope.() -> Unit,
) {
    val scope = remember(columns, cellAlignment) { TableScope(columns, cellAlignment) }
    val table: @Composable () -> Unit = {
        TableHeading(scope)
        RowsOrEmpty(empty) {
            val stack: @Composable () -> Unit = { Stack { scope.rows() } }
            if (maxHeight ==
                null
            ) {
                stack()
            } else {
                ScrollArea(Modifier.heightIn(max = maxHeight), label = label) { stack() }
            }
        }
    }
    Stack(
        modifier
            .fillMaxWidth()
            .semantics { contentDescription = label }
            .surface(Radius.lg, RuiTheme.colors.surfaceRaised, RuiTheme.colors.border)
            .clip(Radius.lg),
    ) {
        if (narrowWindow()) Sideways(columns.sumOf { it.weight.toDouble() }, table) else table()
    }
}

/** One row of a [Table]. [tone] marks it, with a tint and the tone's icon. */
@Composable
public fun TableScope.TableRow(
    tone: Tone? = null,
    content: TableRowScope.() -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    val hover = RuiTheme.colors.hoverTint
    val over = if (source.hovered()) hover else hover.copy(alpha = 0f)
    DisposableEffect(this, tone != null) {
        if (tone != null) toned++
        onDispose { if (tone != null) toned-- }
    }
    val cells = TableRowScope().apply(content).cells
    val paint = Modifier.surface(RectangleShape, tone?.tint ?: Color.Transparent).surface(RectangleShape, over)
    // Room around a field, inside the tint.
    RowFrame(Modifier.hoverable(source).then(paint).padding(vertical = rem(0.25f)), cellAlignment) {
        cells.forEachIndexed { index, cell ->
            val column = columns.getOrNull(index)
            val align = if (column?.numeric == true) Alignment.CenterEnd else Alignment.CenterStart
            Box(
                Modifier.weight(column?.weight ?: 1f).semantics(mergeDescendants = true) {
                    contentDescription = column?.header.orEmpty()
                },
                contentAlignment = align,
            ) {
                Toned(tone.takeIf { index == 0 }, reserve = index == 0 && toned > 0, content = cell)
            }
        }
    }
    Separator()
}

@Composable
private fun TableHeading(scope: TableScope) {
    RowFrame(Modifier) {
        scope.columns.forEachIndexed { index, column ->
            val indent = if (index == 0 && scope.toned > 0) toneRoom() else rem(0f)
            val align = if (column.numeric) Alignment.CenterEnd else Alignment.CenterStart
            Box(Modifier.weight(column.weight).padding(start = indent), contentAlignment = align) {
                val muted = RuiTheme.colors.mutedForeground
                Label(column.header, style = RuiTheme.typography.xs, color = muted, weight = FontWeight.Medium)
            }
        }
    }
    Separator()
}

/** [empty] where the rows take no room. A layout of its own, so that it never shows for a frame. */
@Composable
private fun RowsOrEmpty(
    empty: @Composable () -> Unit,
    rows: @Composable () -> Unit,
) {
    Layout(listOf(rows, { Box { empty() } })) { (body, none), constraints ->
        val loose = constraints.copy(minHeight = 0)
        var shown = body.map { it.measure(loose) }
        if (shown.sumOf { it.height } == 0) shown = none.map { it.measure(loose) }
        layout(constraints.maxWidth, constraints.constrainHeight(shown.sumOf { it.height })) {
            var y = 0
            for (placeable in shown) {
                placeable.place(0, y)
                y += placeable.height
            }
        }
    }
}
