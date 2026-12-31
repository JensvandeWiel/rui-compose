package com.rotaros.rui.components

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.focusable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Density
import com.rotaros.rui.foundation.LocalFocusVisibility
import com.rotaros.rui.foundation.focusRing
import com.rotaros.rui.theme.Radius
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.ScrollbarVisibility
import com.rotaros.rui.theme.rem
import kotlinx.coroutines.launch

public enum class ScrollOrientation { Vertical, Horizontal, Both }

/**
 * Scrolls what does not fit, with a thin bar over it; [scrollbar] says when the bar shows. `fade` also fades the edges
 * that hide something. With a [label] it takes keyboard focus and the arrow keys scroll it.
 */
@Composable
public fun ScrollArea(
    modifier: Modifier = Modifier,
    orientation: ScrollOrientation = ScrollOrientation.Vertical,
    label: String? = null,
    fade: Boolean = true,
    scrollbar: ScrollbarVisibility = RuiTheme.scrollbars,
    vertical: ScrollState = rememberScrollState(),
    horizontal: ScrollState = rememberScrollState(),
    content: @Composable BoxScope.() -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    val scope = rememberCoroutineScope()
    val step = with(LocalDensity.current) { step() }
    val upright = orientation != ScrollOrientation.Horizontal
    val sideways = orientation != ScrollOrientation.Vertical
    val keyboard =
        if (label == null) {
            Modifier
        } else {
            Modifier
                .semantics { contentDescription = label }
                .onKeyEvent {
                    val (state, distance) = scrollFor(it, step, vertical, horizontal) ?: return@onKeyEvent false
                    scope.launch { state.scrollTo(state.value + distance) }
                    true
                }.focusRing(source, Radius.sm, inset = true)
                .focusable(interactionSource = source)
        }
    val near = remember { NearEdge() }
    val focused by source.collectIsFocusedAsState()
    val always = scrollbar == ScrollbarVisibility.Always
    val kept = always || focused && LocalFocusVisibility.current.keyboard
    Box(modifier.then(keyboard).nearEdge(near), propagateMinConstraints = true) {
        // Outside the scrolling, so the fade stays at the edges of what is in view.
        var scrolling: Modifier = Modifier
        if (fade && upright) scrolling = scrolling.edgeFade(vertical, Orientation.Vertical)
        if (fade && sideways) scrolling = scrolling.edgeFade(horizontal, Orientation.Horizontal)
        if (upright) scrolling = scrolling.boundHeight().verticalScroll(vertical)
        if (sideways) scrolling = scrolling.horizontalScroll(horizontal)
        Box(scrolling, propagateMinConstraints = true, content = content)
        if (upright) {
            val shown = kept || near.right
            Scrollbar(vertical, Orientation.Vertical, shown, Modifier.matchParentSize())
        }
        if (sideways) {
            val shown = kept || near.bottom
            Scrollbar(horizontal, Orientation.Horizontal, shown, Modifier.matchParentSize())
        }
    }
}

// A scroll modifier throws without a height limit, such as inside a page that scrolls. Then it grows to fit.
private fun Modifier.boundHeight(): Modifier =
    layout { measurable, constraints ->
        val bounded =
            if (constraints.hasBoundedHeight) {
                constraints
            } else {
                val height = measurable.maxIntrinsicHeight(constraints.maxWidth)
                constraints.copy(maxHeight = height.coerceAtLeast(constraints.minHeight))
            }
        val placeable = measurable.measure(bounded)
        layout(placeable.width, placeable.height) { placeable.place(0, 0) }
    }

private fun Density.step(): Int = (fontScale * density * STEP).toInt()

private const val STEP = 48

private fun scrollFor(
    event: KeyEvent,
    step: Int,
    vertical: ScrollState,
    horizontal: ScrollState,
): Pair<ScrollState, Int>? {
    if (event.type != KeyEventType.KeyDown) return null
    val result =
        when (event.key) {
            Key.DirectionDown -> vertical to step
            Key.DirectionUp -> vertical to -step
            Key.PageDown -> vertical to vertical.viewportSize
            Key.PageUp -> vertical to -vertical.viewportSize
            Key.DirectionRight -> horizontal to step
            Key.DirectionLeft -> horizontal to -step
            else -> return null
        }
    return result.takeIf { it.first.maxValue > 0 }
}
