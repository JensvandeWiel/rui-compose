package com.rotaros.rui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.max
import com.rotaros.rui.theme.rem
import androidx.compose.foundation.layout.Column as Stack

/** What a [DataTable] does on a narrow screen: a card for each row, or the table, scrolling sideways. */
public enum class TableMobile { Cards, Scroll }

private const val NARROW = 48f
private const val COLUMN_WIDTH = 8f

/** Whether the window is narrow, as a phone is. The window counts, not the room the table is given. */
@Composable
internal fun narrowWindow(): Boolean {
    val pixels = LocalWindowInfo.current.containerSize.width
    return pixels > 0 && with(LocalDensity.current) { pixels.toDp() } < rem(NARROW)
}

/** Gives every column room, and lets the table be wider than where it stands. */
@Composable
internal fun <T> Sideways(
    columns: List<Column<T>>,
    table: @Composable () -> Unit,
) {
    BoxWithConstraints {
        val width = max(maxWidth, rem(COLUMN_WIDTH * columns.sumOf { it.weight.toDouble() }.toFloat()))
        Stack(Modifier.horizontalScroll(rememberScrollState())) {
            Stack(Modifier.width(width)) { table() }
        }
    }
}
