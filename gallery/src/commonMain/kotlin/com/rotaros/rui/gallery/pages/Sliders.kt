package com.rotaros.rui.gallery.pages

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.rotaros.rui.components.NumberInput
import com.rotaros.rui.components.Slider
import com.rotaros.rui.gallery.Control
import com.rotaros.rui.gallery.Page
import com.rotaros.rui.theme.rem

private val end = Control.Flag("end")

internal val slider =
    Page(
        "Slider",
        "Forms",
        listOf(fieldEnabled, failed, compact, end),
        code = {
            field(
                "Slider",
                "1.0",
                "label = \"XP multiplier\"",
                "min = 0.0",
                "max = 10.0",
                "step = 0.5",
                it.size(),
                "end = { Text(\"x\") }".takeIf { _ -> it[end] },
                it.argument(fieldEnabled),
                it.error(),
            )
        },
    ) {
        var value by remember { mutableStateOf(1.0) }
        Slider(
            value,
            { value = it },
            "XP multiplier",
            min = 0.0,
            max = 10.0,
            step = 0.5,
            enabled = it[fieldEnabled],
            error = it.message(),
            size = it.controlSize(),
            end = numberField(value) { next -> value = next }.takeIf { _ -> it[end] },
        )
    }

private fun numberField(
    value: Double,
    onChange: (Double) -> Unit,
): @Composable () -> Unit =
    {
        NumberInput(
            value,
            { it?.let(onChange) },
            "XP multiplier, typed",
            Modifier.width(rem(9f)),
            hideLabel = true,
            min = 0.0,
            max = 10.0,
            step = 0.5,
        )
    }
