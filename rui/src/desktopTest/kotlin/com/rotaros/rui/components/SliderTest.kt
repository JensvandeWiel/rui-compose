package com.rotaros.rui.components

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.test.swipe
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class SliderTest {
    @Test
    fun keysMoveByStepsAndToTheEnds() =
        runComposeUiTest {
            var value by mutableStateOf(0.0)
            var finished = 0
            setContent {
                RuiTheme {
                    Slider(value, { value = it }, "Rate", max = 1.0, step = 0.1, onValueChangeFinished = { finished++ })
                }
            }
            val slider = onNodeWithContentDescription("Rate")
            slider.requestFocus()
            slider.performKeyInput { repeat(3) { pressKey(Key.DirectionRight) } }
            assertEquals(0.3, value)
            assertEquals(3, finished)
            slider.performKeyInput { pressKey(Key.MoveEnd) }
            assertEquals(1.0, value)
            slider.performKeyInput { pressKey(Key.PageDown) }
            assertEquals(0.0, value)
        }

    @Test
    fun aTapAndADragPickAValue() =
        runComposeUiTest {
            var value by mutableStateOf(0.0)
            setContent { RuiTheme { Slider(value, { value = it }, "Rate", Modifier.width(rem(20f))) } }
            val slider = onNodeWithContentDescription("Rate")
            slider.performTouchInput { click(center) }
            assertEquals(50.0, value)
            slider.performTouchInput { swipe(center, centerRight) }
            assertEquals(100.0, value)
        }

    @Test
    fun aDisabledSliderStays() =
        runComposeUiTest {
            var value by mutableStateOf(20.0)
            setContent { RuiTheme { Slider(value, { value = it }, "Rate", enabled = false) } }
            val slider = onNodeWithContentDescription("Rate")
            slider.performTouchInput { click(center) }
            slider.performSemanticsAction(SemanticsActions.SetProgress) { it(80f) }
            assertEquals(20.0, value)
        }
}
