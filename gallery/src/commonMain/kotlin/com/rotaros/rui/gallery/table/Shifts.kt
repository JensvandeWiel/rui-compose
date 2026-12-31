package com.rotaros.rui.gallery.table

import com.rotaros.rui.components.Column
import com.rotaros.rui.table.ColumnFilter
import com.rotaros.rui.table.FilterOption
import com.rotaros.rui.table.TablePage
import com.rotaros.rui.table.TableQuery
import com.rotaros.rui.table.applyTo
import kotlinx.coroutines.delay
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus

internal data class Shift(
    val id: String,
    val name: String,
    val team: String,
    val hours: Int,
    val day: LocalDate,
)

private val people = listOf("Ada", "Grace", "Linus", "Margaret", "Alan", "Barbara", "Dennis")
private val teams = listOf("Planning", "Support", "Field")

// A fixed day in the past, so the screenshots do not change with the date.
private val first = LocalDate(2026, 3, 2)

internal val shifts: List<Shift> =
    List(42) {
        Shift(
            "shift-$it",
            people[it % people.size],
            teams[it % teams.size],
            16 + (it * 7) % 25,
            first.plus(it, DateTimeUnit.DAY),
        )
    }

internal val shiftColumns: List<Column<Shift>> =
    listOf(
        Column("name", "Name", { it.name }, sortBy = { it.name }, filter = ColumnFilter.Text()),
        Column(
            "team",
            "Team",
            { it.team },
            sortBy = { it.team },
            filter = ColumnFilter.Choice(teams.map { FilterOption(it) }),
        ),
        Column("day", "Day", { "${it.day}" }, sortBy = { it.day }, filter = ColumnFilter.Dates { it.day }),
        Column(
            "hours",
            "Hours",
            { "${it.hours}" },
            sortBy = { it.hours },
            numeric = true,
            filter = ColumnFilter.Numbers { it.hours },
        ),
    )

/** Stands in for a server: it takes a while, and fails when you search for "fail". */
internal suspend fun loadShifts(query: TableQuery): TablePage<Shift> {
    delay(600)
    check(query.search != "fail") { "The server is not there" }
    return query.applyTo(shifts, shiftColumns.map { it.field })
}
