package com.rotaros.rui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import com.rotaros.rui.theme.RuiTheme
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.useContents
import kotlinx.datetime.LocalDate
import platform.CoreGraphics.CGSizeMake
import platform.Foundation.NSCalendar
import platform.Foundation.NSCalendarIdentifierGregorian
import platform.Foundation.NSCalendarUnitDay
import platform.Foundation.NSCalendarUnitHour
import platform.Foundation.NSCalendarUnitMinute
import platform.Foundation.NSCalendarUnitMonth
import platform.Foundation.NSCalendarUnitYear
import platform.Foundation.NSDate
import platform.Foundation.NSDateComponents
import platform.UIKit.NSLayoutConstraint
import platform.UIKit.UIControlEventValueChanged
import platform.UIKit.UIDatePicker
import platform.UIKit.UIDatePickerMode
import platform.UIKit.UIDatePickerStyle
import platform.UIKit.UIModalPresentationPageSheet
import platform.UIKit.UISheetPresentationControllerDetent
import platform.UIKit.UIView
import platform.UIKit.UIViewController
import platform.UIKit.presentationController
import platform.UIKit.safeAreaLayoutGuide
import platform.UIKit.sheetPresentationController

private const val HOUR = 60
private const val NOON = 12L
private const val MARGIN = 16.0

// The width a calendar is measured at, which every phone has.
private const val WIDTH = 343.0

// UILayoutPriorityRequired and UILayoutPriorityFittingSizeLevel.
private const val REQUIRED = 1000f
private const val LOWEST = 50f

private fun gregorian() = NSCalendar(calendarIdentifier = NSCalendarIdentifierGregorian)

@Composable
internal actual fun NativeDateSheet(
    value: LocalDate?,
    onValueChange: (LocalDate) -> Unit,
    onClose: () -> Unit,
) {
    val change by rememberUpdatedState(onValueChange)
    PickerSheet(onClose, {
        val picker =
            UIDatePicker().also {
                it.calendar = gregorian()
                it.datePickerMode = UIDatePickerMode.UIDatePickerModeDate
                it.preferredDatePickerStyle = UIDatePickerStyle.UIDatePickerStyleInline
                if (value != null) {
                    val parts = NSDateComponents()
                    parts.year = value.year.toLong()
                    parts.month = (value.month.ordinal + 1).toLong()
                    parts.day = value.day.toLong()
                    // Noon, which every day has in every zone.
                    parts.hour = NOON
                    it.date = gregorian().dateFromComponents(parts) ?: NSDate()
                }
            }
        listening(picker) {
            val units = NSCalendarUnitYear or NSCalendarUnitMonth or NSCalendarUnitDay
            val parts = gregorian().components(units, fromDate = picker.date)
            change(LocalDate(parts.year.toInt(), parts.month.toInt(), parts.day.toInt()))
        }
    })
}

@Composable
internal actual fun NativeTimeSheet(
    minutes: Int?,
    onValueChange: (Int) -> Unit,
    onClose: () -> Unit,
) {
    val change by rememberUpdatedState(onValueChange)
    PickerSheet(onClose, {
        val picker =
            UIDatePicker().also {
                it.datePickerMode = UIDatePickerMode.UIDatePickerModeTime
                it.preferredDatePickerStyle = UIDatePickerStyle.UIDatePickerStyleWheels
                if (minutes != null) {
                    val today = NSCalendarUnitYear or NSCalendarUnitMonth or NSCalendarUnitDay
                    val parts = gregorian().components(today, fromDate = NSDate())
                    parts.hour = (minutes / HOUR).toLong()
                    parts.minute = (minutes % HOUR).toLong()
                    it.date = gregorian().dateFromComponents(parts) ?: NSDate()
                }
            }
        listening(picker) {
            val units = NSCalendarUnitHour or NSCalendarUnitMinute
            val parts = gregorian().components(units, fromDate = picker.date)
            change(parts.hour.toInt() * HOUR + parts.minute.toInt())
        }
    })
}

/** What a sheet shows, and what is to be let go when it goes. */
internal class Picker(
    val view: UIView,
    val release: () -> Unit = {},
)

@OptIn(ExperimentalForeignApi::class)
private fun listening(
    picker: UIDatePicker,
    picked: () -> Unit,
): Picker {
    val target = ControlTarget(picked)
    picker.addTarget(target, controlChanged, UIControlEventValueChanged)
    // The control holds its target weakly.
    return Picker(picker) { picker.removeTarget(target, controlChanged, UIControlEventValueChanged) }
}

/**
 * A sheet of UIKit alone: a system view inside a composition that is itself in a sheet
 * is placed against the screen, not the sheet.
 */
@OptIn(ExperimentalForeignApi::class)
@Composable
internal fun PickerSheet(
    onClose: () -> Unit,
    make: () -> Picker,
) {
    val close by rememberUpdatedState(onClose)
    val delegate = remember { SheetDismissal { close() } }
    val dark = RuiTheme.colors.isDark
    val background = RuiTheme.colors.surface.toUIColor()
    val tint = RuiTheme.colors.accent.toUIColor()
    DisposableEffect(Unit) {
        val made = make()
        val picker = made.view
        picker.tintColor = tint
        picker.translatesAutoresizingMaskIntoConstraints = false
        val sheet = UIViewController()
        sheet.view.backgroundColor = background
        sheet.view.addSubview(picker)
        val area = sheet.view.safeAreaLayoutGuide
        NSLayoutConstraint.activateConstraints(
            listOf(
                picker.topAnchor.constraintEqualToAnchor(area.topAnchor, constant = MARGIN),
                picker.leadingAnchor.constraintEqualToAnchor(area.leadingAnchor, constant = MARGIN),
                picker.trailingAnchor.constraintEqualToAnchor(area.trailingAnchor, constant = -MARGIN),
            ),
        )
        sheet.modalPresentationStyle = UIModalPresentationPageSheet
        sheet.overrideUserInterfaceStyle = interfaceStyle(dark)
        sheet.sheetPresentationController?.let {
            // As high as the picker, not the half of the screen.
            val fitted =
                picker.systemLayoutSizeFittingSize(
                    CGSizeMake(WIDTH, 0.0),
                    withHorizontalFittingPriority = REQUIRED,
                    verticalFittingPriority = LOWEST,
                )
            val height = fitted.useContents { height } + 2 * MARGIN
            it.detents =
                listOf(UISheetPresentationControllerDetent.customDetentWithIdentifier(null) { _ -> height })
            it.prefersGrabberVisible = true
        }
        sheet.presentationController?.delegate = delegate
        topController()?.presentViewController(sheet, animated = true, completion = null)
        onDispose {
            made.release()
            if (sheet.presentingViewController != null) sheet.dismissViewControllerAnimated(true, completion = null)
        }
    }
}
