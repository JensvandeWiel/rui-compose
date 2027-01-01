package com.rotaros.rui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.LayoutDirection
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem

/** Where the current item is among its siblings. */
internal class Marker {
    private var container: LayoutCoordinates? = null
    private var item: LayoutCoordinates? = null
    private var owner: Any? = null

    /** The top and height of the current item in the container, or null without one. */
    var place by mutableStateOf<Offset?>(null)
        private set

    /** Counts the items that became current, so that a move to one can be told from the list moving. */
    var changes by mutableStateOf(0)
        private set

    /** Where the bar was last drawn, and where it started its slide from. */
    var drawn: Offset? = null
    var from: Offset? = null
        private set

    fun container(coordinates: LayoutCoordinates) {
        container = coordinates
        measure()
    }

    // Called again whenever the item moves, with the same coordinates.
    fun current(
        by: Any,
        coordinates: LayoutCoordinates,
        changed: Boolean,
    ) {
        owner = by
        item = coordinates
        if (changed) {
            from = drawn
            changes++
        }
        measure()
    }

    /** Takes the bar away, unless another item has become current in the meantime. */
    fun leave(by: Any) {
        if (owner !== by) return
        owner = null
        item = null
        place = null
    }

    private fun measure() {
        val outer = container?.takeIf { it.isAttached } ?: return
        val inner = item?.takeIf { it.isAttached } ?: return
        place = Offset(outer.localPositionOf(inner, Offset.Zero).y, inner.size.height.toFloat())
    }
}

internal val LocalMarker = compositionLocalOf<Marker?> { null }

/** Makes this the item the marker stands at. */
@Composable
internal fun Modifier.marked(current: Boolean): Modifier {
    val marker = LocalMarker.current
    if (!current || marker == null) return this
    val fresh = remember(marker) { booleanArrayOf(true) }
    DisposableEffect(marker) { onDispose { marker.leave(fresh) } }
    return onGloballyPositioned {
        marker.current(fresh, it, fresh[0])
        fresh[0] = false
    }
}

/** Draws the bar of the current page over [content], and slides it to the next one. */
@Composable
internal fun MarkedItems(
    collapsed: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val marker = remember { Marker() }
    // How far the slide to the current item is. Only that slides: when the list moves, the bar goes along at once.
    val slide = remember { Animatable(1f) }
    var sliding by remember { mutableStateOf(0) }
    val spec = RuiTheme.motion.spec<Float>()
    LaunchedEffect(marker.changes) {
        slide.snapTo(0f)
        sliding = marker.changes
        slide.animateTo(1f, spec)
    }
    val color = RuiTheme.colors.accent
    val thick = rem(0.1875f)
    val long = rem(1f)
    // Collapsed it stands against the edge of the sidebar.
    val inset = rem(if (collapsed) 0f else 0.25f)
    val padding = rem(0.75f)
    Box(
        modifier
            .onGloballyPositioned { marker.container(it) }
            .drawWithContent {
                drawContent()
                val place = marker.place
                if (place == null) {
                    // A bar that comes back appears in place, without a slide from where it was.
                    marker.drawn = null
                    return@drawWithContent
                }
                // Until the slide has started, the bar stays where it was.
                val done = if (sliding == marker.changes) slide.value else 0f
                val shown = lerp(marker.from ?: place, place, done)
                marker.drawn = shown
                val width = thick.toPx()
                val start = if (collapsed) 0f else padding.toPx() + inset.toPx()
                val x = if (layoutDirection == LayoutDirection.Ltr) start else size.width - start - width
                val y = shown.x + (shown.y - long.toPx()) / 2
                drawRoundRect(color, Offset(x, y), Size(width, long.toPx()), CornerRadius(width))
            },
    ) {
        CompositionLocalProvider(LocalMarker provides marker, content = content)
    }
}
