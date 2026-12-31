package com.rotaros.rui.components

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.runComposeUiTest
import com.rotaros.rui.table.ColumnFilter
import com.rotaros.rui.table.TableData
import com.rotaros.rui.table.TableQuery
import com.rotaros.rui.theme.RuiTheme
import kotlin.test.Test
import kotlin.test.assertEquals

private val names = listOf("Ada", "Grace", "Linus")
private val columns =
    listOf<Column<String>>(Column("name", "Name", { it }, sortBy = { it }, filter = ColumnFilter.Text()))

@OptIn(ExperimentalTestApi::class)
class DataTableTest {
    @Test
    fun typingInAFilterNarrowsTheRows() =
        runComposeUiTest {
            val state = TableState<String>()
            setContent { RuiTheme { DataTable(names, columns, { it }, "Members", state = state) } }
            onNode(hasSetTextAction()).performTextInput("gr")
            waitForIdle()
            assertEquals(
                "gr",
                state.query.filters["name"]?.let { (it as com.rotaros.rui.table.FilterValue.Text).value },
            )
            onAllNodesWithText("Ada").assertCountEquals(0)
            onNodeWithText("Grace").assertExists()
        }

    @Test
    fun theHeaderTicksOnlyThePageThatShows() =
        runComposeUiTest {
            val state = TableState<String>()
            setContent {
                RuiTheme {
                    DataTable(
                        names,
                        columns,
                        { it },
                        "Members",
                        pageSize = 2,
                        state = state,
                        selectable = true,
                    )
                }
            }
            // The page size of the overload counts only for the state it makes itself.
            state.query = TableQuery(pageSize = 2)
            waitForIdle()
            onNodeWithContentDescription("Select all").performClick()
            waitForIdle()
            assertEquals(setOf("Ada", "Grace"), state.selected)
        }

    @Test
    fun aFailedLoadOffersARetry() =
        runComposeUiTest {
            var retries = 0
            setContent {
                RuiTheme {
                    DataTable(
                        TableData(emptyList<String>(), error = IllegalStateException()),
                        columns,
                        { it },
                        "Members",
                        TableQuery(),
                        {},
                        onRetry = { retries++ },
                    )
                }
            }
            onNodeWithText("Try again").performClick()
            assertEquals(1, retries)
        }
}
