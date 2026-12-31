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
        namespace = "com.rotaros.rui.markdown"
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
    }
    sourceSets {
        commonMain.dependencies {
            api(project(":rui"))
            implementation(libs.markdown)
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

apply(from = rootProject.file("gradle/publish.gradle.kts"))
