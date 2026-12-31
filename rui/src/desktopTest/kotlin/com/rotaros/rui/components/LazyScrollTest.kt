package com.rotaros.rui.components

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.test.swipe
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.ScrollbarVisibility
import com.rotaros.rui.theme.rem
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class LazyScrollTest {
    private fun ComposeUiTest.list(
        state: LazyListState,
        rows: Int,
        reverse: Boolean = false,
    ) = setContent {
        RuiTheme(scrollbars = ScrollbarVisibility.Always) {
            ScrollArea(state, Modifier.width(rem(20f)).height(rem(10f))) {
                LazyColumn(state = state, reverseLayout = reverse) { items(rows) { Text("Row $it") } }
            }
        }
    }

    @Test
    fun aListThatFitsHasNoScrollbar() =
        runComposeUiTest {
            list(LazyListState(), 3)
            onAllNodesWithTag(SCROLLBAR_SHOWN).assertCountEquals(0)
        }

    @Test
    fun draggingTheThumbOfALongListReachesTheEnd() =
        runComposeUiTest {
            val state = LazyListState()
            list(state, 1000)
            onNodeWithTag(SCROLLBAR_SHOWN).performTouchInput {
                swipe(Offset(centerX, 4f), Offset(centerX, height * 2f))
            }
            waitForIdle()
            assertFalse(state.canScrollForward)
        }

    @Test
    fun aReversedListHasItsThumbAtTheBottom() =
        runComposeUiTest {
            val state = LazyListState()
            list(state, 1000, reverse = true)
            onNodeWithTag(SCROLLBAR_SHOWN).performTouchInput {
                swipe(Offset(centerX, height - 4f), Offset(centerX, -height.toFloat()))
            }
            waitForIdle()
            assertTrue(state.firstVisibleItemIndex > 900)
        }
}
