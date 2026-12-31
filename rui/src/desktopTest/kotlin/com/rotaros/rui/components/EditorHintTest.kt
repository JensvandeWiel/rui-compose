package com.rotaros.rui.components

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.runComposeUiTest
import com.rotaros.rui.syntax.Diagnostic
import com.rotaros.rui.theme.RuiTheme
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class EditorHintTest {
    @Test
    fun aProblemUnderThePointerSaysWhatIsWrong() =
        runComposeUiTest {
            setContent {
                RuiTheme {
                    CodeEditor("WrongValue", {}, "Game.ini", diagnostics = listOf(Diagnostic(1, "Not a number")))
                }
            }
            onNodeWithText("Error: Not a number").assertDoesNotExist()
            // Inside the first word, past the room around the text.
            onNodeWithContentDescription("Game.ini").performMouseInput { moveTo(topLeft.copy(x = 20f, y = 8f)) }
            onNodeWithText("Error: Not a number").assertIsDisplayed()
        }
}
