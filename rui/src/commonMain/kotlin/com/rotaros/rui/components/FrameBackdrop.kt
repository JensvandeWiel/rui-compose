package com.rotaros.rui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.toSize
import com.rotaros.rui.theme.oklch
import com.rotaros.rui.theme.shiftHue
import com.rotaros.rui.theme.toOklch
import kotlin.math.ceil

private const val GLOW_LIGHTNESS = 0.65f
private const val GLOW_SHARE = 0.24f
private const val GRAIN_OPACITY = 0.26f
private const val FADED = 0.72f
private const val HUE_SHIFT = 80f
private const val STEP = 256

/** A soft light in a corner: an ellipse with radii as shares of the frame. */
private class Glow(
    val color: Color,
    val width: Float,
    val height: Float,
    val right: Boolean,
)

/** The background of an app frame: two glows, top right and bottom left, with a grain in them. Decoration only. */
@Composable
internal fun Modifier.frameBackdrop(
    background: Color,
    accent: Color,
    hueShift: Boolean,
): Modifier {
    val grain = remember { ShaderBrush(ImageShader(noise(), TileMode.Repeated, TileMode.Repeated)) }
    val (_, chroma, hue) = accent.toOklch()
    val top = oklch(GLOW_LIGHTNESS, chroma, hue)
    val bottom = if (hueShift) top.shiftHue(HUE_SHIFT) else top
    // The one drawn last lies on top.
    val glows = listOf(Glow(bottom, 0.5f, 0.55f, right = false), Glow(top, 0.55f, 0.45f, right = true))
    // Blending it anew takes tens of milliseconds without a GPU, so it is kept, and drawn a step larger than the
    // frame: while a window is resized it is only stretched.
    val kept = remember(background, accent, hueShift) { Kept() }
    return drawWithCache {
        val drawn = IntSize(step(size.width), step(size.height))
        val bitmap =
            kept.bitmap?.takeIf { it.width == drawn.width && it.height == drawn.height }
                ?: ImageBitmap(drawn.width, drawn.height).also {
                    CanvasDrawScope().draw(this, layoutDirection, Canvas(it), drawn.toSize()) {
                        // The overlay of the grain needs the page under it.
                        drawRect(background)
                        drawGlows(glows, grain)
                    }
                    kept.bitmap = it
                }
        val shown = IntSize(ceil(size.width).toInt(), ceil(size.height).toInt())
        onDrawBehind { drawImage(bitmap, dstSize = shown) }
    }
}

private class Kept {
    var bitmap: ImageBitmap? = null
}

private fun step(length: Float): Int = ceil(length / STEP).toInt().coerceAtLeast(1) * STEP

private fun DrawScope.drawGlows(
    glows: List<Glow>,
    grain: Brush,
) {
    for (glow in glows) light(glow, glow.color.copy(alpha = GLOW_SHARE))
    for (glow in glows) {
        drawIntoCanvas { canvas ->
            val overlay = Paint().apply { blendMode = BlendMode.Overlay }
            canvas.saveLayer(Rect(Offset.Zero, size), overlay)
            drawRect(grain, alpha = GRAIN_OPACITY)
            light(glow, glow.color, BlendMode.DstIn)
            canvas.restore()
        }
    }
}

private fun DrawScope.light(
    glow: Glow,
    color: Color,
    blendMode: BlendMode = BlendMode.SrcOver,
) {
    val radius = size.width * glow.width
    val center = Offset(if (glow.right) size.width else 0f, if (glow.right) 0f else size.height)
    val squash = size.height * glow.height / radius
    val brush = Brush.radialGradient(0f to color, FADED to color.copy(alpha = 0f), center = center, radius = radius)
    scale(1f, squash, center) {
        // Covers the whole frame once scaled, so the mask also clears what is outside the light.
        val height = size.height / squash
        val top = center.y - if (glow.right) 0f else height
        drawRect(brush, Offset(0f, top), size.copy(height = height), blendMode = blendMode)
    }
}
