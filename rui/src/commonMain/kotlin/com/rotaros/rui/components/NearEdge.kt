package com.rotaros.rui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import com.rotaros.rui.theme.rem

/** How close to its edge the pointer brings a scrollbar into view. */
private const val NEAR = 2f

/** Whether the pointer is by the edge a scrollbar sits on: the right, or the bottom for a sideways one. */
internal class NearEdge {
    var right by mutableStateOf(false)
    var bottom by mutableStateOf(false)
}

@Composable
internal fun Modifier.nearEdge(near: NearEdge): Modifier {
    val reach = rem(NEAR)
    return pointerInput(near, reach) {
        awaitPointerEventScope {
            while (true) {
                // Watched on the way down, and left for the content to use.
                val event = awaitPointerEvent(PointerEventPass.Initial)
                val position = event.changes.firstOrNull()?.position ?: continue
                val inside = event.type != PointerEventType.Exit
                near.right = inside && size.width - position.x <= reach.toPx()
                near.bottom = inside && size.height - position.y <= reach.toPx()
            }
        }
    }
}
