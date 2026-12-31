package com.rotaros.rui.components

import kotlinx.datetime.DatePeriod
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.todayIn
import kotlin.time.Clock

private const val WEEK = 7
private const val THURSDAY = 3

public data class DateRange(
    val start: LocalDate,
    val end: LocalDate? = null,
) {
    public operator fun contains(date: LocalDate): Boolean = date >= start && date <= (end ?: start)
}

public fun today(): LocalDate = Clock.System.todayIn(TimeZone.currentSystemDefault())

internal fun LocalDate.addDays(days: Int): LocalDate = plus(days, DateTimeUnit.DAY)

internal fun LocalDate.addMonths(months: Int): LocalDate = plus(DatePeriod(months = months))

internal fun LocalDate.firstOfMonth(): LocalDate = LocalDate(year, month, 1)

/** The Monday of this week; ISO weeks start on Monday. */
public fun LocalDate.startOfWeek(): LocalDate = minus(dayOfWeek.ordinal, DateTimeUnit.DAY)

/** The ISO 8601 week number: the week of the year that holds this week's Thursday. */
public fun LocalDate.isoWeek(): Int = (startOfWeek().addDays(THURSDAY).dayOfYear - 1) / WEEK + 1

/** The weeks that show a month, whole weeks from Monday. */
internal fun weeksOf(month: LocalDate): List<List<LocalDate>> {
    val first = month.firstOfMonth()
    val last = first.addMonths(1).addDays(-1)
    return generateSequence(first.startOfWeek()) { it.addDays(WEEK) }
        .takeWhile { it <= last }
        .map { monday -> List(WEEK) { monday.addDays(it) } }
        .toList()
}
