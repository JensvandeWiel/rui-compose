package com.rotaros.rui.gallery

import androidx.compose.runtime.Composable
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.unit.Density
import androidx.compose.ui.use
import org.jetbrains.skia.EncodedImageFormat
import java.io.ByteArrayInputStream
import java.io.File
import javax.imageio.ImageIO

private const val FRAME = 200_000_000L
private const val FRAMES = 6

/** One picture: what to draw, how large, and what to press first. */
class Shot(
    val name: String,
    val width: Int,
    val height: Int,
    val clicks: List<Offset> = emptyList(),
    val content: @Composable () -> Unit,
)

/** Draws [shot] off screen, without a window, at density 1 and at fixed frame times. */
fun render(shot: Shot): ByteArray =
    ImageComposeScene(shot.width, shot.height, Density(1f), content = shot.content).use { scene ->
        var time = 0L

        fun frames(): ByteArray {
            var picture = scene.render(time)
            repeat(FRAMES) {
                // Fonts load and effects start between frames.
                Thread.sleep(FRAME_PAUSE)
                time += FRAME
                picture = scene.render(time)
            }
            return checkNotNull(picture.encodeToData(EncodedImageFormat.PNG)).bytes
        }

        var picture = frames()
        for (click in shot.clicks) {
            scene.sendPointerEvent(PointerEventType.Move, click)
            scene.sendPointerEvent(PointerEventType.Press, click)
            scene.sendPointerEvent(PointerEventType.Release, click)
            // Away again, so no hover shows in the picture.
            scene.sendPointerEvent(PointerEventType.Move, Offset.Zero)
            picture = frames()
        }
        picture
    }

private const val FRAME_PAUSE = 5L

private fun pixels(png: ByteArray): IntArray {
    val image = ImageIO.read(ByteArrayInputStream(png))
    return image.getRGB(0, 0, image.width, image.height, null, 0, image.width)
}

/**
 * Compares [png] with the approved picture in [folder], or records it when [approve]. Returns what is wrong, or
 * null. A picture that differs is written to `diff` beside the approved ones.
 */
fun compare(
    folder: File,
    name: String,
    png: ByteArray,
    approve: Boolean,
): String? {
    val approved = File(folder, "$name.png")
    val changed = File(folder, "diff/$name.png")
    if (approve) {
        folder.mkdirs()
        approved.writeBytes(png)
        changed.delete()
        return null
    }
    if (!approved.exists()) return "$name has no approved picture: run ./gradlew visualApprove"
    if (pixels(approved.readBytes()).contentEquals(pixels(png))) return null
    changed.parentFile.mkdirs()
    changed.writeBytes(png)
    return "$name differs, see $changed"
}
