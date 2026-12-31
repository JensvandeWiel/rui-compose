package com.rotaros.rui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import com.rotaros.rui.theme.RuiTheme
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ObjCSignatureOverride
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus
import platform.Foundation.NSCalendar
import platform.Foundation.NSCalendarIdentifierGregorian
import platform.Foundation.NSDateComponents
import platform.UIKit.UIAction
import platform.UIKit.UIButton
import platform.UIKit.UIButtonConfiguration
import platform.UIKit.UIButtonTypeSystem
import platform.UIKit.UICalendarSelectionMultiDate
import platform.UIKit.UICalendarSelectionMultiDateDelegateProtocol
import platform.UIKit.UICalendarView
import platform.UIKit.UILayoutConstraintAxisVertical
import platform.UIKit.UIMenu
import platform.UIKit.UIStackView
import platform.darwin.NSObject

private fun LocalDate.parts() =
    NSDateComponents().also {
        it.calendar = NSCalendar(calendarIdentifier = NSCalendarIdentifierGregorian)
        it.year = year.toLong()
        it.month = (month.ordinal + 1).toLong()
        it.day = day.toLong()
    }

private fun NSDateComponents.toDay() = LocalDate(year.toInt(), month.toInt(), day.toInt())

private fun DateRange.days(): List<LocalDate> =
    generateSequence(start) { it.plus(1, DateTimeUnit.DAY) }.takeWhile { it in this }.toList()

/** UIKit has no range of its own: every day between the two ends is selected in its calendar. */
@OptIn(BetaInteropApi::class)
private class RangeSelection(
    var range: DateRange?,
    private val changed: (DateRange) -> Unit,
) : NSObject(),
    UICalendarSelectionMultiDateDelegateProtocol {
    val selection = UICalendarSelectionMultiDate(this)

    fun show(animated: Boolean) {
        selection.setSelectedDates(range?.days().orEmpty().map { it.parts() }, animated)
    }

    private fun press(date: LocalDate) {
        val from = range?.takeIf { it.end == null && date >= it.start }
        val next = from?.copy(end = date) ?: DateRange(date)
        range = next
        show(animated = true)
        changed(next)
    }

    @ObjCSignatureOverride
    override fun multiDateSelection(
        selection: UICalendarSelectionMultiDate,
        didSelectDate: NSDateComponents,
    ) = press(didSelectDate.toDay())

    // A day already in the range starts over from there, or closes a range of one day.
    @ObjCSignatureOverride
    override fun multiDateSelection(
        selection: UICalendarSelectionMultiDate,
        didDeselectDate: NSDateComponents,
    ) = press(didDeselectDate.toDay())
}

@Composable
internal actual fun NativeRangeSheet(
    value: DateRange?,
    presets: List<DatePreset>,
    onValueChange: (DateRange) -> Unit,
    onClose: () -> Unit,
) {
    val change by rememberUpdatedState(onValueChange)
    val close by rememberUpdatedState(onClose)
    val tint = RuiTheme.colors.accent.toUIColor()
    val title = RuiTheme.labels.presets
    PickerSheet(onClose, {
        val range = RangeSelection(value) { change(it) }
        val calendar = UICalendarView()
        calendar.calendar = NSCalendar(calendarIdentifier = NSCalendarIdentifierGregorian)
        calendar.tintColor = tint
        calendar.selectionBehavior = range.selection
        range.show(animated = false)
        value?.let { calendar.setVisibleDateComponents(it.start.parts(), animated = false) }
        val stack = UIStackView()
        stack.axis = UILayoutConstraintAxisVertical
        if (presets.isNotEmpty()) {
            stack.addArrangedSubview(
                presetButton(title, presets) {
                    change(it)
                    close()
                },
            )
        }
        stack.addArrangedSubview(calendar)
        // The selection holds its delegate weakly.
        Picker(stack) { range.selection.setSelectedDates(emptyList<NSDateComponents>(), animated = false) }
    })
}

private fun presetButton(
    title: String,
    presets: List<DatePreset>,
    onPick: (DateRange) -> Unit,
): UIButton {
    val button = UIButton.buttonWithType(UIButtonTypeSystem)
    button.configuration = UIButtonConfiguration.plainButtonConfiguration()
    button.setTitle(title, forState = 0u)
    button.menu =
        UIMenu.menuWithChildren(
            presets.map { preset -> UIAction.actionWithTitle(preset.label, null, null) { onPick(preset.range) } },
        )
    button.showsMenuAsPrimaryAction = true
    return button
}
