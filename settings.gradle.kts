pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

@Suppress("UnstableApiUsage")
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "rui-compose"

include(":rui-table-core", ":rui-syntax-core", ":rui-terminal-core", ":rui", ":rui-window", ":rui-markdown", ":gallery", ":gallery-android", ":gallery-snippets")
