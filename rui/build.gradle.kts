plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.library)
    alias(libs.plugins.compose)
    alias(libs.plugins.compose.compiler)
    `maven-publish`
}

kotlin {
    explicitApi()
    jvmToolchain(21)
    jvm("desktop")
    iosArm64()
    iosSimulatorArm64()
    android {
        namespace = "com.rotaros.rui"
        compileSdk {
            version =
                release(
                    libs.versions.android.compileSdk
                        .get()
                        .toInt(),
                ) {
                    minorApiLevel =
                        libs.versions.android.compileSdkMinor
                            .get()
                            .toInt()
                }
        }
        minSdk =
            libs.versions.android.minSdk
                .get()
                .toInt()
        androidResources { enable = true }
    }
    sourceSets {
        commonMain.dependencies {
            api(project(":rui-table-core"))
            api(project(":rui-syntax-core"))
            api(project(":rui-terminal-core"))
            implementation(libs.serialization.json)
            api(libs.compose.runtime)
            api(libs.compose.foundation)
            api(libs.compose.ui)
            api(libs.datetime)
            implementation(libs.compose.resources)
        }
        androidMain.dependencies { implementation(libs.activity.compose) }
        val desktopMain by getting {
            // The system's own file dialog, which the JDK's `FileDialog` only imitates in part.
            dependencies { implementation(libs.filekit.dialogs) }
        }
        val desktopTest by getting {
            dependencies {
                implementation(libs.kotlin.test)
                implementation(libs.compose.uiTest)
                implementation(compose.desktop.currentOs)
            }
        }
    }
}

compose.resources {
    packageOfResClass = "com.rotaros.rui.resources"
}

apply(from = rootProject.file("gradle/publish.gradle.kts"))
