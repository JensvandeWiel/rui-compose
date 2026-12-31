package com.rotaros.rui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.rotaros.rui.foundation.Label
import com.rotaros.rui.icons.RuiIcons
import com.rotaros.rui.theme.ControlSize
import com.rotaros.rui.theme.Metrics
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem
import kotlinx.datetime.LocalDate

/** A month to choose one day from. */
@Composable
public fun Calendar(
    value: LocalDate?,
    onValueChange: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
    enabled: (LocalDate) -> Boolean = { true },
    weekNumbers: Boolean = false,
) {
    MonthGrid(value, { it == value }, onValueChange, modifier, enabled, weekNumbers)
}

/** A month to choose a range from: the first press starts it, the second ends it. */
@Composable
public fun RangeCalendar(
    value: DateRange?,
    onValueChange: (DateRange) -> Unit,
    modifier: Modifier = Modifier,
    enabled: (LocalDate) -> Boolean = { true },
    weekNumbers: Boolean = false,
) {
    val pick = { date: LocalDate ->
        val open = value != null && value.end == null && date >= value.start
        onValueChange(if (open) value.copy(end = date) else DateRange(date))
    }
    val ends = { date: LocalDate -> value != null && (date == value.start || date == value.end) }
    MonthGrid(value?.start, ends, pick, modifier, enabled, weekNumbers) { bandOf(value, it) }
}

/** A month to choose any number of days from. */
@Composable
public fun MultiCalendar(
    selected: Set<LocalDate>,
    onSelectedChange: (Set<LocalDate>) -> Unit,
    modifier: Modifier = Modifier,
    enabled: (LocalDate) -> Boolean = { true },
    weekNumbers: Boolean = false,
) {
    val pick = { date: LocalDate -> onSelectedChange(if (date in selected) selected - date else selected + date) }
    MonthGrid(selected.minOrNull(), { it in selected }, pick, modifier, enabled, weekNumbers)
}

@Composable
internal fun MonthGrid(
    anchor: LocalDate?,
    selected: (LocalDate) -> Boolean,
    onPick: (LocalDate) -> Unit,
    modifier: Modifier,
    enabled: (LocalDate) -> Boolean,
    weekNumbers: Boolean,
    band: (LocalDate) -> Band? = { null },
) {
    val labels = RuiTheme.labels
    var cursor by remember { mutableStateOf(anchor ?: today()) }
    var moved by remember { mutableStateOf(0) }
    val requester = remember { FocusRequester() }
    val month = cursor.firstOfMonth()
    LaunchedEffect(moved) { if (moved > 0) requester.requestFocus() }
    LaunchedEffect(anchor) { if (anchor != null) cursor = anchor }

    val cell = Metrics.control(ControlSize.Sm)
    Column(modifier, verticalArrangement = Arrangement.spacedBy(rem(0.125f))) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                RuiIcons.ChevronLeft,
                labels.previousMonth,
                { cursor = month.addMonths(-1) },
                size = ControlSize.Sm,
            )
            Label(
                "${labels.month(month.month)} ${month.year}",
                Modifier.width(cell * (if (weekNumbers) 6 else 5)),
                RuiTheme.typography.sm,
                weight = FontWeight.Medium,
                align = TextAlign.Center,
            )
            IconButton(RuiIcons.ChevronRight, labels.nextMonth, { cursor = month.addMonths(1) }, size = ControlSize.Sm)
        }
        Row(Modifier.clearAndSetSemantics {}) {
            if (weekNumbers) Box(Modifier.width(cell))
            for (day in labels.weekdays) {
                val color = RuiTheme.colors.mutedForeground
                Label(day, Modifier.width(cell), RuiTheme.typography.xs, color, align = TextAlign.Center)
            }
        }
        for (week in weeksOf(month)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (weekNumbers) {
                    val color = RuiTheme.colors.mutedForeground
                    val number = week.first().isoWeek().toString()
                    Label(number, Modifier.width(cell), RuiTheme.typography.x2s, color, align = TextAlign.Center)
                }
                for (date in week) {
                    if (date.month != month.month) {
                        Box(Modifier.size(cell))
                    } else {
                        DayCell(
                            date,
                            selected(date),
                            band(date),
                            date == cursor,
                            enabled(date),
                            requester,
                            onMove = {
                                cursor = it
                                moved++
                            },
                            onPick = {
                                cursor = date
                                onPick(date)
                            },
                        )
                    }
                }
            }
        }
    }
}
