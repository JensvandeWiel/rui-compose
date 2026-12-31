plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.library)
    alias(libs.plugins.compose)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.compose.hotReload)
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    jvmToolchain(21)
    jvm("desktop")
    listOf(iosArm64(), iosSimulatorArm64()).forEach { target ->
        target.binaries.framework {
            baseName = "GalleryKit"
            isStatic = true
        }
    }
    android {
        namespace = "com.rotaros.rui.gallery"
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
            implementation(project(":rui"))
            implementation(project(":rui-markdown"))
            implementation(libs.decompose)
            implementation(libs.essenty.coroutines)
        }
        val desktopMain by getting {
            dependencies {
                implementation(project(":rui-window"))
                implementation(compose.desktop.currentOs)
                implementation(libs.coroutines.swing)
            }
        }
        val desktopTest by getting {
            dependencies { implementation(libs.kotlin.test) }
        }
    }
}

compose.desktop {
    application {
        mainClass = "com.rotaros.rui.gallery.MainKt"
    }
}

// Screenshots differ per machine, so each keeps its own in `.vrt`, as the React library does.
val desktopTest = tasks.named<Test>("desktopTest")

fun visualTask(
    name: String,
    approve: Boolean,
) = tasks.register<Test>(name) {
    group = "verification"
    description = if (approve) "Records the screenshots of every page." else "Compares every page with its screenshot."
    testClassesDirs = desktopTest.get().testClassesDirs
    classpath = desktopTest.get().classpath
    filter { includeTestsMatching("*VisualTest") }
    systemProperty(
        "vrt.dir",
        layout.projectDirectory
            .dir(".vrt")
            .asFile.absolutePath,
    )
    systemProperty("vrt.approve", approve.toString())
    systemProperty("java.awt.headless", "true")
    outputs.upToDateWhen { false }
}

visualTask("visual", approve = false)
visualTask("visualApprove", approve = true)

// Against pictures of the React stories, made with `node scripts/react-shots.mjs`.
tasks.register<Test>("parity") {
    group = "verification"
    description = "Draws the React stories in Compose and reports how much differs."
    testClassesDirs = desktopTest.get().testClassesDirs
    classpath = desktopTest.get().classpath
    filter { includeTestsMatching("*ParityTest") }
    systemProperty(
        "vrt.dir",
        layout.projectDirectory
            .dir(".vrt")
            .asFile.absolutePath,
    )
    providers.gradleProperty("only").orNull?.let { systemProperty("parity.only", it) }
    systemProperty("java.awt.headless", "true")
    testLogging.showStandardStreams = true
    outputs.upToDateWhen { false }
}

desktopTest.configure {
    filter {
        excludeTestsMatching("*VisualTest")
        excludeTestsMatching("*ParityTest")
    }
}

// Under WSL, Mesa only reaches the GPU when told to; without it everything is drawn on the CPU.
if (file("/dev/dxg").exists() && System.getenv("GALLIUM_DRIVER") == null) {
    tasks.withType<JavaExec>().configureEach { environment("GALLIUM_DRIVER", "d3d12") }
}

// macOS draws a window by the SDK the running program was built with, and the JDKs are built with old ones. So on
// macOS the gallery is an app with a program of its own, built here, and `run` starts that.
if (System.getProperty("os.name").startsWith("Mac")) {
    val app = layout.buildDirectory.dir("mac/rui gallery.app")
    val program = app.map { it.file("Contents/MacOS/rui-gallery").asFile }
    val compileMacApp =
        tasks.register<Exec>("compileMacApp") {
            val source = file("src/macApp/launcher.c")
            inputs.file(source)
            outputs.file(program)
            commandLine("xcrun", "clang", "-O2", "-Wall", "-Werror", "-mmacosx-version-min=11.0", source, "-o")
            argumentProviders.add { listOf(program.get().absolutePath) }
        }
    val macApp =
        tasks.register("macApp") {
            group = "application"
            description = "Builds `rui gallery.app`, for the JDK and classes of this checkout."
            val java =
                javaToolchains
                    .launcherFor { languageVersion.set(JavaLanguageVersion.of(21)) }
                    .map { it.metadata.installationPath.asFile.absolutePath }
            val classpath = files(provider { tasks.named<JavaExec>("run").get().classpath })
            val main = "com.rotaros.rui.gallery.MainKt"
            val plist = file("src/macApp/Info.plist")
            val contents = app.map { it.dir("Contents").asFile }
            dependsOn(compileMacApp, classpath)
            inputs.file(plist)
            doLast {
                plist.copyTo(contents.get().resolve("Info.plist"), overwrite = true)
                val arguments = contents.get().resolve("Resources/java.args")
                arguments.parentFile.mkdirs()
                val name = "rui gallery"
                val options = listOf("-Xdock:name=$name", "-Dapple.awt.application.name=$name")
                val command = listOf(java.get()) + options + listOf("-cp", classpath.asPath, main)
                arguments.writeText(command.joinToString("\n", postfix = "\n"))
            }
        }
    afterEvaluate {
        tasks.named<JavaExec>("run") {
            dependsOn(macApp)
            val executable = program
            actions.clear()
            doLast {
                val exit = ProcessBuilder(executable.get().absolutePath).inheritIO().start().waitFor()
                check(exit == 0) { "The gallery ended with $exit" }
            }
        }
    }
}

// The iOS gallery for the simulator: the Kotlin as a framework, a little Swift around it, and no Xcode project.
if (System.getProperty("os.name").startsWith("Mac")) {
    val app = layout.buildDirectory.dir("ios/rui gallery.app")
    val frameworks = layout.buildDirectory.dir("bin/iosSimulatorArm64/debugFramework")
    val source = file("src/iosApp/GalleryApp.swift")
    val plist = file("src/iosApp/Info.plist")
    val compileIosApp =
        tasks.register<Exec>("compileIosApp") {
            dependsOn("linkDebugFrameworkIosSimulatorArm64")
            inputs.file(source)
            inputs.dir(frameworks)
            val program = app.map { it.file("rui-gallery").asFile }
            outputs.file(program)
            commandLine("xcrun", "--sdk", "iphonesimulator", "swiftc", "-parse-as-library")
            args("-target", "arm64-apple-ios18.0-simulator", "-framework", "GalleryKit", source.absolutePath)
            argumentProviders.add {
                listOf("-F", frameworks.get().asFile.absolutePath, "-o", program.get().absolutePath)
            }
        }
    tasks.register<Sync>("iosApp") {
        group = "application"
        description = "Builds `rui gallery.app` for the iOS simulator."
        dependsOn(compileIosApp)
        into(app)
        from(plist)
        from(tasks.named("iosSimulatorArm64AggregateResources")) { into("compose-resources") }
        preserve { include("rui-gallery") }
    }
}
