package com.rotaros.rui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asSkiaBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import com.rotaros.rui.theme.rem
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Image
import platform.Foundation.NSData
import platform.Foundation.create
import platform.UIKit.UIImage
import platform.UIKit.UIImageRenderingMode

private const val ICON = 1.5f

/** An icon of rui as an image that UIKit tints itself. */
@OptIn(ExperimentalForeignApi::class, kotlinx.cinterop.BetaInteropApi::class)
@Composable
internal fun rememberTabImage(icon: ImageVector): UIImage? {
    val density = LocalDensity.current
    val direction = LocalLayoutDirection.current
    val painter = rememberVectorPainter(icon)
    val pixels = with(density) { rem(ICON).roundToPx() }
    return remember(icon, pixels) {
        val bitmap = ImageBitmap(pixels, pixels)
        val size = Size(pixels.toFloat(), pixels.toFloat())
        CanvasDrawScope().draw(density, direction, Canvas(bitmap), size) { with(painter) { draw(size) } }
        val png = Image.makeFromBitmap(bitmap.asSkiaBitmap()).encodeToData(EncodedImageFormat.PNG)?.bytes
        png?.usePinned { pinned ->
            val data = NSData.create(bytes = pinned.addressOf(0), length = png.size.toULong())
            UIImage
                .imageWithData(data, scale = density.density.toDouble())
                ?.imageWithRenderingMode(UIImageRenderingMode.UIImageRenderingModeAlwaysTemplate)
        }
    }
}
