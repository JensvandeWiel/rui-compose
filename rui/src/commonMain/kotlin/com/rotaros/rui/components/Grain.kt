package com.rotaros.rui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.TileMode
import com.rotaros.rui.theme.oklch
import kotlin.random.Random

private const val TILE = 128
private const val SPREAD = 0.3f
private const val STRENGTH = 0.26f

internal fun noise(): ImageBitmap {
    val bitmap = ImageBitmap(TILE, TILE)
    val canvas = Canvas(bitmap)
    val paint = Paint()
    // A fixed seed, so it looks the same on every run.
    val random = Random(TILE)
    for (x in 0 until TILE) {
        for (y in 0 until TILE) {
            // Around middle grey, which an overlay leaves as it was.
            paint.color = oklch(0.6f + (random.nextFloat() - random.nextFloat()) * SPREAD, 0f, 0f)
            canvas.drawRect(x.toFloat(), y.toFloat(), x + 1f, y + 1f, paint)
        }
    }
    return bitmap
}

/** A fine grain over a gradient, which hides its bands. */
@Composable
internal fun Modifier.grain(): Modifier {
    val brush = remember { ShaderBrush(ImageShader(noise(), TileMode.Repeated, TileMode.Repeated)) }
    return drawWithContent {
        drawContent()
        drawRect(brush, alpha = STRENGTH, blendMode = BlendMode.Overlay)
    }
}
