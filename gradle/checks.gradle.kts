// The rules of rui Compose that no linter knows. `./gradlew check` runs them.

val checkNoMaterial =
    tasks.register("checkNoMaterial") {
        group = "verification"
        description = "Fails when a Material artifact is on any classpath, also transitively."
    }

subprojects {
    val project = this
    val verify =
        tasks.register("checkNoMaterial") {
            group = "verification"
            val classpaths =
                provider {
                    project.configurations
                        .filter { it.isCanBeResolved && it.name.endsWith("RuntimeClasspath") }
                        .map { it.name to it.incoming.resolutionResult.rootComponent }
                }
            val roots = classpaths.map { list -> list.map { (name, root) -> root.map { name to it } } }
            doLast {
                val found = mutableSetOf<String>()
                val seen = mutableSetOf<org.gradle.api.artifacts.result.ResolvedComponentResult>()

                fun visit(component: org.gradle.api.artifacts.result.ResolvedComponentResult) {
                    if (!seen.add(component)) return
                    val module = component.moduleVersion?.let { "${it.group}:${it.name}" }.orEmpty()
                    if ("material" in module) found += module
                    component.dependencies
                        .filterIsInstance<org.gradle.api.artifacts.result.ResolvedDependencyResult>()
                        .forEach { visit(it.selected) }
                }
                roots.get().forEach { visit(it.get().second) }
                check(found.isEmpty()) { "Material is not allowed in rui Compose: $found" }
            }
        }
    rootProject.tasks.named("checkNoMaterial") { dependsOn(verify) }
}

val checkStyle =
    tasks.register("checkStyle") {
        group = "verification"
        description = "No colour or size literals in components, and no file over 250 lines."
        val root = layout.projectDirectory.asFile
        val sources =
            fileTree(root) {
                include("*/src/**/*.kt")
                exclude("**/build/**", "**/theme/**", "**/icons/**")
            }
        inputs.files(sources)
        doLast {
            val literal = Regex("""Color\(0x|\bColor\.(Black|White|Red|Green|Blue|Gray)\b|\b\d+(\.\d+)?\.(dp|sp)\b""")
            val problems =
                sources.files.flatMap { file ->
                    val lines = file.readLines()
                    val name = file.relativeTo(root)
                    val long = if (lines.size > 250) listOf("$name: ${lines.size} lines, the limit is 250") else emptyList()
                    if ("/components/" !in file.invariantSeparatorsPath) {
                        long
                    } else {
                        long +
                            lines.mapIndexedNotNull { index, line ->
                                if (literal.containsMatchIn(line)) "$name:${index + 1}: ${line.trim()}" else null
                            }
                    }
                }
            check(problems.isEmpty()) { problems.joinToString("\n") }
        }
    }

tasks.register("check") {
    group = "verification"
    dependsOn(checkStyle, "checkNoMaterial")
    dependsOn(subprojects.map { "${it.path}:check" })
}
