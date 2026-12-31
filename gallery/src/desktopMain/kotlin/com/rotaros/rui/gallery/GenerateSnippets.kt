package com.rotaros.rui.gallery

import java.io.File

/** Every snippet the gallery can show: the defaults, and each value of each control on its own. */
private fun snippets(page: Page): List<String> {
    val variations =
        page.controls.flatMap { control ->
            val values: List<Any> =
                when (control) {
                    is Control.Flag -> listOf(true, false)
                    is Control.Choice<*> -> control.values
                    is Control.Words -> listOf("Other \"text\" with \$")
                }
            values.map { mapOf(control.name to it) }
        }
    return (listOf(emptyMap<String, Any>()) + variations).map { page.code(Settings(it)) }.distinct()
}

private val imports =
    listOf(
        "androidx.compose.foundation.layout.Row",
        "androidx.compose.foundation.layout.height",
        "androidx.compose.foundation.layout.size",
        "androidx.compose.foundation.lazy.LazyColumn",
        "androidx.compose.foundation.lazy.rememberLazyListState",
        "androidx.compose.runtime.Composable",
        "androidx.compose.runtime.getValue",
        "androidx.compose.runtime.mutableStateOf",
        "androidx.compose.runtime.remember",
        "androidx.compose.runtime.setValue",
        "androidx.compose.ui.Modifier",
        "com.rotaros.rui.components.*",
        "com.rotaros.rui.icons.RuiIcons",
        "com.rotaros.rui.markdown.Markdown",
        "com.rotaros.rui.syntax.*",
        "com.rotaros.rui.table.*",
        "com.rotaros.rui.terminal.*",
        "com.rotaros.rui.theme.*",
        "kotlinx.datetime.LocalDate",
    )

/** Writes all snippets as Kotlin, so compiling it shows that each of them works. */
fun main(args: Array<String>) {
    val functions =
        pages
            .flatMap(::snippets)
            .mapIndexed { index, code ->
                "@Composable\nprivate fun Snippet$index() {\n${code.prependIndent("    ")}\n}"
            }
    val target = File(args[0], "Snippets.kt")
    target.parentFile.mkdirs()
    target.writeText(imports.joinToString("\n") { "import $it" } + "\n\n" + functions.joinToString("\n\n") + "\n")
}
