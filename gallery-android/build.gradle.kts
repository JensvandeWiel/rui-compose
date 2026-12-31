plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.compose)
    alias(libs.plugins.compose.hotReload)
}

android {
    namespace = "com.rotaros.rui.gallery.android"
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
    defaultConfig {
        applicationId = "com.rotaros.rui.gallery"
        minSdk =
            libs.versions.android.minSdk
                .get()
                .toInt()
        targetSdk =
            libs.versions.android.targetSdk
                .get()
                .toInt()
        versionCode = 1
        versionName = version.toString()
    }
}

kotlin { jvmToolchain(21) }

dependencies {
    implementation(project(":gallery"))
    implementation(libs.activity.compose)
}
