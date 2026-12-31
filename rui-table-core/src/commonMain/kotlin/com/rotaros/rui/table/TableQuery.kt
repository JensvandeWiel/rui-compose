package com.rotaros.rui.table

import kotlinx.datetime.LocalDate
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** One key of the order of a table. */
@Serializable
public data class Sort(
    val column: String,
    val ascending: Boolean = true,
)

/** What one column is narrowed to. */
@Serializable
public sealed interface FilterValue {
    /** Whether it narrows nothing, so it can be left out. */
    public val isEmpty: Boolean

    @Serializable
    @SerialName("text")
    public data class Text(
        val value: String,
    ) : FilterValue {
        override val isEmpty: Boolean get() = value.isBlank()
    }

    @Serializable
    @SerialName("choice")
    public data class Choice(
        val values: Set<String>,
    ) : FilterValue {
        public constructor(vararg values: String) : this(values.toSet())

        override val isEmpty: Boolean get() = values.isEmpty()
    }

    /** From and to are both included. */
    @Serializable
    @SerialName("dates")
    public data class Dates(
        val from: LocalDate? = null,
        val to: LocalDate? = null,
    ) : FilterValue {
        override val isEmpty: Boolean get() = from == null && to == null
    }

    /** Min and max are both included. */
    @Serializable
    @SerialName("numbers")
    public data class Numbers(
        val min: Double? = null,
        val max: Double? = null,
    ) : FilterValue {
        override val isEmpty: Boolean get() = min == null && max == null
    }
}

/**
 * What the user asked a table for. Every change returns a copy, and one that changes which rows there are goes
 * back to page 1.
 */
@Serializable
public data class TableQuery(
    val search: String = "",
    /** By column id. */
    val filters: Map<String, FilterValue> = emptyMap(),
    /** The first key counts first. */
    val sort: List<Sort> = emptyList(),
    /** Counted from 1. */
    val page: Int = 1,
    /** Null for all rows at once. */
    val pageSize: Int? = null,
) {
    public fun searched(text: String): TableQuery = copy(search = text, page = 1)

    /** A null or empty [value] takes the filter off. */
    public fun filtered(
        column: String,
        value: FilterValue?,
    ): TableQuery {
        val next = if (value == null || value.isEmpty) filters - column else filters + (column to value)
        return copy(filters = next, page = 1)
    }

    /** Without search and filters. */
    public fun cleared(): TableQuery = copy(search = "", filters = emptyMap(), page = 1)

    /** Ascending, then descending, then not sorted, as a click on a header does. */
    public fun sortedBy(column: String): TableQuery {
        val current = sort.firstOrNull { it.column == column }
        val next =
            when {
                current == null -> listOf(Sort(column))
                current.ascending -> listOf(Sort(column, ascending = false))
                else -> emptyList()
            }
        return copy(sort = next, page = 1)
    }

    public fun paged(page: Int): TableQuery = copy(page = page.coerceAtLeast(1))

    public fun sized(pageSize: Int?): TableQuery = copy(pageSize = pageSize, page = 1)

    /** How many pages [total] rows make, at least one. */
    public fun pages(total: Int): Int {
        val size = pageSize ?: return 1
        return ((total + size - 1) / size).coerceAtLeast(1)
    }
}
