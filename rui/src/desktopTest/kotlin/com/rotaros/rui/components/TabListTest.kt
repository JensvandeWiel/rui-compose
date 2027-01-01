package com.rotaros.rui.components

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.runComposeUiTest
import com.rotaros.rui.theme.RuiTheme
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class TabListTest {
    @Test
    fun arrowKeysCrossFromOneGroupToTheNext() =
        runComposeUiTest {
            var value by mutableStateOf("profile")
            val tabs =
                listOf(
                    Option("profile", "Profile", group = "Account"),
                    Option("billing", "Billing", group = "Workspace"),
                )
            setContent { RuiTheme { TabList(tabs, value, { value = it }, orientation = Orientation.Vertical) } }
            onNodeWithText("WORKSPACE").assertExists()
            val first = onNodeWithText("Profile")
            first.requestFocus()
            first.performKeyInput { pressKey(Key.DirectionDown) }
            assertEquals("billing", value)
        }
}
