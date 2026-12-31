package com.rotaros.rui.components

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import com.rotaros.rui.icons.RuiIcons
import com.rotaros.rui.table.Sort
import com.rotaros.rui.terminal.LogBuffer
import com.rotaros.rui.theme.RuiTheme
import kotlin.test.Test
import kotlin.test.assertEquals

private val names = listOf("Ada", "Grace")
private val columns =
    listOf<Column<String>>(
        Column("name", "Name", { it }, sortBy = { it }),
        Column("size", "Letters", { it.length.toString() }),
    )

private const val PHONE = 400
private const val HEIGHT = 800

@OptIn(ExperimentalTestApi::class)
class NarrowTest {
    @Test
    fun aNarrowTableIsCardsThatSortFromAMenu() =
        runDesktopComposeUiTest(PHONE, HEIGHT) {
            val state = TableState<String>()
            setContent { RuiTheme { DataTable(names, columns, { it }, "Members", state = state) } }
            // Each card names its values, as there is no header.
            onAllNodesWithText("Letters").assertCountEquals(names.size)
            onNodeWithText("Sort").performClick()
            onNodeWithText("Name, descending").performClick()
            assertEquals(listOf(Sort("name", ascending = false)), state.query.sort)
        }

    @Test
    fun aNarrowTableCanStayATable() =
        runDesktopComposeUiTest(PHONE, HEIGHT) {
            setContent {
                RuiTheme { DataTable(names, columns, { it }, "Members", mobile = TableMobile.Scroll) }
            }
            onAllNodesWithText("Letters").assertCountEquals(1)
        }

    @Test
    fun markedItemsAreTabsAndTheRestIsBehindMore() =
        runDesktopComposeUiTest(PHONE, HEIGHT) {
            val chosen = mutableListOf<String>()
            setContent {
                RuiTheme {
                    AppShell(
                        sidebar = {
                            SidebarGroup("Main") {
                                SidebarItem("Home", RuiIcons.Square, { chosen += "Home" }, tab = true)
                                SidebarItem("Reports", RuiIcons.List, { chosen += "Reports" })
                            }
                        },
                    ) {}
                }
            }
            waitForIdle()
            onNodeWithContentDescription("Menu").assertDoesNotExist()
            onNodeWithText("Reports").assertDoesNotExist()
            onNodeWithText("Home").performClick()
            onNodeWithText("More").performClick()
            onNodeWithText("Reports").performClick()
            assertEquals(listOf("Home", "Reports"), chosen)
        }

    @Test
    fun theSendKeyOfASoftKeyboardRunsACommand() =
        runDesktopComposeUiTest(PHONE, HEIGHT) {
            val sent = mutableListOf<String>()
            setContent { RuiTheme { Terminal(LogBuffer(), "Console", { sent += it }) } }
            val prompt =
                onNode(
                    hasSetTextAction() and
                        androidx.compose.ui.test
                            .hasImeAction(androidx.compose.ui.text.input.ImeAction.Send),
                )
            prompt.performTextInput("status")
            prompt.performImeAction()
            waitForIdle()
            assertEquals(listOf("status"), sent)
        }
}
