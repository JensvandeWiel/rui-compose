package com.rotaros.rui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import com.rotaros.rui.table.ColumnFilter
import com.rotaros.rui.table.Field

/** The place of a column in the cards of a narrow screen: heading the card, instead of the first column, or left out. */
public enum class ColumnMobile { Title, Hidden }

/** How a column of a [DataTable] looks. What it is, and how it sorts and filters, is its [field]. */
@Immutable
public class Column<T>(
    public val field: Field<T>,
    public val header: String,
    /** Relative width. */
    public val weight: Float = 1f,
    public val numeric: Boolean = false,
    public val cell: (@Composable (T) -> Unit)? = null,
    /** Makes the cells fields, with the `onCellChange` of the table. */
    public val editor: ColumnEditor? = null,
    /** Null for a line in the card with the header before the value. */
    public val mobile: ColumnMobile? = null,
) {
    public constructor(
        id: String,
        header: String,
        value: (T) -> String,
        weight: Float = 1f,
        sortBy: ((T) -> Comparable<*>?)? = null,
        numeric: Boolean = false,
        filter: ColumnFilter<T>? = null,
        cell: (@Composable (T) -> Unit)? = null,
        editor: ColumnEditor? = null,
        mobile: ColumnMobile? = null,
    ) : this(Field(id, value, sortBy, filter), header, weight, numeric, cell, editor, mobile)

    public val id: String get() = this.field.id
}
