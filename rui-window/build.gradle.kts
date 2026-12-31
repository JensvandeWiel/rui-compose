plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.compose)
    alias(libs.plugins.compose.compiler)
    `maven-publish`
}

kotlin {
    explicitApi()
    jvmToolchain(21)
}

dependencies {
    api(project(":rui"))
    // It asks for all of Compose Desktop, which brings Material along. Also excluded in what we publish.
    api(libs.nucleus.window) { exclude(group = "org.jetbrains.compose.material") }
    implementation(libs.jna)
    // The app picks the artifact of its own system.
    compileOnly(compose.desktop.currentOs)
}

java { withSourcesJar() }

publishing {
    publications { create<MavenPublication>("library") { from(components["java"]) } }
}

apply(from = rootProject.file("gradle/publish.gradle.kts"))
