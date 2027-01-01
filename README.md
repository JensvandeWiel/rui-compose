# rui Compose

rui for Compose Multiplatform: desktop (JVM) and Android, built on `foundation` without Material. It uses Compose
Multiplatform 1.14, which is an alpha.

## License

rui Compose is not open source. Its [license](LICENSE) allows using it for ARK: Survival Ascended Server Manager and
its forks, and nothing else. "Rotaros" may not be used to present an app as ours; see [NOTICE](NOTICE).

## Use in an app

Releases are on Maven Central. Inside Rotaros they are also in the Forgejo registry.

```kotlin
repositories {
    mavenCentral() // or maven("https://git.rotaros.internal/api/packages/Rotaros/maven")
}

dependencies {
    implementation("com.rotaros:rui:<version>")
    implementation("com.rotaros:rui-window:<version>")   // desktop window, optional
    implementation("com.rotaros:rui-markdown:<version>") // optional
}
```

```kotlin
RuiTheme {
    AppShell(header = { Wordmark(name = "app") }) {
        Button(onClick = {}) { Text("Save") }
    }
}
```

`RuiTheme(lowGraphics = true)` leaves out the glows and grain.

## For coding agents

[skills/rui-compose](skills/rui-compose/SKILL.md) holds the rules and patterns for using the library. Copy that
folder into your project's `.claude/skills/`, from the tag of the version you use.

## Phones

On a narrow screen an `AppShell` shows the items you mark with `tab` in a bar at the bottom, and the rest behind More.
Mark at most four. With none marked, the sidebar opens as a drawer.

```kotlin
SidebarItem("Home", RuiIcons.Square, ::home, current = page == Page.Home, tab = true)
```

## Tables

`DataTable` keeps nothing itself: it shows a `TableData` and reports what the user asks for as a new `TableQuery`.

```kotlin
// All rows in memory: it searches, sorts, filters and pages them.
DataTable(rows, columns, key = { it.id }, label = "Shifts", pageSize = 25, searchable = true)

// From a server: one page for each query.
val state = rememberTableState<String>(TableQuery(pageSize = 25))
val data = rememberTableData(state) { query -> api.shifts(query) } // returns a TablePage
DataTable(data, columns, key = { it.id }, label = "Shifts", state = state)
```

With Decompose, a ViewModel or a store, keep the `TableQuery` there, load with a `TableLoader` and pass `query` and
`onQueryChange`. Both are in `com.rotaros:rui-table-core`, which has no Compose; see
[ShiftsComponent.kt](gallery/src/commonMain/kotlin/com/rotaros/rui/gallery/table/ShiftsComponent.kt).

In a window narrower than 48rem, as on a phone, each row is a card and sorting and filters are above the cards.
`Column(mobile = ..)` sets which value heads a card or is left out, and `mobile = TableMobile.Scroll` keeps the table.

The steps are also functions of their own: `rows.search(..).filter(..).sort(..).paginate(query)`.

Not covered: selecting every row on a server, cursor APIs beyond previous and next, and pages of thousands of rows,
as they are not virtualised.

## Logs, commands and config files

`LogView` and `Terminal` show a `LogBuffer`. Append to it from any thread; it lives where you keep it, such as in a
ViewModel.

```kotlin
val lines = remember { LogBuffer() }

LogView(lines, "Server log", lineNumbers = true, timestamps = true, pagination = true)

Terminal(
    lines,
    "Console",
    onSubmit = { command -> lines.append(rcon.send(command)) }, // the command itself is added for you
    timestamps = TerminalTimestamps.Replies,
    promptPosition = PromptPosition.Bottom, // or Inline, under the last line
)
```

`CodeEditor` edits a text by hand, with a `grammar` for its colours (`IniGrammar`, `JsonGrammar` or your own with
`lineGrammar`), `diagnostics` underlined and listed, and `compareTo` for the saved text.

```kotlin
CodeEditor(text, { text = it }, "Game.ini", grammar = IniGrammar, compareTo = saved, onSave = ::save)
```

## Toasts and desktop notifications

```kotlin
val toaster = rememberToasterState()
CompositionLocalProvider(LocalToaster provides toaster) {
    App()
    Toaster(toaster) // once, at the root
}

toaster.show("Backup done")
```

In a `RuiWindow`, a toast that comes while the window is minimized is also a desktop notification, and no toast goes
away until the window is back. Clicking the tray icon brings the window back. Turn it off with
`RuiWindow(notifications = false)`, or give `LocalNotifications` your own, such as on Android.

## Playground

```sh
./gradlew :gallery:run                       # desktop, JDK 21
./gradlew :gallery:iosApp                    # iOS simulator, `rui gallery.app` in gallery/build/ios
./gradlew :gallery:macApp                    # macOS, `rui gallery.app` in gallery/build/mac; `run` starts it
./gradlew :gallery-android:installDebug      # Android
```

Every component has a page with its controls and the Kotlin for them. Under WSL the gallery asks Mesa for the GPU;
without that it draws on the CPU and feels slow.

### Hot reload

[Compose Hot Reload](https://github.com/JetBrains/compose-hot-reload) puts a change into the running gallery without a
restart. Its Android support is experimental.

```sh
./gradlew :gallery-android:hotRun            # install and start on a device or emulator (API 28+), stays running
./gradlew :gallery-android:reload            # in a second shell: apply what changed
./gradlew :gallery:hotRunDesktop --auto      # desktop, reloads on every save
```

On Android only the bodies of functions can change. A new function, class or lambda needs `hotRun` again.

## Accessibility

WCAG 2.2 AA is the aim. What the platforms allow:

| Platform        | Screen reader              |
| --------------- | -------------------------- |
| Android         | TalkBack                   |
| Desktop Windows | through Java Access Bridge |
| Desktop macOS   | supported                  |
| Desktop Linux   | not supported by Compose   |

No screen reader has been tried yet.

## Behind React

- `FileUpload` has no drop zone for dragging files.
- `Calendar` shows no days of the months around it and has no month or year lists.

## Release

Push the tag `v<version>+compose`, such as `v0.2.0+compose`. Woodpecker checks the build and publishes every library
module to the Forgejo Maven registry as that version (`.woodpecker/compose.yaml`). The `version` in
`gradle.properties` plays no part.
