package com.rotaros.rui.table

/** One page as a source returns it. A null [total] means the source cannot count. */
public data class TablePage<T>(
    val rows: List<T>,
    val total: Int? = null,
)

/** What a table shows. */
public data class TableData<T>(
    val rows: List<T>,
    val total: Int? = null,
    val loading: Boolean = false,
    val error: Throwable? = null,
)
