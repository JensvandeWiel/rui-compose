package com.rotaros.rui.components

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.runComposeUiTest
import com.rotaros.rui.syntax.Diagnostic
import com.rotaros.rui.syntax.IniGrammar
import com.rotaros.rui.terminal.LogBuffer
import com.rotaros.rui.theme.RuiTheme
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class LogTest {
    private fun filled(lines: Int) = LogBuffer().apply { append((1..lines).map { "Tick $it" }.joinToString("\n")) }

    @Test
    fun followsTheNewestLineAndPagesCountFromIt() =
        runComposeUiTest {
            val buffer = filled(230)
            setContent { RuiTheme { LogView(buffer, "Log", pagination = true, pageSize = 50) } }
            onNodeWithText("Tick 230").assertIsDisplayed()
            onNodeWithText("230 lines").assertIsDisplayed()
            onNodeWithContentDescription("First page").performClick()
            onNodeWithText("Tick 1").assertIsDisplayed()
            onNodeWithContentDescription("Last page").performClick()
            onNodeWithText("Tick 230").assertIsDisplayed()
        }

    @Test
    fun aTerminalRunsWhatIsTyped() =
        runComposeUiTest {
            val sent = mutableListOf<String>()
            val buffer = LogBuffer()
            setContent { RuiTheme { Terminal(buffer, "Console", { sent += it }) } }
            onNodeWithContentDescription("Console, Command").performTextInput("SaveWorld")
            onNodeWithContentDescription("Console, Command").performKeyInput { pressKey(Key.Enter) }
            waitForIdle()
            assertEquals(listOf("SaveWorld"), sent)
        }

    @Test
    fun theProblemsOfAnEditorFold() =
        runComposeUiTest {
            setContent {
                RuiTheme {
                    CodeEditor(
                        "a=1",
                        {},
                        "Game.ini",
                        grammar = IniGrammar,
                        diagnostics = listOf(Diagnostic(1, "Wrong")),
                    )
                }
            }
            onNodeWithContentDescription("Error, Line 1: Wrong").assertIsDisplayed()
            onNodeWithText("1 problem").performClick()
            onNodeWithContentDescription("Error, Line 1: Wrong").assertDoesNotExist()
        }

    @Test
    fun anEditorShowsAndRevertsItsChanges() =
        runComposeUiTest {
            var text by mutableStateOf("a=2")
            setContent {
                RuiTheme { CodeEditor(text, { text = it }, "Game.ini", compareTo = "a=1", showChanges = true) }
            }
            onNodeWithContentDescription("Removed: a=1").assertIsDisplayed()
            onNodeWithText("Revert").performClick()
            waitForIdle()
            assertEquals("a=1", text)
        }
}
