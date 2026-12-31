package com.rotaros.rui.table

import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

private data class Shift(
    val name: String,
    val team: String,
    val hours: Int,
    val day: LocalDate,
)

private val shifts =
    listOf(
        Shift("Ada", "Planning", 32, LocalDate(2026, 3, 1)),
        Shift("Grace", "Support", 40, LocalDate(2026, 3, 2)),
        Shift("Linus", "Planning", 24, LocalDate(2026, 3, 3)),
    )

private val fields =
    listOf<Field<Shift>>(
        Field("name", { it.name }, sortBy = { it.name }),
        Field("team", { it.team }, sortBy = { it.team }),
        Field("hours", { "${it.hours}" }, sortBy = { it.hours }, filter = ColumnFilter.Numbers { it.hours }),
        Field("day", { "${it.day}" }, filter = ColumnFilter.Dates { it.day }),
    )

private fun names(query: TableQuery) = query.applyTo(shifts, fields).rows.map { it.name }

class PipelineTest {
    @Test
    fun searchAndFilters() {
        assertEquals(listOf("Grace"), names(TableQuery(search = "supp")))
        val planning = TableQuery().filtered("team", FilterValue.Choice("Planning"))
        assertEquals(listOf("Ada", "Linus"), names(planning))
        assertEquals(listOf("Ada"), names(planning.filtered("hours", FilterValue.Numbers(min = 30.0))))
        val days = FilterValue.Dates(from = LocalDate(2026, 3, 2), to = LocalDate(2026, 3, 2))
        assertEquals(listOf("Grace"), names(TableQuery().filtered("day", days)))
    }

    @Test
    fun sortingByMoreThanOneKey() {
        assertEquals(listOf("Grace", "Ada", "Linus"), names(TableQuery().sortedBy("hours").sortedBy("hours")))
        val both = TableQuery(sort = listOf(Sort("team"), Sort("hours")))
        assertEquals(listOf("Linus", "Ada", "Grace"), names(both))
    }

    @Test
    fun aPageTooFarShowsTheLast() {
        val page = TableQuery(page = 9, pageSize = 2).applyTo(shifts, fields)
        assertEquals(listOf("Linus"), page.rows.map { it.name })
        assertEquals(3, page.total)
    }

    @Test
    fun changesGoBackToTheFirstPage() {
        val third = TableQuery(page = 3)
        assertEquals(1, third.searched("a").page)
        assertEquals(1, third.sortedBy("name").page)
        assertEquals(emptyMap(), third.filtered("team", FilterValue.Text("")).filters)
    }
}
