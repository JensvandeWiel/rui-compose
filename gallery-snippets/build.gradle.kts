import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

// Compiles every snippet of the gallery, so one that no longer compiles fails `check`.
plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.compose.compiler)
}

kotlin { jvmToolchain(21) }

val generator: Configuration by configurations.creating

dependencies {
    generator(project(":gallery"))
    implementation(project(":rui"))
    implementation(project(":rui-markdown"))
}

val generated = layout.buildDirectory.dir("generated/snippets")

val generate =
    tasks.register<JavaExec>("generateSnippets") {
        classpath = generator
        mainClass = "com.rotaros.rui.gallery.GenerateSnippetsKt"
        args(generated.get().asFile.absolutePath)
        outputs.dir(generated)
        inputs.files(generator)
    }

sourceSets.main { kotlin.srcDir(generated) }

tasks.withType<KotlinCompile>().configureEach { dependsOn(generate) }
