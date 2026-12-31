package com.rotaros.rui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.max
import androidx.compose.ui.unit.sp
import com.rotaros.rui.foundation.Label
import com.rotaros.rui.theme.Metrics
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.RuiTypography
import com.rotaros.rui.theme.rem
import kotlinx.coroutines.delay

private const val LETTER = 160L
private const val TYPING_LIMIT = 3000L
private const val HALF_BLINK = 500L
private const val BLINKS = 2
private const val BRAND = "rotaros"

/** How large a [Wordmark] is. */
public enum class WordmarkSize { Sm, Md, Lg, Xl }

/** The size a parent, such as a sidebar, gives a wordmark without one. */
internal val LocalWordmarkSize = compositionLocalOf<Float?> { null }

/**
 * The name in mono with a cursor after it, written `name/product` with a [product]. [short] writes only the first
 * letter; screen readers still get the name. With [typing] it is typed once and the cursor blinks twice.
 */
@Composable
public fun Wordmark(
    modifier: Modifier = Modifier,
    name: String = BRAND,
    product: String? = null,
    size: WordmarkSize? = null,
    short: Boolean = false,
    typing: Boolean = false,
    accent: Color = Color.Unspecified,
) {
    val full = if (product == null) name else "$name/$product"
    val start = if (short) name.take(1) else name
    val shown = if (product == null) start else "$start/$product"
    val height = size?.points ?: LocalWordmarkSize.current ?: WordmarkSize.Md.points
    val em = rem(height / ROOT_POINTS)
    val style =
        RuiTheme.typography.base.copy(
            fontFamily = RuiTheme.typography.mono,
            fontSize = height.sp,
            lineHeight = height.sp,
            letterSpacing = RuiTypography.display,
        )
    val typed = rememberTyping(shown, typing && !RuiTheme.motion.reduced)
    val color = accent.takeOrElse { RuiTheme.colors.accentDecor }
    // The name reads left to right in every language.
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Box(modifier.clearAndSetSemantics { contentDescription = full }) {
            // The whole name takes its room from the start, so nothing around it shifts.
            Written(shown, style, Color.Transparent, em, Color.Transparent)
            // The cursor follows the letters as they are typed.
            val cursor = if (typed.cursor) color else Color.Transparent
            Written(shown.take(typed.letters), style, Color.Unspecified, em, cursor)
        }
    }
}

@Composable
private fun Written(
    text: String,
    style: TextStyle,
    color: Color,
    em: Dp,
    cursor: Color,
) {
    Row {
        Label(text, Modifier.alignByBaseline(), style, color, maxLines = 1)
        Spacer(
            Modifier
                .alignBy { it.measuredHeight }
                .padding(start = em * 0.08f)
                .width(em * 0.5f)
                .height(max(em * 0.1f, Metrics.borderThick))
                .background(cursor),
        )
    }
}

private const val ROOT_POINTS = 16f

private val WordmarkSize.points: Float
    get() =
        when (this) {
            WordmarkSize.Sm -> 14f
            WordmarkSize.Md -> 18f
            WordmarkSize.Lg -> 30f
            WordmarkSize.Xl -> 56f
        }

private data class Typing(
    val letters: Int,
    val cursor: Boolean,
)

@Composable
private fun rememberTyping(
    text: String,
    animated: Boolean,
): Typing {
    var letters by remember(text, animated) { mutableStateOf(if (animated) 0 else text.length) }
    var cursor by remember { mutableStateOf(true) }
    LaunchedEffect(text, animated) {
        if (!animated) return@LaunchedEffect
        val pause = minOf(LETTER, TYPING_LIMIT / text.length.coerceAtLeast(1))
        while (letters < text.length) {
            delay(pause)
            letters++
        }
        repeat(BLINKS) {
            cursor = false
            delay(HALF_BLINK)
            cursor = true
            delay(HALF_BLINK)
        }
    }
    return Typing(letters, cursor)
}
