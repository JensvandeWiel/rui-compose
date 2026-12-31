package com.rotaros.rui.components

import androidx.compose.foundation.hoverable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.LayoutDirection
import com.rotaros.rui.foundation.Label
import com.rotaros.rui.foundation.dimmed
import com.rotaros.rui.foundation.focusRing
import com.rotaros.rui.foundation.hovered
import com.rotaros.rui.foundation.surface
import com.rotaros.rui.theme.ControlSize
import com.rotaros.rui.theme.Metrics
import com.rotaros.rui.theme.Radius
import com.rotaros.rui.theme.RuiColors
import com.rotaros.rui.theme.RuiTheme
import kotlinx.datetime.LocalDate

private const val WEEK = 7

/** Where a day stands in a chosen period of more than one day. */
internal enum class Band { Start, Middle, End }

internal fun bandOf(
    range: DateRange?,
    date: LocalDate,
): Band? {
    val end = range?.end
    return when {
        end == null || end == range.start || date !in range -> null
        date == range.start -> Band.Start
        date == end -> Band.End
        else -> Band.Middle
    }
}

/** The tint behind a period, from the middle of its first day to the middle of its last. */
@Composable
private fun Modifier.rangeBand(band: Band?): Modifier {
    if (band == null) return this
    val tint = RuiTheme.colors.accent.copy(alpha = RuiColors.TINT_STRONG)
    return drawBehind {
        val half = size.width / 2
        val start = if (band == Band.Start) half else 0f
        val end = if (band == Band.End) half else size.width
        val left = if (layoutDirection == LayoutDirection.Ltr) start else size.width - end
        drawRect(tint, Offset(left, 0f), Size(end - start, size.height))
    }
}

@Composable
internal fun DayCell(
    date: LocalDate,
    selected: Boolean,
    band: Band?,
    tabStop: Boolean,
    enabled: Boolean,
    requester: FocusRequester,
    onMove: (LocalDate) -> Unit,
    onPick: () -> Unit,
) {
    val source = choiceSource()
    val colors = RuiTheme.colors
    val labels = RuiTheme.labels
    val hovered = source.hovered(enabled)
    val background =
        when {
            selected -> colors.accent
            hovered -> colors.hoverTint
            else -> colors.hoverTint.copy(alpha = 0f)
        }
    val isToday = date == today()
    Box(
        Modifier
            .size(Metrics.control(ControlSize.Sm))
            .dimmed(enabled)
            .rangeBand(band)
            .focusRing(source, Radius.full, inset = true)
            .onPreviewKeyEvent {
                if (it.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                val next =
                    when (it.key) {
                        Key.DirectionLeft -> date.addDays(-1)
                        Key.DirectionRight -> date.addDays(1)
                        Key.DirectionUp -> date.addDays(-WEEK)
                        Key.DirectionDown -> date.addDays(WEEK)
                        Key.PageUp -> date.addMonths(-1)
                        Key.PageDown -> date.addMonths(1)
                        Key.MoveHome -> date.startOfWeek()
                        Key.MoveEnd -> date.startOfWeek().addDays(WEEK - 1)
                        else -> return@onPreviewKeyEvent false
                    }
                onMove(next)
                true
            }.then(if (tabStop) Modifier.focusRequester(requester) else Modifier)
            .focusProperties { canFocus = tabStop }
            .hoverable(source, enabled)
            .selectable(selected || band != null, source, null, enabled, Role.Button, onPick)
            .semantics { contentDescription = "${date.day} ${labels.month(date.month)} ${date.year}" }
            .surface(Radius.full, background),
        contentAlignment = Alignment.Center,
    ) {
        val color = if (selected) colors.accentForeground else colors.foreground
        val type = RuiTheme.typography.sm
        val today = type.copy(fontWeight = FontWeight.Bold, textDecoration = TextDecoration.Underline)
        Label(date.day.toString(), style = if (isToday) today else type, color = color)
    }
}
