package com.rotaros.rui.gallery

import androidx.compose.runtime.Composable
import java.awt.Color
import java.awt.Font
import java.awt.RenderingHints
import java.awt.image.BufferedImage
import java.io.File
import javax.imageio.ImageIO
import kotlin.math.abs
import kotlin.math.max

/** A React story redrawn in Compose, under the name it has in `scripts/parity.json`. */
class Scene(
    val name: String,
    val width: Int = 640,
    val height: Int = 560,
    val content: @Composable () -> Unit,
)

/** A difference smaller than this per channel is antialiasing or colour rounding. */
private const val TOLERANCE = 24
private const val GAP = 16
private const val TITLE = 24

private fun channel(
    a: Int,
    b: Int,
    shift: Int,
) = abs((a shr shift and 0xff) - (b shr shift and 0xff))

private fun differs(
    a: Int,
    b: Int,
) = max(channel(a, b, 16), max(channel(a, b, 8), channel(a, b, 0))) > TOLERANCE

/**
 * Writes React, Compose and where they differ side by side to [out], and returns the share of pixels that do.
 */
fun parity(
    react: File,
    compose: ByteArray,
    out: File,
): Double {
    val expected = ImageIO.read(react)
    val actual = ImageIO.read(compose.inputStream())
    val width = expected.width
    val height = expected.height
    val marked = BufferedImage(width, height, BufferedImage.TYPE_INT_RGB)
    var changed = 0
    for (y in 0 until height) {
        for (x in 0 until width) {
            val a = expected.getRGB(x, y)
            val wrong = differs(a, actual.getRGB(x, y))
            if (wrong) changed++
            marked.setRGB(x, y, if (wrong) Color.MAGENTA.rgb else a and 0x7f7f7f)
        }
    }
    val sheet = BufferedImage(width * 3 + GAP * 2, height + TITLE, BufferedImage.TYPE_INT_RGB)
    val graphics = sheet.createGraphics()
    graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON)
    graphics.color = Color.WHITE
    graphics.fillRect(0, 0, sheet.width, sheet.height)
    graphics.color = Color.BLACK
    graphics.font = Font(Font.SANS_SERIF, Font.BOLD, 14)
    listOf("React" to expected, "Compose" to actual, "Differs" to marked).forEachIndexed { index, (title, image) ->
        val left = index * (width + GAP)
        graphics.drawString(title, left + 4, TITLE - 7)
        graphics.drawImage(image, left, TITLE, null)
    }
    graphics.dispose()
    out.parentFile.mkdirs()
    ImageIO.write(sheet, "png", out)
    return changed.toDouble() / (width * height)
}
