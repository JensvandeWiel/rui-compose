package com.rotaros.rui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.rotaros.rui.foundation.PopupSide
import com.rotaros.rui.icons.RuiIcons
import com.rotaros.rui.theme.ControlSize
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem
import kotlinx.datetime.LocalDate

private const val WEEK = 7

/** Steps through weeks, or picks one from a calendar. [value] is any day of the week shown. */
@Composable
public fun WeekPicker(
    value: LocalDate,
    onValueChange: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
    size: ControlSize = ControlSize.Md,
) {
    val labels = RuiTheme.labels
    val monday = value.startOfWeek()
    Row(
        modifier,
        horizontalArrangement = Arrangement.spacedBy(rem(0.25f)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(RuiIcons.ChevronLeft, labels.previousWeek, { onValueChange(monday.addDays(-WEEK)) }, size = size)
        Popover(
            side = PopupSide.Bottom,
            trigger = {
                Button(
                    "${labels.week} ${monday.isoWeek()}, ${monday.year}",
                    it::toggle,
                    Modifier.widthIn(min = rem(10f)),
                    variant = ButtonVariant.Outline,
                    size = size,
                )
            },
        ) { state ->
            MonthGrid(
                monday,
                { it == monday || it == monday.addDays(WEEK - 1) },
                {
                    onValueChange(it.startOfWeek())
                    state.close()
                },
                Modifier.padding(rem(0f)),
                { true },
                weekNumbers = true,
            ) { bandOf(DateRange(monday, monday.addDays(WEEK - 1)), it) }
        }
        IconButton(RuiIcons.ChevronRight, labels.nextWeek, { onValueChange(monday.addDays(WEEK)) }, size = size)
    }
}
