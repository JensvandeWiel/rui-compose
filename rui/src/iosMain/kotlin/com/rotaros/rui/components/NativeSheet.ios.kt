package com.rotaros.rui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import com.rotaros.rui.theme.RuiTheme
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.ObjCSignatureOverride
import platform.Foundation.NSIndexPath
import platform.UIKit.UIAdaptivePresentationControllerDelegateProtocol
import platform.UIKit.UIImage
import platform.UIKit.UIModalPresentationPageSheet
import platform.UIKit.UINavigationController
import platform.UIKit.UIPresentationController
import platform.UIKit.UISheetPresentationControllerDetent
import platform.UIKit.UITableView
import platform.UIKit.UITableViewCell
import platform.UIKit.UITableViewCellAccessoryType
import platform.UIKit.UITableViewCellStyle
import platform.UIKit.UITableViewController
import platform.UIKit.UITableViewDataSourceProtocol
import platform.UIKit.UITableViewDelegateProtocol
import platform.UIKit.UITableViewStyle
import platform.UIKit.presentationController
import platform.UIKit.row
import platform.UIKit.section
import platform.UIKit.sheetPresentationController
import platform.darwin.NSInteger
import platform.darwin.NSObject

@OptIn(ExperimentalForeignApi::class)
@Composable
internal actual fun NativeSheet(
    title: String,
    rows: List<NativeRow>,
    onClose: () -> Unit,
) {
    val close by rememberUpdatedState(onClose)
    val images = rows.map { rememberTabImage(it.icon) }
    val dark = RuiTheme.colors.isDark
    val tint = RuiTheme.colors.foreground.toUIColor()
    val list = remember { SheetList { close() } }
    val table = remember { UITableViewController(style = UITableViewStyle.UITableViewStyleInsetGrouped) }
    SideEffect {
        val changed = list.show(rows.toList(), images)
        if (changed) table.tableView.reloadData()
    }
    DisposableEffect(Unit) {
        table.title = title
        table.tableView.dataSource = list
        table.tableView.delegate = list
        table.tableView.tintColor = tint
        val sheet = UINavigationController(rootViewController = table)
        sheet.modalPresentationStyle = UIModalPresentationPageSheet
        sheet.overrideUserInterfaceStyle = interfaceStyle(dark)
        sheet.sheetPresentationController?.let {
            it.detents =
                listOf(
                    UISheetPresentationControllerDetent.mediumDetent(),
                    UISheetPresentationControllerDetent.largeDetent(),
                )
            it.prefersGrabberVisible = true
        }
        sheet.presentationController?.delegate = list
        topController()?.presentViewController(sheet, animated = true, completion = null)
        onDispose {
            if (sheet.presentingViewController != null) sheet.dismissViewControllerAnimated(true, completion = null)
        }
    }
}

@OptIn(BetaInteropApi::class, ExperimentalForeignApi::class)
private class SheetList(
    private val onClose: () -> Unit,
) : NSObject(),
    UITableViewDataSourceProtocol,
    UITableViewDelegateProtocol,
    UIAdaptivePresentationControllerDelegateProtocol {
    private var groups: List<Pair<String?, List<Pair<NativeRow, UIImage?>>>> = emptyList()

    /** Takes the rows and says whether they differ from before. */
    fun show(
        rows: List<NativeRow>,
        images: List<UIImage?>,
    ): Boolean {
        val before = groups.flatMap { group -> group.second.map { it.first } }
        val next = rows.zip(images)
        groups = next.groupBy { it.first.group }.toList()
        return before != groups.flatMap { group -> group.second.map { it.first } }
    }

    override fun numberOfSectionsInTableView(tableView: UITableView): NSInteger = groups.size.toLong()

    @ObjCSignatureOverride
    override fun tableView(
        tableView: UITableView,
        numberOfRowsInSection: NSInteger,
    ): NSInteger = groups[numberOfRowsInSection.toInt()].second.size.toLong()

    @ObjCSignatureOverride
    override fun tableView(
        tableView: UITableView,
        titleForHeaderInSection: NSInteger,
    ): String? = groups[titleForHeaderInSection.toInt()].first

    @ObjCSignatureOverride
    override fun tableView(
        tableView: UITableView,
        cellForRowAtIndexPath: NSIndexPath,
    ): UITableViewCell {
        val (row, image) = at(cellForRowAtIndexPath)
        val cell = UITableViewCell(style = UITableViewCellStyle.UITableViewCellStyleDefault, reuseIdentifier = null)
        val content = cell.defaultContentConfiguration()
        content.text = row.label
        content.image = image
        cell.contentConfiguration = content
        if (row.current) cell.accessoryType = UITableViewCellAccessoryType.UITableViewCellAccessoryCheckmark
        return cell
    }

    @ObjCSignatureOverride
    override fun tableView(
        tableView: UITableView,
        didSelectRowAtIndexPath: NSIndexPath,
    ) {
        at(didSelectRowAtIndexPath).first.onClick()
    }

    override fun presentationControllerDidDismiss(presentationController: UIPresentationController): Unit = onClose()

    private fun at(path: NSIndexPath) = groups[path.section.toInt()].second[path.row.toInt()]
}
