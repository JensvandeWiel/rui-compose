package com.rotaros.rui.components

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.unit.height
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.ScrollbarVisibility
import com.rotaros.rui.theme.rem
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

private val views = listOf(Option("day", "Day"), Option("week", "Week"), Option("month", "Month"))

@OptIn(ExperimentalTestApi::class)
class BehaviourTest {
    @Test
    fun togglesSurvivePressesAtEveryWidth() =
        runComposeUiTest {
            var width by mutableStateOf(40f)
            var selected by mutableStateOf(setOf("week"))
            setContent {
                RuiTheme { ToggleGroup(views, selected, { selected = it }, "Views", Modifier.width(rem(width))) }
            }
            for (next in listOf(40f, 20f, 12f, 6f, 2f, 0f, 30f)) {
                width = next
                waitForIdle()
            }
            onNodeWithText("Day").performClick()
            waitForIdle()
            assertEquals(setOf("week", "day"), selected)
        }

    @Test
    fun theScrollbarShowsNearItsEdgeAndGoesAgain() =
        runComposeUiTest {
            setContent {
                RuiTheme {
                    ScrollArea(Modifier.width(rem(20f)).height(rem(10f)).testTag("area")) {
                        androidx.compose.foundation.layout.Column {
                            repeat(40) { Text("Line $it") }
                        }
                    }
                }
            }
            onAllNodesWithTag(SCROLLBAR_SHOWN).assertCountEquals(0)
            onNodeWithTag("area").performMouseInput { moveTo(Offset(width - 4f, height / 2f)) }
            onNodeWithTag(SCROLLBAR_SHOWN).assertExists()
            onNodeWithTag("area").performMouseInput { moveTo(Offset(10f, height / 2f)) }
            onAllNodesWithTag(SCROLLBAR_SHOWN).assertCountEquals(0)
        }

    @Test
    fun aScrollbarCanStay() =
        runComposeUiTest {
            setContent {
                RuiTheme(scrollbars = ScrollbarVisibility.Always) {
                    ScrollArea(Modifier.height(rem(5f))) {
                        androidx.compose.foundation.layout.Column {
                            repeat(40) { Text("Line $it") }
                        }
                    }
                }
            }
            onNodeWithTag(SCROLLBAR_SHOWN).assertExists()
        }

    @Test
    fun aTextareaIsDraggedNoFurtherThanItsLines() =
        runComposeUiTest {
            setContent {
                RuiTheme {
                    var text by remember { mutableStateOf("") }
                    Textarea(text, { text = it }, "Notes", Modifier.testTag("notes"), maxLines = 6)
                }
            }
            val before = onNodeWithTag("notes").getUnclippedBoundsInRoot().height
            onNodeWithTag(RESIZE_HANDLE).performTouchInput { swipeDown(startY = 0f, endY = 2000f) }
            waitForIdle()
            val after = onNodeWithTag("notes").getUnclippedBoundsInRoot().height
            // Three lines of 24 more.
            assertTrue(after > before && (after - before).value <= 73f, "$before to $after")
        }

    @Test
    fun aGhostAccordionOpens() =
        runComposeUiTest {
            var open by mutableStateOf(emptySet<String>())
            setContent {
                RuiTheme {
                    Accordion(
                        listOf(AccordionSection("a", "Shipping") { Text("Two days.") }),
                        open,
                        { open = it },
                        variant = AccordionVariant.Ghost,
                    )
                }
            }
            onNodeWithText("Shipping").performClick()
            onNodeWithText("Two days.").assertExists()
        }
}
