package com.rotaros.rui.table

import kotlinx.datetime.LocalDate

/** The rows in which the search of [query] is found. */
public fun <T> List<T>.search(
    query: TableQuery,
    fields: List<Field<T>>,
): List<T> {
    val text = query.search.trim()
    if (text.isEmpty()) return this
    val searched = fields.filter { it.searchable }
    return filter { row -> searched.any { it.value(row).contains(text, ignoreCase = true) } }
}

/** The rows that pass every filter of [query]. A filter of a column that is not in [fields] is ignored. */
public fun <T> List<T>.filter(
    query: TableQuery,
    fields: List<Field<T>>,
): List<T> {
    val active =
        query.filters.mapNotNull { (id, value) ->
            fields.firstOrNull { it.id == id }?.takeUnless { value.isEmpty }?.let { it to value }
        }
    if (active.isEmpty()) return this
    return filter { row -> active.all { (field, value) -> field.accepts(row, value) } }
}

private fun <T> Field<T>.accepts(
    row: T,
    wanted: FilterValue,
): Boolean {
    matches?.let { return it(row, wanted) }
    return when (wanted) {
        is FilterValue.Text -> value(row).contains(wanted.value.trim(), ignoreCase = true)
        is FilterValue.Choice -> value(row) in wanted.values
        is FilterValue.Dates -> {
            val dates = filter as? ColumnFilter.Dates<T>
            dates == null || wanted.holds(dates.of(row))
        }
        is FilterValue.Numbers -> {
            val numbers = filter as? ColumnFilter.Numbers<T>
            numbers == null || wanted.holds(numbers.of(row)?.toDouble())
        }
    }
}

private fun FilterValue.Dates.holds(date: LocalDate?): Boolean =
    date != null && (from == null || date >= from) && (to == null || date <= to)

private fun FilterValue.Numbers.holds(number: Double?): Boolean =
    number != null && (min == null || number >= min) && (max == null || number <= max)

/** The rows in the order of [query]. Equal rows keep theirs, and a missing key comes first. */
public fun <T> List<T>.sort(
    query: TableQuery,
    fields: List<Field<T>>,
): List<T> {
    val keys =
        query.sort.mapNotNull { order ->
            val key = fields.firstOrNull { it.id == order.column }?.sortBy ?: return@mapNotNull null
            val ascending = Comparator<T> { a, b -> compareValues(key(a), key(b)) }
            if (order.ascending) ascending else ascending.reversed()
        }
    if (keys.isEmpty()) return this
    return sortedWith(keys.reduce { first, next -> first.then(next) })
}

/** The page of [query], or the last one when there is no such page. */
public fun <T> List<T>.paginate(query: TableQuery): TablePage<T> {
    val pageSize = query.pageSize ?: return TablePage(this, size)
    val page = query.page.coerceIn(1, query.pages(size))
    return TablePage(drop((page - 1) * pageSize).take(pageSize), size)
}

/** Search, filters, order and page in one go, for rows that are all in memory. */
public fun <T> TableQuery.applyTo(
    rows: List<T>,
    fields: List<Field<T>>,
): TablePage<T> =
    rows
        .search(this, fields)
        .filter(this, fields)
        .sort(this, fields)
        .paginate(this)
