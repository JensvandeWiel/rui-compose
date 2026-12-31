package com.rotaros.rui.components

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.runComposeUiTest
import com.rotaros.rui.theme.RuiTheme
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class NotificationTest {
    private class Sent : Notifications {
        override var away by mutableStateOf(false)
        val titles = mutableListOf<String>()

        override fun notify(
            title: String,
            message: String?,
            tone: Tone,
        ) {
            titles += title
        }
    }

    @Test
    fun aMessageWhileAwayIsSentAndWaits() =
        runComposeUiTest {
            val sent = Sent()
            val toaster = ToasterState()
            setContent {
                RuiTheme { CompositionLocalProvider(LocalNotifications provides sent) { Toaster(toaster) } }
            }
            waitForIdle()
            toaster.show("Seen")
            sent.away = true
            toaster.show("Missed")
            mainClock.advanceTimeBy(60_000)
            assertEquals(listOf("Missed"), sent.titles)
            onNodeWithText("Missed").assertIsDisplayed()
        }
}
