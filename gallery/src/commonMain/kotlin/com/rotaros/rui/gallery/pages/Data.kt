package com.rotaros.rui.gallery.pages

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.rotaros.rui.components.Calendar
import com.rotaros.rui.components.Chart
import com.rotaros.rui.components.ChartSeries
import com.rotaros.rui.components.ChartType
import com.rotaros.rui.components.DatePicker
import com.rotaros.rui.components.DateRange
import com.rotaros.rui.components.DateRangePicker
import com.rotaros.rui.components.DurationInput
import com.rotaros.rui.components.Pagination
import com.rotaros.rui.components.TimeInput
import com.rotaros.rui.components.WeekPicker
import com.rotaros.rui.gallery.Control
import com.rotaros.rui.gallery.Page
import com.rotaros.rui.gallery.Stack
import com.rotaros.rui.gallery.call
import com.rotaros.rui.gallery.state
import com.rotaros.rui.markdown.Markdown
import kotlinx.datetime.LocalDate

private val weekNumbers = Control.Flag("weekNumbers")
private val type = Control.Choice("type", ChartType.entries, ChartType.Bar)
private val stacked = Control.Flag("stacked")

// A fixed day in the past, so the screenshots do not change with the date.
private val day = LocalDate(2026, 3, 11)
private const val DAY = "LocalDate(2026, 3, 11)"

private val calendar =
    Page(
        "Calendar",
        "Dates",
        listOf(weekNumbers),
        code = { state("date", DAY) + "\n\n" + call("Calendar", "date", "{ date = it }", it.argument(weekNumbers)) },
    ) {
        var date by remember { mutableStateOf(day) }
        Calendar(date, { value -> date = value }, weekNumbers = it[weekNumbers])
    }

private val datePicker =
    Page(
        "DatePicker",
        "Dates",
        code = { state("date", DAY) + "\n\nDatePicker(date, { date = it }, label = \"Start\")" },
    ) {
        var date by remember { mutableStateOf(day) }
        var range by remember { mutableStateOf<DateRange?>(null) }
        Stack {
            DatePicker(date, { value -> date = value }, "Start")
            DateRangePicker(range, { value -> range = value }, "Period")
        }
    }

private val weekPicker =
    Page("WeekPicker", "Dates", code = { state("week", DAY) + "\n\nWeekPicker(week, { week = it })" }) {
        var week by remember { mutableStateOf(day) }
        WeekPicker(week, { week = it })
    }

private val time =
    Page(
        "TimeInput",
        "Dates",
        code = { state("start", "null as Int?") + "\n\nTimeInput(start, { start = it }, label = \"Start\")" },
    ) {
        var start by remember { mutableStateOf<Int?>(540) }
        var length by remember { mutableStateOf<Int?>(450) }
        Stack {
            TimeInput(start, { start = it }, "Start")
            DurationInput(length, { length = it }, "Length")
        }
    }

private val pagination =
    Page(
        "Pagination",
        "Data",
        code = { state("page", "1") + "\n\nPagination(page, pageCount = 20, onPageChange = { page = it })" },
    ) {
        var page by remember { mutableStateOf(6) }
        Pagination(page, 20, { page = it })
    }

private val chart =
    Page(
        "Chart",
        "Data",
        listOf(type, stacked),
        code = {
            call(
                "Chart",
                "categories = listOf(\"Mon\", \"Tue\")",
                "series = listOf(ChartSeries(\"Hours\", listOf(8.0, 6.0)))",
                "label = \"Hours per day\"",
                it.argument(type),
                it.argument(stacked),
            )
        },
    ) {
        Chart(
            listOf("Mon", "Tue", "Wed", "Thu", "Fri"),
            listOf(
                ChartSeries("Planned", listOf(32.0, 40.0, 36.0, 44.0, 28.0)),
                ChartSeries("Worked", listOf(30.0, 42.0, 31.0, 40.0, 33.0)),
            ),
            "Hours per day",
            type = it[type],
            stacked = it[stacked],
        )
    }

private const val SAMPLE = """## Release notes

Some **bold**, _italic_ and `code`, and a [link](https://example.com).

- [x] Done
- [ ] Not yet

> A quote.

| Package | Runtime |
| --- | --- |
| rui | Compose |

```kotlin
val answer = 42
```
"""

private val markdown =
    Page("Markdown", "Content", code = { "Markdown(\"## Release notes\")" }) { Markdown(SAMPLE) }

val dataPages = listOf(calendar, datePicker, weekPicker, time, pagination, chart, markdown) + tablePages
