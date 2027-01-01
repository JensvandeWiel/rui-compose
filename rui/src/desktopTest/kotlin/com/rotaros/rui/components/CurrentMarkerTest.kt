package com.rotaros.rui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.runComposeUiTest
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem
import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlin.test.assertNull

@OptIn(ExperimentalTestApi::class)
class CurrentMarkerTest {
    @Test
    fun theBarGoesWhenNoItemIsCurrent() =
        runComposeUiTest {
            var current by mutableStateOf(true)
            var shown by mutableStateOf(true)
            var marker: Marker? = null
            setContent {
                RuiTheme {
                    MarkedItems(collapsed = false) {
                        marker = LocalMarker.current
                        if (shown) Box(Modifier.size(rem(2f)).marked(current))
                    }
                }
            }
            waitForIdle()
            assertNotNull(marker?.place)

            current = false
            waitForIdle()
            assertNull(marker?.place)

            current = true
            waitForIdle()
            assertNotNull(marker?.place)

            shown = false
            waitForIdle()
            assertNull(marker?.place)
        }
}
