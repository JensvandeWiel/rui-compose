package com.rotaros.rui.foundation

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.rotaros.rui.theme.Metrics

/** Text in the style and colour of its surroundings. The public component is `Text`. */
@Composable
public fun Label(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    color: Color = Color.Unspecified,
    weight: FontWeight? = null,
    align: TextAlign = TextAlign.Unspecified,
    maxLines: Int = Int.MAX_VALUE,
) {
    Label(AnnotatedString(text), modifier, style, color, weight, align, maxLines)
}

@Composable
public fun Label(
    text: AnnotatedString,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    color: Color = Color.Unspecified,
    weight: FontWeight? = null,
    align: TextAlign = TextAlign.Unspecified,
    maxLines: Int = Int.MAX_VALUE,
) {
    val merged =
        style.copy(
            color = color.takeOrElse { LocalContentColor.current },
            fontWeight = weight ?: style.fontWeight,
            textAlign = align,
        )
    BasicText(text, modifier, merged, maxLines = maxLines, overflow = TextOverflow.Ellipsis)
}

/** Sets the colour and text style for what is inside. */
@Composable
public fun Content(
    color: Color = LocalContentColor.current,
    style: TextStyle = LocalTextStyle.current,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalContentColor provides color, LocalTextStyle provides style, content = content)
}

/** A decorative icon, hidden from screen readers unless it has a [label]. */
@Composable
public fun Icon(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    label: String? = null,
    tint: Color = Color.Unspecified,
) {
    Image(
        painter = rememberVectorPainter(icon),
        contentDescription = label,
        modifier = modifier.size(Metrics.icon),
        colorFilter = ColorFilter.tint(tint.takeOrElse { LocalContentColor.current }),
    )
}
