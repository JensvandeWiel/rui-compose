package com.rotaros.rui.gallery

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.rotaros.rui.components.Card
import com.rotaros.rui.components.CardVariant
import com.rotaros.rui.components.CodeBlock
import com.rotaros.rui.components.Heading
import com.rotaros.rui.components.Input
import com.rotaros.rui.components.Option
import com.rotaros.rui.components.Select
import com.rotaros.rui.components.Switch
import com.rotaros.rui.theme.rem

/** One component: what it looks like, its controls, and the code for both. */
@Composable
fun PageView(
    page: Page,
    modifier: Modifier = Modifier,
) {
    val settings = remember(page) { Settings() }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(rem(1.5f))) {
        Heading(page.name, subtitle = page.group)
        Card(Modifier.fillMaxWidth(), CardVariant.Raised) { page.preview(settings) }
        if (page.controls.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(rem(0.75f))) {
                for (control in page.controls) ControlView(control, settings)
            }
        }
        CodeBlock(page.code(settings), "Kotlin", Modifier.fillMaxWidth(), language = "kotlin")
    }
}

@Composable
private fun <T> ControlView(
    control: Control<T>,
    settings: Settings,
) {
    when (control) {
        is Control.Flag -> Switch(settings[control], { settings[control] = it }, control.name)
        is Control.Words -> Input(settings[control], { settings[control] = it }, control.name)
        is Control.Choice<*> -> ChoiceView(control, settings)
    }
}

@Composable
private fun <E : Enum<E>> ChoiceView(
    control: Control.Choice<E>,
    settings: Settings,
) {
    Select(control.values.map { Option(it, it.name) }, settings[control], { settings[control] = it }, control.name)
}

/** A preview with more than one part. */
@Composable
internal fun Stack(content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(rem(1f))) { content() }
}
