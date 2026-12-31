package com.rotaros.rui.gallery

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateMapOf

/** A setting of the component on a page. */
sealed class Control<T>(
    val name: String,
    val default: T,
) {
    class Flag(
        name: String,
        default: Boolean = false,
    ) : Control<Boolean>(name, default)

    class Choice<E : Enum<E>>(
        name: String,
        val values: List<E>,
        default: E,
    ) : Control<E>(name, default)

    class Words(
        name: String,
        default: String,
    ) : Control<String>(name, default)
}

/** What the controls of a page are set to. */
class Settings(
    initial: Map<String, Any> = emptyMap(),
) {
    private val values = mutableStateMapOf<String, Any>().apply { putAll(initial) }

    @Suppress("UNCHECKED_CAST")
    operator fun <T : Any> get(control: Control<T>): T = (values[control.name] as T?) ?: control.default

    operator fun <T : Any> set(
        control: Control<T>,
        value: T,
    ) {
        values[control.name] = value
    }

    /** `name = value` as Kotlin, or nothing when the control is at its default. */
    fun argument(control: Control<*>): String? {
        val value = values[control.name] ?: return null
        if (value == control.default) return null
        val literal =
            when (value) {
                is Enum<*> -> "${value::class.simpleName}.${value.name}"
                is String -> quoted(value)
                else -> value.toString()
            }
        return "${control.name} = $literal"
    }
}

fun quoted(text: String): String = "\"" + text.replace("\\", "\\\\").replace("\"", "\\\"").replace("$", "\\$") + "\""

/** A call with one argument a line; null arguments are left out. */
fun call(
    name: String,
    vararg arguments: String?,
): String {
    val used = arguments.filterNotNull()
    val line = "$name(${used.joinToString()})"
    return if (line.length <= LINE) line else "$name(\n${used.joinToString("") { "    $it,\n" }})"
}

private const val LINE = 80

/** A variable the snippet declares, so it can be pasted as it is. */
fun state(
    name: String,
    initial: String,
): String = "var $name by remember { mutableStateOf($initial) }"

class Page(
    val name: String,
    val group: String,
    val controls: List<Control<*>> = emptyList(),
    val code: (Settings) -> String,
    val preview: @Composable (Settings) -> Unit,
)
