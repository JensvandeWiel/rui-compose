plugins {
    alias(libs.plugins.kotlin.multiplatform) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.compose.compiler) apply false
    alias(libs.plugins.compose) apply false
    alias(libs.plugins.compose.hotReload) apply false
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.ktlint) apply false
}

subprojects {
    group = rootProject.property("group") as String
    version = rootProject.property("version") as String
    if (name != "gallery-snippets") apply(plugin = "org.jlleitschuh.gradle.ktlint")
    // A `when` over types would use invokedynamic, which Android's dexer turns into classes that hot reload cannot find.
    tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinJvmCompile>().configureEach {
        compilerOptions.freeCompilerArgs.add("-Xwhen-expressions=inline")
    }
    // Generated sources are not ours to lint. The plugin's own filter misses the Kotlin source sets.
    tasks.withType<org.jlleitschuh.gradle.ktlint.tasks.BaseKtLintCheckTask>().configureEach {
        exclude { "${File.separator}generated${File.separator}" in it.file.path }
    }
}

apply(from = "gradle/checks.gradle.kts")

// `compose.desktop.currentOs` lists Material, which nothing here may use.
subprojects {
    configurations.configureEach { exclude(group = "org.jetbrains.compose.material") }
}
