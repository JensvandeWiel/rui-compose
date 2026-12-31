package com.rotaros.rui.table

import kotlinx.datetime.LocalDate

/** A choice of a filter. */
public data class FilterOption(
    val value: String,
    val label: String = value,
)

/** How a column can be narrowed. */
public sealed interface ColumnFilter<T> {
    /** Rows whose text holds what is typed. */
    public class Text<T> : ColumnFilter<T>

    /** Rows whose text is one of the chosen values. */
    public class Choice<T>(
        public val options: List<FilterOption>,
    ) : ColumnFilter<T>

    public class Dates<T>(
        public val of: (T) -> LocalDate?,
    ) : ColumnFilter<T>

    public class Numbers<T>(
        public val of: (T) -> Number?,
    ) : ColumnFilter<T>
}

/** What a column is, apart from how it looks: its text, and how it sorts and filters. */
public class Field<T>(
    public val id: String,
    public val value: (T) -> String,
    public val sortBy: ((T) -> Comparable<*>?)? = null,
    public val filter: ColumnFilter<T>? = null,
    /** Whether the search looks in it. */
    public val searchable: Boolean = true,
    /** Replaces how [filter] matches. */
    public val matches: ((T, FilterValue) -> Boolean)? = null,
)
