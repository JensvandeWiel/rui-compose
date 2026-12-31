package com.rotaros.rui.components

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.height
import com.rotaros.rui.table.TableData
import com.rotaros.rui.table.TableQuery
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.lightColors
import com.rotaros.rui.theme.oklch
import com.rotaros.rui.theme.rem
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

private val columns = listOf(Column<Int>("n", "Number", { "Row $it" }))

@OptIn(ExperimentalTestApi::class)
class AppOptionsTest {
    @Test
    fun aShellThatDoesNotScrollBoundsALazyList() =
        runComposeUiTest {
            setContent {
                RuiTheme {
                    AppShell(scroll = false) {
                        LazyColumn(Modifier.fillMaxSize().testTag("list")) { items(500) { Text("Line $it") } }
                    }
                }
            }
            assertTrue(onNodeWithTag("list").getUnclippedBoundsInRoot().height.value > 0)
            onAllNodesWithText("Line 499").assertCountEquals(0)
        }

    @Test
    fun aTableWithAHeightComposesOnlyTheRowsInView() =
        runComposeUiTest {
            setContent {
                RuiTheme {
                    DataTable(
                        TableData((1..500).toList()),
                        columns,
                        key = { it },
                        label = "Numbers",
                        query = TableQuery(),
                        onQueryChange = {},
                        modifier = Modifier.width(rem(60f)),
                        maxHeight = rem(15f),
                    )
                }
            }
            onNodeWithText("Row 1").assertExists()
            onAllNodesWithText("Row 500").assertCountEquals(0)
        }

    @Test
    fun aMarkedRowSaysItsTone() =
        runComposeUiTest {
            setContent {
                RuiTheme {
                    DataTable(
                        listOf(1, 2),
                        columns,
                        key = { it },
                        label = "Numbers",
                        modifier = Modifier.width(rem(60f)),
                        rowTone = { if (it == 2) Tone.Error else null },
                    )
                }
            }
            onNode(hasContentDescription("Error"), useUnmergedTree = true).assertExists()
        }

    @Test
    fun aCodeEditorTakesTheHeightOfItsModifier() =
        runComposeUiTest {
            var expected = Dp.Unspecified
            setContent {
                RuiTheme {
                    expected = rem(30f)
                    CodeEditor("a=1", {}, "Game.ini", Modifier.width(rem(30f)).height(rem(30f)).testTag("editor"))
                }
            }
            onNodeWithTag("editor").assertHeightIsEqualTo(expected)
        }

    @Test
    fun aSliderHasItsEndBesideTheTrack() =
        runComposeUiTest {
            setContent {
                RuiTheme { Slider(1.0, {}, "Rate", Modifier.width(rem(30f)), end = { Text("End") }) }
            }
            val track = onNodeWithContentDescription("Rate").getUnclippedBoundsInRoot()
            val end = onNodeWithText("End").getUnclippedBoundsInRoot()
            assertTrue(end.left >= track.right)
            assertTrue(end.top >= track.top && end.bottom <= track.bottom)
        }

    @Test
    fun anAccentGetsAForegroundThatCanBeRead() {
        assertEquals(oklch(0f, 0f, 0f), lightColors().withAccent(oklch(0.9f, 0.1f, 90f)).accentForeground)
        assertEquals(oklch(1f, 0f, 0f), lightColors().withAccent(oklch(0.3f, 0.1f, 260f)).accentForeground)
    }
}
