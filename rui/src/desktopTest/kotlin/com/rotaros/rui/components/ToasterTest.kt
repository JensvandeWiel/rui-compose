package com.rotaros.rui.components

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.runComposeUiTest
import com.rotaros.rui.theme.RuiTheme
import kotlin.test.Test
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class ToasterTest {
    @Test
    fun manyToastsStackBehindTheNewest() =
        runComposeUiTest {
            val toaster = ToasterState()
            setContent { RuiTheme { Toaster(toaster) } }
            (1..4).forEach { toaster.show("Message $it", tone = Tone.Error) }
            waitForIdle()
            val newest = onNodeWithText("Message 4").assertIsDisplayed().fetchSemanticsNode()
            val older = onNodeWithText("Message 3").fetchSemanticsNode()
            // Only an edge of it shows above the newest.
            assertTrue(newest.positionInRoot.y - older.positionInRoot.y < newest.size.height)
        }
}
