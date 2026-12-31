package com.rotaros.rui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.rotaros.rui.icons.RuiIcons
import com.rotaros.rui.table.TableQuery
import com.rotaros.rui.theme.ControlSize
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem

/** The field a column of a [DataTable] is edited with. A switch reads and gives `true` or `false`. */
public enum class ColumnEditor { Text, Number, Switch }

private const val ORDER_WIDTH = 4.5f

/** The room of the buttons that move a row, in the header and the filters. */
@Composable
internal fun orderRoom(): Modifier = Modifier.width(rem(ORDER_WIDTH))

/** The field in a cell of a column with an editor. */
@Composable
internal fun <T> CellEditor(
    row: T,
    column: Column<T>,
    label: String,
    onChange: (String) -> Unit,
) {
    val value = column.field.value(row)
    // Room between the fields of one row and the next.
    val room = Modifier.padding(vertical = rem(0.25f))
    when (column.editor) {
        ColumnEditor.Switch -> Switch(value == "true", { onChange(it.toString()) }, label, room, hideLabel = true)
        ColumnEditor.Number ->
            NumberInput(
                value.toDoubleOrNull(),
                { number -> onChange(number?.let(::plainNumber).orEmpty()) },
                label,
                room,
                variant = FieldVariant.Ghost,
                hideLabel = true,
            )
        ColumnEditor.Text, null -> Input(value, onChange, label, room, variant = FieldVariant.Ghost, hideLabel = true)
    }
}

/** Where the rows on screen are in all of the data, and whether they can be moved. */
internal class Reorder(
    private val onReorder: (from: Int, to: Int) -> Unit,
    query: TableQuery,
    private val rows: Int,
    total: Int?,
) {
    private val offset = (query.page - 1) * (query.pageSize ?: 0)
    private val count = total ?: (offset + rows)

    // Sorted or narrowed, the order on screen is not that of the data.
    private val arranged = query.sort.isNotEmpty() || query.filters.isNotEmpty() || query.search.isNotEmpty()

    /** The buttons of the row at [position] on screen, which is named [name]. */
    @Composable
    fun Buttons(
        position: Int,
        name: String,
    ) {
        val index = offset + position
        val labels = RuiTheme.labels
        Row(orderRoom()) {
            IconButton(
                RuiIcons.ArrowUp,
                "${labels.moveUp}: $name",
                { onReorder(index, index - 1) },
                size = ControlSize.Sm,
                enabled = !arranged && index > 0,
            )
            IconButton(
                RuiIcons.ArrowDown,
                "${labels.moveDown}: $name",
                { onReorder(index, index + 1) },
                size = ControlSize.Sm,
                enabled = !arranged && index < count - 1,
            )
        }
    }
}
