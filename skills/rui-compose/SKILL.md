---
name: rui-compose
description: Rules and patterns for building UI with rui Compose (com.rotaros:rui). Use before writing or changing any Compose screen, dialog, form, table, navigation or theme in a project that depends on it.
---

# Building with rui Compose

Components on `foundation`, without Material, for desktop and Android. They handle looks, states, keyboard use and
dark mode. Compose them; do not restyle or rebuild them.

## Before you write UI

1. Look for a component in `com.rotaros.rui.components`. Read its signature and doc comment in the sources jar of
   the version the project uses. Never guess a parameter from Material: names and defaults differ.
2. Look how the project already does it, and reuse its wrappers (theme, page header, setting row, form fields).
3. If nothing fits, say so and ask before building a component of your own.

## Rules

- No Material or other component library, and no hand-made button, field, dialog, menu, table or tooltip with
  `BasicText`, `BasicTextField` or `clickable` where rui has one.
- `modifier` is for layout: size, weight, padding around it. Do not draw over a component's colours, shape or focus
  ring. Use `variant`, `size`, `tone` and `accent`.
- Colours come from `RuiTheme.colors` or a `Tone`. No `Color(0xFF…)` outside the theme file.
- Sizes are `rem()`, not `.dp`, so that they follow the user's text size. Keep the gaps of the app in one place.
- Colour is never the only signal. Every field has a `label`, also with `hideLabel = true`. `IconButton` needs a
  `label`. No fixed heights on text.
- No motion on hover, click or focus. Loading is `Loading`, `Skeleton`, `Progress` or `loading = true`.
- `disabled` is `enabled = false` here.
- Do not suppress a deprecation to keep using something; use what its message says.

## Setup

One theme function of the app wraps `RuiTheme`, and nothing else calls it:

```kotlin
@Composable
fun AppTheme(content: @Composable () -> Unit) {
    val base = if (isSystemInDarkTheme()) darkColors() else lightColors()
    RuiTheme(colors = base.copy(accent = Brand, accentDecor = Brand, accentForeground = Color.White), content = content)
}
```

Check 4.5:1 for the accent on the background and for `accentForeground` on the accent, in both modes. Texts of the
components follow `labels` (`englishLabels`, `dutchLabels`, or your own).

Desktop windows are `RuiWindow` (`rui-window`), with a `minimumSize`. Toasts need one `ToasterState`, provided with
`LocalToaster`, and one `Toaster(state)` at the root.

## Choosing a component

| You need                             | Use                                                                  |
| ------------------------------------ | -------------------------------------------------------------------- |
| The frame of an app                  | `AppShell` with `SidebarGroup`, `SidebarItem`, `SidebarToggle`       |
| Views within a screen                | `Tabs` or `TabList`; `Option(group = …)` heads a vertical list       |
| A few options / on or off            | `SegmentedControl` / `Switch`                                        |
| One of a list / of a long list       | `Select` / `Combobox`, with `Option(value, label)`                   |
| A form dialog / "are you sure?"      | `Dialog` / `AlertDialog`                                             |
| Actions behind a button              | `Menu` with `MenuItem` (`tone = Tone.Error` for destructive)         |
| Something just done                  | `toaster.show(title, tone = …)`                                      |
| A message that stays / one line      | `Alert` / `Message`; coloured text without an icon, `Text(tone = …)` |
| Rows of data                         | `DataTable`; short lists, `ItemList` with `ListItem`                 |
| Rows you fill yourself, as in a form | `Table` with `TableRow` and `TableCell`: no sorting or pages         |
| Scrolling                            | `ScrollArea`, also around a lazy list                                |
| Nothing there yet                    | A `Text` line and a `Button`. `EmptyState` is deprecated             |
| Logs, a console, config files        | `LogView`, `Terminal`, `CodeEditor`                                  |
| Choosing a folder or file            | rui's pickers, such as `rememberFolderPicker`                        |

## Patterns

**Screens.** `AppShell` scrolls its content. A screen with its own lazy list or pinned header sets `scroll = false`
and lays out its own `ScrollArea`.

**State.** Components keep no data: pass `value` and `onValueChange`, and keep it in your component or view model.
For a number or other parsed field, keep the typed text too, so that a half-typed value is not overwritten.

**Forms.** Put `error` and `hint` on the field. One main button; cancel is `ButtonVariant.Outline`; destructive is
`ButtonVariant.Danger`, or `danger = true` on `AlertDialog`. `loading = true` while saving.

**Dialogs.** The buttons in `actions` stay in view and the content scrolls. For a list that takes the rest of the
height use `scroll = false` with `height` or `resizable = true`, and `Modifier.weight(1f)` on the list.

**Secrets and long text.** `Input(secret = true)` for a password; `Text(maxLines = 1)` with a `Tooltip` for a long
hint. `TabList(size = ControlSize.Sm)` fits more tabs in a low window.

**Tables.** Give `key` and `label`. For rows in memory pass the list; for a server use `rememberTableData`; with a
view model keep the `TableQuery` there and use `TableLoader`. Use `searchable`, `selectable`, `actions`, `empty`,
`rowTone`, `onRetry` and `Column(mobile = …)` instead of building a toolbar or rows of your own.

**Phones.** On a narrow screen mark at most four sidebar items with `tab = true`.

**Logs.** A `LogBuffer` lives where your state lives, not in the composable, and can be appended to from any thread.

## Check your work

Build with the project's checks. Run the screen in light and dark, at the smallest window it supports, and use it
with the keyboard alone.
