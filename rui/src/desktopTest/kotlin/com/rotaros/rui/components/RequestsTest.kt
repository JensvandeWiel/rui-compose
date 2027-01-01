package com.rotaros.rui.components

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.text.AnnotatedString
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class RequestsTest {
    @Test
    fun theMarkStartsAtTheChosenItemAndSlidesOnlyToAnother() =
        runComposeUiTest {
            var chosen by mutableStateOf(2)
            var target by mutableStateOf<Float?>(null)
            var shown = 0f
            setContent { RuiTheme { shown = slid(chosen, target) } }
            mainClock.autoAdvance = false
            target = 200f
            mainClock.advanceTimeByFrame()
            assertEquals(200f, shown)

            chosen = 0
            target = 0f
            mainClock.advanceTimeBy(48)
            check(shown > 0f && shown < 200f) { "not sliding: $shown" }
            mainClock.autoAdvance = true
            waitForIdle()
            assertEquals(0f, shown)
        }

    @Test
    fun theButtonsOfATallDialogStayInView() =
        runComposeUiTest {
            setContent {
                RuiTheme {
                    Dialog(true, {}, "Long", actions = { Button("Save", {}) }, height = rem(20f)) {
                        repeat(40) { Text("Line $it") }
                    }
                }
            }
            onNodeWithText("Save").assertIsDisplayed()
        }

    @Test
    fun aTableShowsItsRowsOrThatThereAreNone() =
        runComposeUiTest {
            var rows by mutableStateOf(emptyList<String>())
            setContent {
                RuiTheme {
                    Table("Resources", listOf(TableColumn("Name"))) {
                        rows.forEach { TableRow { TableCell { Text(it) } } }
                    }
                }
            }
            onNodeWithText("No results").assertIsDisplayed()
            rows = listOf("Wood")
            onNodeWithText("Wood").assertIsDisplayed()
            onNodeWithText("No results").assertIsNotDisplayed()
        }

    @Test
    fun aStepTitleIsOnTheMiddleOfItsCircle() =
        runComposeUiTest {
            setContent { RuiTheme { Stepper(listOf(Step("Details"), Step("Payment", "By card")), 1, "Order") } }
            // The circle is 28 high and stands at the top, so its middle is at 14.
            for (title in listOf("Details", "Payment")) {
                val bounds = onNodeWithText(title, useUnmergedTree = true).getUnclippedBoundsInRoot()
                assertEquals(14f, (bounds.top + bounds.bottom).value / 2, 1f)
            }
        }

    @Test
    fun aSliderCanLeaveItsValueOut() =
        runComposeUiTest {
            setContent { RuiTheme { Slider(40.0, {}, "Rate", showValue = false) } }
            onNodeWithText("40").assertDoesNotExist()
            onNodeWithContentDescription("Rate").assertExists()
        }

    @Test
    fun aSecretIsShownAsDots() =
        runComposeUiTest {
            setContent { RuiTheme { Input("hunter2", {}, "Password", secret = true) } }
            onNodeWithContentDescription("Password")
                .assert(
                    SemanticsMatcher.expectValue(SemanticsProperties.EditableText, AnnotatedString("\u2022".repeat(7))),
                )
        }
}
